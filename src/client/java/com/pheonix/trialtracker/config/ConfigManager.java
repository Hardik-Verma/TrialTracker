package com.pheonix.trialtracker.config;

import com.pheonix.trialtracker.TrialTrackerClient;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.representer.Representer;

public final class ConfigManager {
	private final Path configPath;
	private final Yaml yaml;
	private ClientConfig config = YamlDefaults.defaults();

	public ConfigManager() {
		this.configPath = FabricLoader.getInstance().getConfigDir().resolve(TrialTrackerClient.MOD_ID).resolve("config.yml");
		DumperOptions options = new DumperOptions();
		options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
		options.setPrettyFlow(true);
		options.setIndent(2);
		this.yaml = new Yaml(new SafeConstructor(new LoaderOptions()), new Representer(options), options);
	}

	public ClientConfig getConfig() {
		return this.config;
	}

	public void load() {
		try {
			Files.createDirectories(this.configPath.getParent());
			if (Files.notExists(this.configPath)) {
				this.config = YamlDefaults.defaults();
				this.save();
				return;
			}

			try (Reader reader = Files.newBufferedReader(this.configPath)) {
				Object loaded = this.yaml.load(reader);
				this.config = loaded instanceof Map<?, ?> map ? fromMap(map) : YamlDefaults.defaults();
			}

			this.save();
		} catch (IOException exception) {
			TrialTrackerClient.LOGGER.error("Failed to load TrialTracker config", exception);
			this.config = YamlDefaults.defaults();
		}
	}

	public void save() {
		try {
			Files.createDirectories(this.configPath.getParent());
			try (Writer writer = Files.newBufferedWriter(this.configPath)) {
				this.yaml.dump(YamlDefaults.createRootMap(this.config), writer);
			}
		} catch (IOException exception) {
			TrialTrackerClient.LOGGER.error("Failed to save TrialTracker config", exception);
		}
	}

	public void update(ClientConfig updated) {
		this.config = updated.copy();
		this.save();
	}

	@SuppressWarnings("unchecked")
	private static ClientConfig fromMap(Map<?, ?> map) {
		ClientConfig config = YamlDefaults.defaults();

		Object generalObj = map.get("general");
		if (generalObj instanceof Map<?, ?> general) {
			config.general.globalEnabled = getBoolean(general, "global_enable", config.general.globalEnabled);
			config.general.autoHideHudOutsideChamber = getBoolean(general, "auto_hide_hud_outside_chamber", config.general.autoHideHudOutsideChamber);
			config.general.showLeaveMessage = getBoolean(general, "show_leave_message", config.general.showLeaveMessage);
		}

		Object hudObj = map.get("hud");
		if (hudObj instanceof Map<?, ?> hud) {
			config.hud.enabled = getBoolean(hud, "enabled", config.hud.enabled);
			config.hud.expandedDefault = getBoolean(hud, "expanded_default", config.hud.expandedDefault);
			config.hud.x = getInt(hud, "x", config.hud.x, 0, 4000);
			config.hud.y = getInt(hud, "y", config.hud.y, 0, 4000);
			config.hud.scale = getDouble(hud, "scale", config.hud.scale, 0.5D, 3.0D);
		}

		Object trackingObj = map.get("tracking");
		if (trackingObj instanceof Map<?, ?> tracking) {
			config.tracking.scanRadius = getInt(tracking, "scan_radius", config.tracking.scanRadius, 2, 32);
			config.tracking.autoStart = getBoolean(tracking, "auto_start_session", getBoolean(tracking, "auto_start", config.tracking.autoStart));
			config.tracking.autoResetDistance = getInt(tracking, "auto_reset_distance", config.tracking.autoResetDistance, 16, 4096);
		}

		Object markersObj = map.get("markers");
		if (markersObj instanceof Map<?, ?> markers) {
			config.markers.enabled = getBoolean(markers, "enabled", config.markers.enabled);
			config.markers.openedVaults = getBoolean(markers, "opened_vaults", config.markers.openedVaults);
			config.markers.seenVaults = getBoolean(markers, "seen_vaults", config.markers.seenVaults);
			config.markers.spawners = getBoolean(markers, "spawners", config.markers.spawners);
			config.markers.vaultRenderMode = getEnum(markers, "vault_render_mode", VaultRenderMode.class, config.markers.vaultRenderMode);
		}

		Object commandsObj = map.get("commands");
		if (commandsObj instanceof Map<?, ?> commands) {
			config.commands.enabled = getBoolean(commands, "enabled", config.commands.enabled);
		}

		Object debugObj = map.get("debug");
		if (debugObj instanceof Map<?, ?> debug) {
			config.debug.logging = getBoolean(debug, "logging", config.debug.logging);
		}

		return config;
	}

	private static boolean getBoolean(Map<?, ?> map, String key, boolean fallback) {
		Object value = map.get(key);
		return value instanceof Boolean bool ? bool : fallback;
	}

	private static int getInt(Map<?, ?> map, String key, int fallback, int min, int max) {
		Object value = map.get(key);
		if (value instanceof Number number) {
			return clamp(number.intValue(), min, max);
		}

		return fallback;
	}

	private static double getDouble(Map<?, ?> map, String key, double fallback, double min, double max) {
		Object value = map.get(key);
		if (value instanceof Number number) {
			double parsed = number.doubleValue();
			return Math.max(min, Math.min(max, parsed));
		}

		return fallback;
	}

	private static String getString(Map<?, ?> map, String key, String fallback) {
		Object value = map.get(key);
		return value instanceof String string && !string.isBlank() ? string : fallback;
	}

	private static <E extends Enum<E>> E getEnum(Map<?, ?> map, String key, Class<E> type, E fallback) {
		Object value = map.get(key);
		if (value instanceof String string) {
			try {
				return Enum.valueOf(type, string.toUpperCase(java.util.Locale.ROOT));
			} catch (IllegalArgumentException ignored) {
				return fallback;
			}
		}

		return fallback;
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}
}
