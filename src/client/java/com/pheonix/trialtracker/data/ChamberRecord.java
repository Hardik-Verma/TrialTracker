package com.pheonix.trialtracker.data;

import com.pheonix.trialtracker.session.SessionSnapshot;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ChamberRecord {
	private final String id;
	private String name;
	private final String origin;
	private long createdAtMillis;
	private long updatedAtMillis;
	private long firstSeenMillis;
	private long lastVisitedMillis;
	private int totalVaultsOpened;
	private int totalOminousVaultsOpened;
	private int totalSpawnersSeen;
	private int totalSpawnersTriggered;
	private int totalKills;
	private int totalVisits;
	private long lastSessionDurationMillis;
	private final Set<String> normalVaultLocations = new LinkedHashSet<>();
	private final Set<String> ominousVaultLocations = new LinkedHashSet<>();

	public ChamberRecord(String id, String name, String origin, long createdAtMillis, long updatedAtMillis, long firstSeenMillis, long lastVisitedMillis) {
		this.id = id;
		this.name = name;
		this.origin = origin;
		this.createdAtMillis = createdAtMillis;
		this.updatedAtMillis = updatedAtMillis;
		this.firstSeenMillis = firstSeenMillis;
		this.lastVisitedMillis = lastVisitedMillis;
	}

	public String getId() {
		return this.id;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		if (name != null && !name.isBlank()) {
			this.name = name.trim();
		}
	}

	public String getOrigin() {
		return this.origin;
	}

	public long getCreatedAtMillis() {
		return this.createdAtMillis;
	}

	public long getUpdatedAtMillis() {
		return this.updatedAtMillis;
	}

	public long getFirstSeenMillis() {
		return this.firstSeenMillis;
	}

	public long getLastVisitedMillis() {
		return this.lastVisitedMillis;
	}

	public int getTotalVaultsOpened() {
		return this.totalVaultsOpened;
	}

	public int getTotalOminousVaultsOpened() {
		return this.totalOminousVaultsOpened;
	}

	public int getTotalSpawnersSeen() {
		return this.totalSpawnersSeen;
	}

	public int getTotalSpawnersTriggered() {
		return this.totalSpawnersTriggered;
	}

	public int getTotalKills() {
		return this.totalKills;
	}

	public int getTotalVisits() {
		return this.totalVisits;
	}

	public long getLastSessionDurationMillis() {
		return this.lastSessionDurationMillis;
	}

	public List<String> getNormalVaultLocations() {
		return new ArrayList<>(this.normalVaultLocations);
	}

	public List<String> getOminousVaultLocations() {
		return new ArrayList<>(this.ominousVaultLocations);
	}

	public void recordVisit(SessionSnapshot snapshot, Set<String> normalVaults, Set<String> ominousVaults, long visitedAtMillis) {
		if (this.createdAtMillis == 0L) {
			this.createdAtMillis = visitedAtMillis;
		}
		this.updatedAtMillis = visitedAtMillis;
		this.firstSeenMillis = this.firstSeenMillis == 0L ? visitedAtMillis : Math.min(this.firstSeenMillis, visitedAtMillis);
		this.lastVisitedMillis = Math.max(this.lastVisitedMillis, visitedAtMillis);
		this.totalVisits++;
		this.totalVaultsOpened += snapshot.getVaultsOpened();
		this.totalOminousVaultsOpened += snapshot.getOminousVaultsOpened();
		this.totalSpawnersSeen += snapshot.getSpawnersSeen();
		this.totalSpawnersTriggered += snapshot.getSpawnersTriggered();
		this.totalKills += snapshot.getMobsKilled();
		this.lastSessionDurationMillis = snapshot.getDurationMillis();
		this.normalVaultLocations.addAll(normalVaults);
		this.ominousVaultLocations.addAll(ominousVaults);
	}

	public Map<String, Object> toMap() {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", this.id);
		map.put("name", this.name);
		map.put("origin", this.origin);
		map.put("created_at_millis", this.createdAtMillis);
		map.put("updated_at_millis", this.updatedAtMillis);
		map.put("first_seen_millis", this.firstSeenMillis);
		map.put("last_visited_millis", this.lastVisitedMillis);
		map.put("total_vaults_opened", this.totalVaultsOpened);
		map.put("total_ominous_vaults_opened", this.totalOminousVaultsOpened);
		map.put("total_spawners_seen", this.totalSpawnersSeen);
		map.put("total_spawners_triggered", this.totalSpawnersTriggered);
		map.put("total_kills", this.totalKills);
		map.put("total_visits", this.totalVisits);
		map.put("last_session_duration_millis", this.lastSessionDurationMillis);
		map.put("normal_vault_locations", new ArrayList<>(this.normalVaultLocations));
		map.put("ominous_vault_locations", new ArrayList<>(this.ominousVaultLocations));
		return map;
	}

	public static ChamberRecord fromMap(Object value) {
		if (!(value instanceof Map<?, ?> map)) {
			return null;
		}

		String id = getString(map, "id", "");
		String name = getString(map, "name", "");
		String origin = getString(map, "origin", "");
		if (id.isBlank() || origin.isBlank()) {
			return null;
		}

		ChamberRecord record = new ChamberRecord(
			id,
			name.isBlank() ? id : name,
			origin,
			getLong(map, "created_at_millis", getLong(map, "first_seen_millis", 0L)),
			getLong(map, "updated_at_millis", getLong(map, "last_visited_millis", 0L)),
			getLong(map, "first_seen_millis", 0L),
			getLong(map, "last_visited_millis", 0L)
		);
		record.totalVaultsOpened = getInt(map, "total_vaults_opened", 0);
		record.totalOminousVaultsOpened = getInt(map, "total_ominous_vaults_opened", 0);
		record.totalSpawnersSeen = getInt(map, "total_spawners_seen", 0);
		record.totalSpawnersTriggered = getInt(map, "total_spawners_triggered", 0);
		record.totalKills = getInt(map, "total_kills", 0);
		record.totalVisits = getInt(map, "total_visits", 0);
		record.lastSessionDurationMillis = getLong(map, "last_session_duration_millis", 0L);
		record.normalVaultLocations.addAll(getStringList(map, "normal_vault_locations"));
		record.ominousVaultLocations.addAll(getStringList(map, "ominous_vault_locations"));
		return record;
	}

	private static String getString(Map<?, ?> map, String key, String fallback) {
		Object value = map.get(key);
		return value instanceof String string ? string : fallback;
	}

	private static int getInt(Map<?, ?> map, String key, int fallback) {
		Object value = map.get(key);
		return value instanceof Number number ? number.intValue() : fallback;
	}

	private static long getLong(Map<?, ?> map, String key, long fallback) {
		Object value = map.get(key);
		return value instanceof Number number ? number.longValue() : fallback;
	}

	private static List<String> getStringList(Map<?, ?> map, String key) {
		Object value = map.get(key);
		if (!(value instanceof List<?> list)) {
			return List.of();
		}

		List<String> values = new ArrayList<>();
		for (Object item : list) {
			if (item instanceof String string && !string.isBlank()) {
				values.add(string);
			}
		}
		return values;
	}
}
