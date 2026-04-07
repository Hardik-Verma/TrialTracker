package com.pheonix.trialtracker.data;

import com.pheonix.trialtracker.session.SessionSnapshot;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ChamberHistoryEntry {
	private final String id;
	private final long completedAtMillis;
	private final SessionSnapshot snapshot;

	public ChamberHistoryEntry(String id, long completedAtMillis, SessionSnapshot snapshot) {
		this.id = id;
		this.completedAtMillis = completedAtMillis;
		this.snapshot = snapshot;
	}

	public String getId() {
		return this.id;
	}

	public long getCompletedAtMillis() {
		return this.completedAtMillis;
	}

	public SessionSnapshot getSnapshot() {
		return this.snapshot;
	}

	public Map<String, Object> toMap() {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("id", this.id);
		map.put("completed_at_millis", this.completedAtMillis);
		map.put("snapshot", this.snapshot.toMap());
		return map;
	}

	public static ChamberHistoryEntry fromMap(Object value) {
		if (!(value instanceof Map<?, ?> map)) {
			return null;
		}

		Object id = map.get("id");
		Object completedAt = map.get("completed_at_millis");
		if (!(id instanceof String stringId) || !(completedAt instanceof Number number)) {
			return null;
		}

		return new ChamberHistoryEntry(stringId, number.longValue(), SessionSnapshot.fromMap(map.get("snapshot")));
	}
}
