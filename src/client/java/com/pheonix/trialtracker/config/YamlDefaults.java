package com.pheonix.trialtracker.config;

import java.util.LinkedHashMap;
import java.util.Map;

public final class YamlDefaults {
	private YamlDefaults() {
	}

	public static Map<String, Object> createRootMap(ClientConfig config) {
		Map<String, Object> root = new LinkedHashMap<>();

		Map<String, Object> general = new LinkedHashMap<>();
		general.put("global_enable", config.general.globalEnabled);
		general.put("auto_hide_hud_outside_chamber", config.general.autoHideHudOutsideChamber);
		general.put("show_leave_message", config.general.showLeaveMessage);
		root.put("general", general);

		Map<String, Object> hud = new LinkedHashMap<>();
		hud.put("enabled", config.hud.enabled);
		hud.put("expanded_default", config.hud.expandedDefault);
		hud.put("x", config.hud.x);
		hud.put("y", config.hud.y);
		hud.put("scale", config.hud.scale);
		root.put("hud", hud);

		Map<String, Object> tracking = new LinkedHashMap<>();
		tracking.put("scan_radius", config.tracking.scanRadius);
		tracking.put("auto_start_session", config.tracking.autoStart);
		tracking.put("auto_reset_distance", config.tracking.autoResetDistance);
		root.put("tracking", tracking);

		Map<String, Object> markers = new LinkedHashMap<>();
		markers.put("enabled", config.markers.enabled);
		markers.put("opened_vaults", config.markers.openedVaults);
		markers.put("seen_vaults", config.markers.seenVaults);
		markers.put("spawners", config.markers.spawners);
		markers.put("vault_render_mode", config.markers.vaultRenderMode.name());
		root.put("markers", markers);

		Map<String, Object> commands = new LinkedHashMap<>();
		commands.put("enabled", config.commands.enabled);
		root.put("commands", commands);

		Map<String, Object> debug = new LinkedHashMap<>();
		debug.put("logging", config.debug.logging);
		root.put("debug", debug);

		return root;
	}

	public static ClientConfig defaults() {
		return new ClientConfig();
	}
}
