package com.pheonix.trialtracker.tracker;

import com.pheonix.trialtracker.TrialTrackerClient;
import com.pheonix.trialtracker.config.ClientConfig;
import com.pheonix.trialtracker.data.ChamberWorldData;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.VaultBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

public final class VaultTracker {
	private int scanCooldown;

	public void tick(MinecraftClient client) {
		if (client.world == null || client.player == null) {
			return;
		}

		if (this.scanCooldown-- > 0) {
			return;
		}

		this.scanCooldown = 10;
		ClientConfig config = TrialTrackerClient.CONFIG.getConfig();
		int radius = config.tracking.scanRadius;
		BlockPos center = client.player.getBlockPos();
		ChamberWorldData data = TrialTrackerClient.WORLD_DATA.getActiveData(client);

		for (BlockPos pos : BlockPos.iterateOutwards(center, radius, radius, radius)) {
			BlockState state = client.world.getBlockState(pos);
			if (!isVault(state)) {
				continue;
			}

			if (data.markSeenVault(pos.toImmutable())) {
				TrialTrackerClient.SESSION.noteActivity(pos.toCenterPos(), config, client);
				if (TrialTrackerClient.SESSION.isActive()) {
					TrialTrackerClient.SESSION.incrementVaultSeen();
				}
				TrialTrackerClient.scheduleWorldSave();
			}
		}
	}

	public void onVaultUse(MinecraftClient client, BlockPos pos, Item heldItem) {
		if (client.world == null || client.player == null) {
			return;
		}

		if (heldItem != Items.TRIAL_KEY && heldItem != Items.OMINOUS_TRIAL_KEY) {
			return;
		}

		BlockState state = client.world.getBlockState(pos);
		if (!isVault(state)) {
			return;
		}

		if (client.crosshairTarget == null || client.crosshairTarget.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK) {
			return;
		}

		BlockPos targetedPos = ((net.minecraft.util.hit.BlockHitResult) client.crosshairTarget).getBlockPos();
		if (!targetedPos.equals(pos)) {
			return;
		}

		ChamberWorldData data = TrialTrackerClient.WORLD_DATA.getActiveData(client);
		boolean ominous = state.isOf(Blocks.VAULT) && state.contains(VaultBlock.OMINOUS) && state.get(VaultBlock.OMINOUS);
		if (data.markOpenedVault(pos.toImmutable(), ominous)) {
			TrialTrackerClient.SESSION.noteActivity(pos.toCenterPos(), TrialTrackerClient.CONFIG.getConfig(), client);
			if (TrialTrackerClient.SESSION.isActive()) {
				TrialTrackerClient.SESSION.incrementVaultOpened(ominous, pos.toImmutable());
			}
			TrialTrackerClient.scheduleWorldSave();
		}

		TrialTrackerClient.SESSION.incrementKeysUsed();
	}

	private static boolean isVault(BlockState state) {
		return state.isOf(Blocks.VAULT);
	}
}
