package com.pheonix.trialtracker.session;

import com.pheonix.trialtracker.config.ClientConfig;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class TrialSession {
	public static final long RESET_WINDOW_MILLIS = 30L * 60L * 1000L;

	private boolean active;
	private long startedAtMillis;
	private long storedDurationMillis;
	private Vec3d anchorPos;
	private int vaultsSeen;
	private int vaultsOpened;
	private int ominousVaultsOpened;
	private int spawnersSeen;
	private int spawnersActivated;
	private int kills;
	private int keysUsed;
	private boolean insideTrialChamber;
	private boolean markersEnabled = true;
	private long lastActivityMillis;
	private BlockPos chamberCenter = BlockPos.ORIGIN;
	private final Deque<String> recentVaultCoords = new ArrayDeque<>();
	private final Set<String> openedVaultLocations = new LinkedHashSet<>();
	private final Set<String> ominousOpenedVaultLocations = new LinkedHashSet<>();

	public void applyConfig(ClientConfig config) {
		this.markersEnabled = config.markers.enabled;
	}

	public void start(MinecraftClient client) {
		long now = Util.getMeasuringTimeMs();
		this.active = true;
		this.startedAtMillis = now;
		this.storedDurationMillis = 0L;
		this.anchorPos = client.player != null ? new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ()) : Vec3d.ZERO;
		this.vaultsSeen = 0;
		this.vaultsOpened = 0;
		this.ominousVaultsOpened = 0;
		this.spawnersSeen = 0;
		this.spawnersActivated = 0;
		this.kills = 0;
		this.keysUsed = 0;
		this.insideTrialChamber = false;
		this.lastActivityMillis = now;
		this.chamberCenter = client.player != null ? client.player.getBlockPos() : BlockPos.ORIGIN;
		this.recentVaultCoords.clear();
		this.openedVaultLocations.clear();
		this.ominousOpenedVaultLocations.clear();
	}

	public SessionSnapshot stop() {
		if (!this.active) {
			return captureSnapshot();
		}

		this.storedDurationMillis = Util.getMeasuringTimeMs() - this.startedAtMillis;
		this.active = false;
		return captureSnapshot();
	}

	public void reset() {
		this.active = false;
		this.startedAtMillis = 0L;
		this.storedDurationMillis = 0L;
		this.anchorPos = Vec3d.ZERO;
		this.vaultsSeen = 0;
		this.vaultsOpened = 0;
		this.ominousVaultsOpened = 0;
		this.spawnersSeen = 0;
		this.spawnersActivated = 0;
		this.kills = 0;
		this.keysUsed = 0;
		this.insideTrialChamber = false;
		this.lastActivityMillis = 0L;
		this.chamberCenter = BlockPos.ORIGIN;
		this.recentVaultCoords.clear();
		this.openedVaultLocations.clear();
		this.ominousOpenedVaultLocations.clear();
	}

	public void tick(MinecraftClient client, ClientConfig config) {
		if (!this.active || client.player == null) {
			return;
		}

		double maxDistance = config.tracking.autoResetDistance;
		Vec3d playerPos = new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ());
		if (this.anchorPos != null && this.anchorPos.distanceTo(playerPos) > maxDistance) {
			this.reset();
		}
	}

	public void noteActivity(Vec3d position, ClientConfig config, MinecraftClient client) {
		if (!this.active && config.tracking.autoStart) {
			this.start(client);
		}

		if (!this.active) {
			return;
		}

		if (this.anchorPos == null) {
			this.anchorPos = position;
		}
		this.lastActivityMillis = Util.getMeasuringTimeMs();
	}

	public boolean isActive() {
		return this.active;
	}

	public long getElapsedMillis() {
		return this.active ? Util.getMeasuringTimeMs() - this.startedAtMillis : this.storedDurationMillis;
	}

	public long getRemainingMillis() {
		return Math.max(0L, RESET_WINDOW_MILLIS - getElapsedMillis());
	}

	public int getVaultsSeen() {
		return this.vaultsSeen;
	}

	public int getVaultsOpened() {
		return this.vaultsOpened;
	}

	public int getOminousVaultsOpened() {
		return this.ominousVaultsOpened;
	}

	public int getSpawnersSeen() {
		return this.spawnersSeen;
	}

	public int getSpawnersActivated() {
		return this.spawnersActivated;
	}

	public int getKills() {
		return this.kills;
	}

	public int getKeysUsed() {
		return this.keysUsed;
	}

	public boolean isInsideTrialChamber() {
		return this.insideTrialChamber;
	}

	public void setInsideTrialChamber(boolean insideTrialChamber) {
		this.insideTrialChamber = insideTrialChamber;
	}

	public long getLastActivityMillis() {
		return this.lastActivityMillis;
	}

	public void setChamberCenter(BlockPos chamberCenter) {
		if (chamberCenter != null) {
			this.chamberCenter = chamberCenter.toImmutable();
			if (this.anchorPos == null || this.anchorPos == Vec3d.ZERO) {
				this.anchorPos = chamberCenter.toCenterPos();
			}
		}
	}

	public BlockPos getChamberCenter() {
		return this.chamberCenter;
	}

	public boolean isMarkersEnabled() {
		return this.markersEnabled;
	}

	public void toggleMarkers() {
		this.markersEnabled = !this.markersEnabled;
	}

	public void incrementVaultSeen() {
		if (this.active) {
			this.vaultsSeen++;
		}
	}

	public void incrementVaultOpened(boolean ominous, BlockPos pos) {
		if (!this.active) {
			return;
		}

		this.vaultsOpened++;
		if (ominous) {
			this.ominousVaultsOpened++;
			this.ominousOpenedVaultLocations.add(SessionSnapshot.originFromBlockPos(pos));
		}
		if (pos != null) {
			String location = SessionSnapshot.originFromBlockPos(pos);
			this.openedVaultLocations.add(location);
			this.recentVaultCoords.addFirst(location);
			while (this.recentVaultCoords.size() > 3) {
				this.recentVaultCoords.removeLast();
			}
		}
	}

	public void incrementSpawnerSeen() {
		if (this.active) {
			this.spawnersSeen++;
		}
	}

	public void incrementSpawnerActivated() {
		if (this.active) {
			this.spawnersActivated++;
		}
	}

	public void incrementKills() {
		if (this.active) {
			this.kills++;
		}
	}

	public void incrementKeysUsed() {
		if (this.active) {
			this.keysUsed++;
		}
	}

	public SessionSnapshot captureSnapshot() {
		return new SessionSnapshot(
			this.vaultsSeen > 0 || this.vaultsOpened > 0 || this.spawnersSeen > 0 || this.spawnersActivated > 0 || this.kills > 0 || this.keysUsed > 0 || this.storedDurationMillis > 0L || this.active,
			getElapsedMillis(),
			this.vaultsSeen,
			this.vaultsOpened,
			this.ominousVaultsOpened,
			this.spawnersSeen,
			this.spawnersActivated,
			this.kills,
			this.keysUsed,
			getChamberOrigin()
		);
	}

	public String getChamberOrigin() {
		if (this.chamberCenter != null && this.chamberCenter != BlockPos.ORIGIN) {
			return SessionSnapshot.originFromBlockPos(this.chamberCenter);
		}

		if (this.anchorPos == null) {
			return "";
		}

		return SessionSnapshot.originFromBlockPos(BlockPos.ofFloored(this.anchorPos));
	}

	public List<String> getRecentVaultCoords() {
		return new ArrayList<>(this.recentVaultCoords);
	}

	public Set<String> getOpenedVaultLocations() {
		return new LinkedHashSet<>(this.openedVaultLocations);
	}

	public Set<String> getOminousOpenedVaultLocations() {
		return new LinkedHashSet<>(this.ominousOpenedVaultLocations);
	}
}
