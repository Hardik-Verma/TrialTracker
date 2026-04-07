package com.pheonix.trialtracker.tracker;

import com.pheonix.trialtracker.TrialTrackerClient;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.Box;

public final class KillTracker {
	private final Set<UUID> counted = new HashSet<>();

	public void tick(MinecraftClient client) {
		if (!TrialTrackerClient.SESSION.isActive() || client.world == null || client.player == null) {
			this.counted.clear();
			return;
		}

		Box box = client.player.getBoundingBox().expand(24.0D);
		for (LivingEntity entity : client.world.getEntitiesByClass(LivingEntity.class, box, this::isTrackableMob)) {
			if (entity.isDead() || entity.isRemoved() || entity.getHealth() <= 0.0F) {
				if (this.counted.add(entity.getUuid())) {
					TrialTrackerClient.SESSION.incrementKills();
				}
			}
		}
	}

	private boolean isTrackableMob(LivingEntity entity) {
		return entity instanceof MobEntity && entity != MinecraftClient.getInstance().player;
	}
}
