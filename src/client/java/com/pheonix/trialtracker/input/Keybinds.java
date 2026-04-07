package com.pheonix.trialtracker.input;

import com.pheonix.trialtracker.TrialTrackerClient;
import com.pheonix.trialtracker.gui.LastSessionScreen;
import com.pheonix.trialtracker.gui.TrialTrackerScreen;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class Keybinds {
	public static KeyBinding toggleHud;
	public static KeyBinding startSession;
	public static KeyBinding stopSession;
	public static KeyBinding resetSession;
	public static KeyBinding openGui;
	public static KeyBinding openLastSession;
	public static KeyBinding toggleMod;
	private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of(TrialTrackerClient.MOD_ID, "keys"));

	private Keybinds() {
	}

	public static void register() {
		openGui = register("open_gui", GLFW.GLFW_KEY_G);
		openLastSession = register("open_last_session", GLFW.GLFW_KEY_H);
		toggleHud = register("toggle_hud", GLFW.GLFW_KEY_J);
		startSession = register("start_session", GLFW.GLFW_KEY_K);
		stopSession = register("stop_session", GLFW.GLFW_KEY_L);
		resetSession = register("reset_session", GLFW.GLFW_KEY_SEMICOLON);
		toggleMod = register("toggle_mod", GLFW.GLFW_KEY_APOSTROPHE);
	}

	public static void handleClientTick(MinecraftClient client) {
		while (openGui.wasPressed()) {
			client.setScreen(new TrialTrackerScreen());
		}

		while (openLastSession.wasPressed()) {
			client.setScreen(new LastSessionScreen());
		}

		while (toggleHud.wasPressed()) {
			TrialTrackerClient.CONFIG.getConfig().hud.enabled = !TrialTrackerClient.CONFIG.getConfig().hud.enabled;
			TrialTrackerClient.CONFIG.save();
			sendMessage(client, TrialTrackerClient.CONFIG.getConfig().hud.enabled ? "Compact HUD enabled" : "Compact HUD disabled");
		}

		while (toggleMod.wasPressed()) {
			TrialTrackerClient.CONFIG.getConfig().general.globalEnabled = !TrialTrackerClient.CONFIG.getConfig().general.globalEnabled;
			TrialTrackerClient.CONFIG.save();
			sendMessage(client, TrialTrackerClient.CONFIG.getConfig().general.globalEnabled ? "Mod enabled" : "Mod disabled");
		}

		while (startSession.wasPressed()) {
			TrialTrackerClient.SESSION.start(client);
			sendMessage(client, "Session started");
		}

		while (stopSession.wasPressed()) {
			TrialTrackerClient.stopSession(client);
			sendMessage(client, "Session stopped");
		}

		while (resetSession.wasPressed()) {
			TrialTrackerClient.SESSION.reset();
			sendMessage(client, "Session reset");
		}
	}

	private static KeyBinding register(String id, int keyCode) {
		return KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.trialtracker." + id,
			InputUtil.Type.KEYSYM,
			keyCode,
			CATEGORY
		));
	}

	private static void sendMessage(MinecraftClient client, String message) {
		TrialTrackerClient.sendPlayerMessage(client, message);
	}
}
