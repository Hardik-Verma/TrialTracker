package com.pheonix.trialtracker.tracker;

import com.pheonix.trialtracker.TrialTrackerClient;
import com.pheonix.trialtracker.config.ClientConfig;
import com.pheonix.trialtracker.data.ChamberWorldData;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.block.enums.TrialSpawnerState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

public final class TrialSpawnerTracker {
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
			if (!state.isOf(Blocks.TRIAL_SPAWNER)) {
				continue;
			}

			if (data.markSeenSpawner(pos.toImmutable())) {
				TrialTrackerClient.SESSION.noteActivity(pos.toCenterPos(), config, client);
				if (TrialTrackerClient.SESSION.isActive()) {
					TrialTrackerClient.SESSION.incrementSpawnerSeen();
				}
			}

			BlockEntity blockEntity = client.world.getBlockEntity(pos);
			if (blockEntity instanceof TrialSpawnerBlockEntity spawnerBlockEntity) {
				TrialSpawnerState spawnerState = spawnerBlockEntity.getSpawnerState();
				if (spawnerState != TrialSpawnerState.INACTIVE && data.markActivatedSpawner(pos.toImmutable())) {
					TrialTrackerClient.SESSION.noteActivity(pos.toCenterPos(), config, client);
					if (TrialTrackerClient.SESSION.isActive()) {
						TrialTrackerClient.SESSION.incrementSpawnerActivated();
					}
				}
			}
		}

		TrialTrackerClient.scheduleWorldSave();
	}
}
