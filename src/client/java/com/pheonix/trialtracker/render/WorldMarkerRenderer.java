package com.pheonix.trialtracker.render;

import com.pheonix.trialtracker.TrialTrackerClient;
import com.pheonix.trialtracker.config.ClientConfig;
import com.pheonix.trialtracker.config.VaultRenderMode;
import com.pheonix.trialtracker.data.ChamberWorldData;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;

public final class WorldMarkerRenderer {
	private int particleCooldown;

	public void register() {
		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
	}

	private void tick(MinecraftClient client) {
		ClientConfig config = TrialTrackerClient.CONFIG.getConfig();
		if (!config.general.globalEnabled || !config.markers.enabled || config.markers.vaultRenderMode != VaultRenderMode.NEAR_ONLY || !TrialTrackerClient.SESSION.isMarkersEnabled() || client.world == null || client.player == null) {
			return;
		}

		if (this.particleCooldown-- > 0) {
			return;
		}

		this.particleCooldown = 6;
		ChamberWorldData data = TrialTrackerClient.WORLD_DATA.getActiveData(client);
		if (config.markers.openedVaults) {
			for (String key : data.getOpenedVaults()) {
				boolean ominous = data.getOminousOpenedVaults().contains(key);
				spawnMarker(client, ChamberWorldData.fromKey(key), ominous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.HAPPY_VILLAGER);
			}
		}

		if (config.markers.spawners) {
			for (String key : data.getSeenSpawners()) {
				spawnMarker(client, ChamberWorldData.fromKey(key), ParticleTypes.FLAME);
			}
		}
	}

	private static void spawnMarker(MinecraftClient client, BlockPos pos, ParticleEffect particle) {
		if (client.player == null || client.player.getBlockPos().getSquaredDistance(pos) > 16.0D * 16.0D) {
			return;
		}

		double minX = pos.getX() + 0.15D;
		double maxX = pos.getX() + 0.85D;
		double minY = pos.getY() + 0.1D;
		double maxY = pos.getY() + 0.9D;
		double minZ = pos.getZ() + 0.15D;
		double maxZ = pos.getZ() + 0.85D;

		client.world.addParticleClient(particle, minX, minY, minZ, 0.0D, 0.01D, 0.0D);
		client.world.addParticleClient(particle, maxX, minY, minZ, 0.0D, 0.01D, 0.0D);
		client.world.addParticleClient(particle, minX, minY, maxZ, 0.0D, 0.01D, 0.0D);
		client.world.addParticleClient(particle, maxX, minY, maxZ, 0.0D, 0.01D, 0.0D);
		client.world.addParticleClient(particle, minX, maxY, minZ, 0.0D, 0.01D, 0.0D);
		client.world.addParticleClient(particle, maxX, maxY, minZ, 0.0D, 0.01D, 0.0D);
		client.world.addParticleClient(particle, minX, maxY, maxZ, 0.0D, 0.01D, 0.0D);
		client.world.addParticleClient(particle, maxX, maxY, maxZ, 0.0D, 0.01D, 0.0D);
	}
}
