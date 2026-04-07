package com.pheonix.trialtracker.session;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.util.math.BlockPos;

public final class SessionSnapshot {
	private static final SessionSnapshot EMPTY = new SessionSnapshot(false, 0L, 0, 0, 0, 0, 0, 0, 0, "");

	private final boolean available;
	private final long durationMillis;
	private final int vaultsSeen;
	private final int vaultsOpened;
	private final int ominousVaultsOpened;
	private final int spawnersSeen;
	private final int spawnersTriggered;
	private final int mobsKilled;
	private final int keysUsed;
	private final String chamberOrigin;

	public SessionSnapshot(
		boolean available,
		long durationMillis,
		int vaultsSeen,
		int vaultsOpened,
		int ominousVaultsOpened,
		int spawnersSeen,
		int spawnersTriggered,
		int mobsKilled,
		int keysUsed,
		String chamberOrigin
	) {
		this.available = available;
		this.durationMillis = durationMillis;
		this.vaultsSeen = vaultsSeen;
		this.vaultsOpened = vaultsOpened;
		this.ominousVaultsOpened = ominousVaultsOpened;
		this.spawnersSeen = spawnersSeen;
		this.spawnersTriggered = spawnersTriggered;
		this.mobsKilled = mobsKilled;
		this.keysUsed = keysUsed;
		this.chamberOrigin = chamberOrigin;
	}

	public static SessionSnapshot empty() {
		return EMPTY;
	}

	public boolean isAvailable() {
		return this.available;
	}

	public long getDurationMillis() {
		return this.durationMillis;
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

	public int getSpawnersTriggered() {
		return this.spawnersTriggered;
	}

	public int getMobsKilled() {
		return this.mobsKilled;
	}

	public int getKeysUsed() {
		return this.keysUsed;
	}

	public String getChamberOrigin() {
		return this.chamberOrigin;
	}

	public Map<String, Object> toMap() {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("available", this.available);
		map.put("duration_millis", this.durationMillis);
		map.put("vaults_seen", this.vaultsSeen);
		map.put("vaults_opened", this.vaultsOpened);
		map.put("ominous_vaults_opened", this.ominousVaultsOpened);
		map.put("spawners_seen", this.spawnersSeen);
		map.put("spawners_triggered", this.spawnersTriggered);
		map.put("mobs_killed", this.mobsKilled);
		map.put("keys_used", this.keysUsed);
		map.put("chamber_origin", this.chamberOrigin);
		return map;
	}

	public static SessionSnapshot fromMap(Object value) {
		if (!(value instanceof Map<?, ?> map)) {
			return empty();
		}

		return new SessionSnapshot(
			getBoolean(map, "available", false),
			getLong(map, "duration_millis", 0L),
			getInt(map, "vaults_seen", 0),
			getInt(map, "vaults_opened", 0),
			getInt(map, "ominous_vaults_opened", 0),
			getInt(map, "spawners_seen", 0),
			getInt(map, "spawners_triggered", 0),
			getInt(map, "mobs_killed", 0),
			getInt(map, "keys_used", 0),
			getString(map, "chamber_origin", "")
		);
	}

	public static String originFromBlockPos(BlockPos pos) {
		return pos == null ? "" : pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
	}

	private static boolean getBoolean(Map<?, ?> map, String key, boolean fallback) {
		Object value = map.get(key);
		return value instanceof Boolean bool ? bool : fallback;
	}

	private static int getInt(Map<?, ?> map, String key, int fallback) {
		Object value = map.get(key);
		return value instanceof Number number ? number.intValue() : fallback;
	}

	private static long getLong(Map<?, ?> map, String key, long fallback) {
		Object value = map.get(key);
		return value instanceof Number number ? number.longValue() : fallback;
	}

	private static String getString(Map<?, ?> map, String key, String fallback) {
		Object value = map.get(key);
		return value instanceof String string ? string : fallback;
	}
}
