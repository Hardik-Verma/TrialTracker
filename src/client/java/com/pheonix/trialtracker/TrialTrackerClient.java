package com.pheonix.trialtracker;

import com.pheonix.trialtracker.command.ClientCommands;
import com.pheonix.trialtracker.config.ClientConfig;
import com.pheonix.trialtracker.config.ConfigManager;
import com.pheonix.trialtracker.data.WorldDataManager;
import com.pheonix.trialtracker.hud.HudRenderer;
import com.pheonix.trialtracker.input.Keybinds;
import com.pheonix.trialtracker.render.WorldMarkerRenderer;
import com.pheonix.trialtracker.session.SessionSnapshot;
import com.pheonix.trialtracker.session.TrialSession;
import com.pheonix.trialtracker.tracker.KillTracker;
import com.pheonix.trialtracker.tracker.TrialSpawnerTracker;
import com.pheonix.trialtracker.tracker.VaultTracker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TrialTrackerClient implements ClientModInitializer {
	public static final String MOD_ID = "trialtracker";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final ConfigManager CONFIG = new ConfigManager();
	public static final WorldDataManager WORLD_DATA = new WorldDataManager();
	public static final TrialSession SESSION = new TrialSession();

	private static final VaultTracker VAULT_TRACKER = new VaultTracker();
	private static final TrialSpawnerTracker SPAWNER_TRACKER = new TrialSpawnerTracker();
	private static final KillTracker KILL_TRACKER = new KillTracker();
	private static final long CHAMBER_GRACE_MILLIS = 8000L;
	private static final double CHAMBER_ENTER_RADIUS = 36.0D;
	private static final double CHAMBER_LEAVE_RADIUS = 54.0D;
	private static boolean pendingWorldSave;
	private static boolean hadWorldLoaded;
	private static boolean insideTrialChamber;
	private static int chamberCheckCooldown;
	private static long lastChamberEvidenceMillis;
	private static BlockPos activeChamberCenter;

	@Override
	public void onInitializeClient() {
		CONFIG.load();
		SESSION.applyConfig(CONFIG.getConfig());

		Keybinds.register();
		ClientCommands.register();
		new HudRenderer().register();
		new WorldMarkerRenderer().register();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			handleWorldLifecycle(client);
			Keybinds.handleClientTick(client);
			updateTrialChamberState(client);
			if (!CONFIG.getConfig().general.globalEnabled) {
				flushQueuedWorldSave();
				return;
			}
			SESSION.tick(client, CONFIG.getConfig());
			VAULT_TRACKER.tick(client);
			SPAWNER_TRACKER.tick(client);
			KILL_TRACKER.tick(client);
			flushQueuedWorldSave();
		});

		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			if (!world.isClient()) {
				return ActionResult.PASS;
			}

			Block block = world.getBlockState(hitResult.getBlockPos()).getBlock();
			if (block == Blocks.VAULT) {
				VAULT_TRACKER.onVaultUse(MinecraftClient.getInstance(), hitResult.getBlockPos(), player.getStackInHand(hand).getItem());
			}

			return ActionResult.PASS;
		});
	}

	public static void applyConfig(ClientConfig config) {
		CONFIG.update(config);
		SESSION.applyConfig(CONFIG.getConfig());
	}

	public static void reloadConfig() {
		CONFIG.load();
		SESSION.applyConfig(CONFIG.getConfig());
	}

	public static SessionSnapshot stopSession(MinecraftClient client) {
		SessionSnapshot snapshot = SESSION.stop();
		if (snapshot.isAvailable()) {
			WORLD_DATA.setLastSession(client, snapshot);
			saveCurrentChamber(client, false);
		}
		return snapshot;
	}

	public static boolean hasSavableChamberData() {
		SessionSnapshot snapshot = SESSION.captureSnapshot();
		return snapshot.isAvailable() && !snapshot.getChamberOrigin().isBlank() && (
			snapshot.getVaultsSeen() > 0
				|| snapshot.getVaultsOpened() > 0
				|| snapshot.getOminousVaultsOpened() > 0
				|| snapshot.getSpawnersSeen() > 0
				|| snapshot.getSpawnersTriggered() > 0
				|| snapshot.getMobsKilled() > 0
				|| snapshot.getKeysUsed() > 0
				|| snapshot.getDurationMillis() > 0L
		);
	}

	public static void saveCurrentChamber(MinecraftClient client, boolean announce) {
		if (client == null) {
			return;
		}

		SessionSnapshot snapshot = SESSION.captureSnapshot();
		WORLD_DATA.setLastSession(client, snapshot);
		WorldDataManager.SaveResult result = WORLD_DATA.recordChamberVisit(client, snapshot, SESSION.getOpenedVaultLocations(), SESSION.getOminousOpenedVaultLocations());
		if (!announce) {
			return;
		}

		if (!result.saved()) {
			sendPlayerMessage(client, "No chamber data available to save");
		} else if (result.created()) {
			sendPlayerMessage(client, "Saved chamber to history");
		} else {
			sendPlayerMessage(client, "Updated existing chamber history entry");
		}
	}

	public static boolean isInsideTrialChamber() {
		return insideTrialChamber;
	}

	public static boolean shouldShowHud() {
		ClientConfig config = CONFIG.getConfig();
		if (!config.general.globalEnabled || !config.hud.enabled) {
			return false;
		}

		return !config.general.autoHideHudOutsideChamber || insideTrialChamber;
	}

	public static void scheduleWorldSave() {
		pendingWorldSave = true;
	}

	private static void flushQueuedWorldSave() {
		if (!pendingWorldSave) {
			return;
		}

		pendingWorldSave = false;
		WORLD_DATA.flush();
	}

	private static void handleWorldLifecycle(MinecraftClient client) {
		if (client.world != null) {
			hadWorldLoaded = true;
			return;
		}

		if (hadWorldLoaded) {
			hadWorldLoaded = false;
			WORLD_DATA.resetLoadedWorld();
			SESSION.reset();
			activeChamberCenter = null;
			lastChamberEvidenceMillis = 0L;
			insideTrialChamber = false;
		}
	}

	private static void updateTrialChamberState(MinecraftClient client) {
		if (client.world == null || client.player == null) {
			insideTrialChamber = false;
			SESSION.setInsideTrialChamber(false);
			activeChamberCenter = null;
			lastChamberEvidenceMillis = 0L;
			return;
		}

		if (!CONFIG.getConfig().general.globalEnabled) {
			insideTrialChamber = false;
			SESSION.setInsideTrialChamber(false);
			return;
		}

		long now = Util.getMeasuringTimeMs();
		if (chamberCheckCooldown-- > 0) {
			SESSION.setInsideTrialChamber(insideTrialChamber);
			return;
		}

		chamberCheckCooldown = 10;
		BlockPos detectedCenter = detectTrialChamberCenter(client);
		if (detectedCenter != null) {
			activeChamberCenter = detectedCenter;
			lastChamberEvidenceMillis = now;
			SESSION.setChamberCenter(detectedCenter);
		}

		boolean nowInside = isStillInsideTrackedChamber(client, now);
		if (!insideTrialChamber && nowInside && CONFIG.getConfig().general.globalEnabled && CONFIG.getConfig().tracking.autoStart && !SESSION.isActive()) {
			SESSION.start(client);
			if (activeChamberCenter != null) {
				SESSION.setChamberCenter(activeChamberCenter);
			}
			sendPlayerMessage(client, "Session started");
		} else if (insideTrialChamber && !nowInside && SESSION.isActive() && CONFIG.getConfig().hud.enabled && CONFIG.getConfig().general.showLeaveMessage) {
			sendPlayerMessage(client, "Left Trial Chamber (session still active)");
		}

		insideTrialChamber = nowInside;
		SESSION.setInsideTrialChamber(nowInside);
	}

	private static BlockPos detectTrialChamberCenter(MinecraftClient client) {
		int radius = Math.max(12, CONFIG.getConfig().tracking.scanRadius * 2);
		BlockPos center = client.player.getBlockPos();
		int totalX = 0;
		int totalY = 0;
		int totalZ = 0;
		int count = 0;
		for (BlockPos pos : BlockPos.iterateOutwards(center, radius, 6, radius)) {
			Block block = client.world.getBlockState(pos).getBlock();
			if (block == Blocks.TRIAL_SPAWNER || block == Blocks.VAULT) {
				totalX += pos.getX();
				totalY += pos.getY();
				totalZ += pos.getZ();
				count++;
			}
		}

		if (count == 0) {
			return null;
		}

		return new BlockPos(totalX / count, totalY / count, totalZ / count);
	}

	private static boolean isStillInsideTrackedChamber(MinecraftClient client, long now) {
		if (activeChamberCenter == null || client.player == null) {
			return false;
		}

		Vec3d playerPos = new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ());
		double distance = Math.sqrt(playerPos.squaredDistanceTo(activeChamberCenter.toCenterPos()));
		boolean withinCoreRadius = distance <= CHAMBER_ENTER_RADIUS;
		boolean withinGraceRadius = distance <= CHAMBER_LEAVE_RADIUS;
		boolean recentEvidence = now - lastChamberEvidenceMillis <= CHAMBER_GRACE_MILLIS;
		boolean recentActivity = SESSION.isActive() && now - SESSION.getLastActivityMillis() <= CHAMBER_GRACE_MILLIS;
		return withinCoreRadius || (withinGraceRadius && (recentEvidence || recentActivity));
	}

	public static void sendPlayerMessage(MinecraftClient client, String message) {
		if (client.player != null) {
			client.player.sendMessage(com.pheonix.trialtracker.util.TextUtil.prefixed(message), false);
		}
	}
}
