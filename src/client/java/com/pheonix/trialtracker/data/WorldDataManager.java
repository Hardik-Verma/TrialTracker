package com.pheonix.trialtracker.data;

import com.pheonix.trialtracker.TrialTrackerClient;
import com.pheonix.trialtracker.session.SessionSnapshot;
import com.pheonix.trialtracker.util.ClientWorldId;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.representer.Representer;

public final class WorldDataManager {
	private final Path rootPath;
	private final Yaml yaml;
	private String loadedWorldId = "";
	private ChamberWorldData activeData = new ChamberWorldData("unbound");
	private SessionSnapshot lastSession = SessionSnapshot.empty();
	private final List<ChamberRecord> chambers = new ArrayList<>();
	private int nextChamberIndex = 1;

	public record SaveResult(boolean saved, boolean created, ChamberRecord chamber) {
	}

	public WorldDataManager() {
		this.rootPath = FabricLoader.getInstance().getGameDir().resolve("trialtracker").resolve("world-data");
		DumperOptions options = new DumperOptions();
		options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
		options.setPrettyFlow(true);
		options.setIndent(2);
		this.yaml = new Yaml(new SafeConstructor(new LoaderOptions()), new Representer(options), options);
	}

	public ChamberWorldData getActiveData(MinecraftClient client) {
		String currentWorldId = ClientWorldId.resolve(client);
		if (!currentWorldId.equals(this.loadedWorldId)) {
			LoadedWorldState loadedState = this.loadData(currentWorldId);
			this.activeData = loadedState.data();
			this.lastSession = loadedState.lastSession();
			this.chambers.clear();
			this.chambers.addAll(loadedState.chambers());
			this.nextChamberIndex = loadedState.nextChamberIndex();
			this.loadedWorldId = currentWorldId;
		}

		return this.activeData;
	}

	public SessionSnapshot getLastSession(MinecraftClient client) {
		getActiveData(client);
		return this.lastSession;
	}

	public void setLastSession(MinecraftClient client, SessionSnapshot snapshot) {
		getActiveData(client);
		this.lastSession = snapshot;
		saveState();
	}

	public List<ChamberRecord> getChambers(MinecraftClient client) {
		getActiveData(client);
		this.chambers.sort(Comparator.comparingLong(ChamberRecord::getUpdatedAtMillis).reversed());
		return Collections.unmodifiableList(this.chambers);
	}

	public ChamberRecord getChamber(MinecraftClient client, String id) {
		getActiveData(client);
		for (ChamberRecord chamber : this.chambers) {
			if (chamber.getId().equals(id)) {
				return chamber;
			}
		}
		return null;
	}

	public SaveResult recordChamberVisit(MinecraftClient client, SessionSnapshot snapshot, Set<String> normalVaults, Set<String> ominousVaults) {
		getActiveData(client);
		String origin = snapshot.getChamberOrigin();
		if (!hasMeaningfulData(snapshot) || origin.isBlank()) {
			return new SaveResult(false, false, null);
		}

		long now = System.currentTimeMillis();
		ChamberRecord record = getChamberByOrigin(origin);
		boolean created = false;
		if (record == null) {
			record = new ChamberRecord(origin, "Trial Chamber #" + this.nextChamberIndex++, origin, now, now, now, now);
			this.chambers.add(record);
			created = true;
		}
		record.recordVisit(snapshot, normalVaults, ominousVaults, now);
		saveState();
		return new SaveResult(true, created, record);
	}

	public void renameChamber(MinecraftClient client, String id, String newName) {
		ChamberRecord chamber = getChamber(client, id);
		if (chamber == null) {
			return;
		}

		chamber.setName(newName);
		saveState();
	}

	public void flush() {
		if (!this.loadedWorldId.isBlank()) {
			saveState();
		}
	}

	public void resetLoadedWorld() {
		this.flush();
		this.loadedWorldId = "";
		this.activeData = new ChamberWorldData("unbound");
		this.lastSession = SessionSnapshot.empty();
		this.chambers.clear();
		this.nextChamberIndex = 1;
	}

	public void saveData(ChamberWorldData data) {
		this.activeData = data;
		saveState();
	}

	private ChamberRecord getChamberByOrigin(String origin) {
		int[] target = parseOrigin(origin);
		if (target == null) {
			return null;
		}

		for (ChamberRecord chamber : this.chambers) {
			int[] existing = parseOrigin(chamber.getOrigin());
			if (existing != null && squaredDistance(existing, target) <= 12 * 12) {
				return chamber;
			}
		}
		return null;
	}

	private static boolean hasMeaningfulData(SessionSnapshot snapshot) {
		return snapshot.isAvailable() && (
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

	private static int[] parseOrigin(String origin) {
		String[] parts = origin.split(",");
		if (parts.length != 3) {
			return null;
		}

		try {
			return new int[] {
				Integer.parseInt(parts[0].trim()),
				Integer.parseInt(parts[1].trim()),
				Integer.parseInt(parts[2].trim())
			};
		} catch (NumberFormatException exception) {
			return null;
		}
	}

	private static int squaredDistance(int[] first, int[] second) {
		int dx = first[0] - second[0];
		int dy = first[1] - second[1];
		int dz = first[2] - second[2];
		return dx * dx + dy * dy + dz * dz;
	}

	private LoadedWorldState loadData(String worldId) {
		Path filePath = getWorldFile(worldId);
		try {
			Files.createDirectories(filePath.getParent());
			if (Files.notExists(filePath)) {
				ChamberWorldData created = new ChamberWorldData(worldId);
				saveState(created, SessionSnapshot.empty(), List.of(), 1);
				return new LoadedWorldState(created, SessionSnapshot.empty(), List.of(), 1);
			}

			try (Reader reader = Files.newBufferedReader(filePath)) {
				Object loaded = this.yaml.load(reader);
				if (loaded instanceof Map<?, ?> map) {
					return fromMap(worldId, map);
				}
			}
		} catch (IOException exception) {
			TrialTrackerClient.LOGGER.error("Failed to load TrialTracker world data for {}", worldId, exception);
		}

		return new LoadedWorldState(new ChamberWorldData(worldId), SessionSnapshot.empty(), List.of(), 1);
	}

	private void saveState() {
		saveState(this.activeData, this.lastSession, this.chambers, this.nextChamberIndex);
	}

	private void saveState(ChamberWorldData data, SessionSnapshot snapshot, List<ChamberRecord> chamberRecords, int nextIndex) {
		Path filePath = getWorldFile(data.getWorldId());
		try {
			Files.createDirectories(filePath.getParent());
			try (Writer writer = Files.newBufferedWriter(filePath)) {
				this.yaml.dump(toMap(data, snapshot, chamberRecords, nextIndex), writer);
			}
		} catch (IOException exception) {
			TrialTrackerClient.LOGGER.error("Failed to save TrialTracker world data for {}", data.getWorldId(), exception);
		}
	}

	private Path getWorldFile(String worldId) {
		String safeWorldId = ClientWorldId.toSafeDirectory(worldId);
		return this.rootPath.resolve(safeWorldId).resolve("data.yml");
	}

	private static LoadedWorldState fromMap(String worldId, Map<?, ?> map) {
		ChamberWorldData data = new ChamberWorldData(worldId);
		readStringList(map.get("seen_vaults")).forEach(data.getSeenVaults()::add);
		readStringList(map.get("opened_vaults")).forEach(data.getOpenedVaults()::add);
		readStringList(map.get("ominous_opened_vaults")).forEach(data.getOminousOpenedVaults()::add);
		readStringList(map.get("seen_spawners")).forEach(data.getSeenSpawners()::add);
		readStringList(map.get("activated_spawners")).forEach(data.getActivatedSpawners()::add);
		return new LoadedWorldState(
			data,
			SessionSnapshot.fromMap(map.get("last_session")),
			readChambers(map.get("chambers")),
			readNextIndex(map.get("next_chamber_index"))
		);
	}

	private static Map<String, Object> toMap(ChamberWorldData data, SessionSnapshot snapshot, List<ChamberRecord> chamberRecords, int nextIndex) {
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("world_id", data.getWorldId());
		map.put("seen_vaults", new ArrayList<>(data.getSeenVaults()));
		map.put("opened_vaults", new ArrayList<>(data.getOpenedVaults()));
		map.put("ominous_opened_vaults", new ArrayList<>(data.getOminousOpenedVaults()));
		map.put("seen_spawners", new ArrayList<>(data.getSeenSpawners()));
		map.put("activated_spawners", new ArrayList<>(data.getActivatedSpawners()));
		map.put("last_session", snapshot.toMap());
		map.put("next_chamber_index", nextIndex);
		List<Map<String, Object>> chambers = new ArrayList<>();
		for (ChamberRecord chamber : chamberRecords) {
			chambers.add(chamber.toMap());
		}
		map.put("chambers", chambers);
		return map;
	}

	private static List<String> readStringList(Object value) {
		if (!(value instanceof List<?> list)) {
			return List.of();
		}

		List<String> strings = new ArrayList<>();
		for (Object entry : list) {
			if (entry instanceof String string && !string.isBlank()) {
				strings.add(string);
			}
		}

		return strings;
	}

	private static List<ChamberRecord> readChambers(Object value) {
		if (!(value instanceof List<?> list)) {
			return List.of();
		}

		List<ChamberRecord> chambers = new ArrayList<>();
		for (Object item : list) {
			ChamberRecord chamber = ChamberRecord.fromMap(item);
			if (chamber != null) {
				chambers.add(chamber);
			}
		}
		return chambers;
	}

	private static int readNextIndex(Object value) {
		if (value instanceof Number number) {
			return Math.max(1, number.intValue());
		}
		return 1;
	}

	private record LoadedWorldState(ChamberWorldData data, SessionSnapshot lastSession, List<ChamberRecord> chambers, int nextChamberIndex) {
	}
}
