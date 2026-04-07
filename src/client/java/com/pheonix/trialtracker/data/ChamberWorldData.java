package com.pheonix.trialtracker.data;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.util.math.BlockPos;

public final class ChamberWorldData {
	private final String worldId;
	private final Set<String> seenVaults = new LinkedHashSet<>();
	private final Set<String> openedVaults = new LinkedHashSet<>();
	private final Set<String> ominousOpenedVaults = new LinkedHashSet<>();
	private final Set<String> seenSpawners = new LinkedHashSet<>();
	private final Set<String> activatedSpawners = new LinkedHashSet<>();

	public ChamberWorldData(String worldId) {
		this.worldId = worldId;
	}

	public String getWorldId() {
		return this.worldId;
	}

	public Set<String> getSeenVaults() {
		return this.seenVaults;
	}

	public Set<String> getOpenedVaults() {
		return this.openedVaults;
	}

	public Set<String> getOminousOpenedVaults() {
		return this.ominousOpenedVaults;
	}

	public Set<String> getSeenSpawners() {
		return this.seenSpawners;
	}

	public Set<String> getActivatedSpawners() {
		return this.activatedSpawners;
	}

	public boolean markSeenVault(BlockPos pos) {
		return this.seenVaults.add(asKey(pos));
	}

	public boolean markOpenedVault(BlockPos pos, boolean ominous) {
		String key = asKey(pos);
		this.seenVaults.add(key);
		boolean added = this.openedVaults.add(key);
		if (ominous) {
			this.ominousOpenedVaults.add(key);
		}
		return added;
	}

	public boolean markSeenSpawner(BlockPos pos) {
		return this.seenSpawners.add(asKey(pos));
	}

	public boolean markActivatedSpawner(BlockPos pos) {
		String key = asKey(pos);
		this.seenSpawners.add(key);
		return this.activatedSpawners.add(key);
	}

	public static String asKey(BlockPos pos) {
		return pos.getX() + "," + pos.getY() + "," + pos.getZ();
	}

	public static BlockPos fromKey(String key) {
		String[] parts = key.split(",");
		if (parts.length != 3) {
			return BlockPos.ORIGIN;
		}

		return new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
	}
}
