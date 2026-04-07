package com.pheonix.trialtracker.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.pheonix.trialtracker.TrialTrackerClient;
import com.pheonix.trialtracker.gui.LastSessionScreen;
import com.pheonix.trialtracker.gui.HistoryScreen;
import com.pheonix.trialtracker.gui.TrialTrackerScreen;
import com.pheonix.trialtracker.util.TextUtil;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;

public final class ClientCommands {
	private ClientCommands() {
	}

	public static void register() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> register(dispatcher));
	}

	private static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		if (!TrialTrackerClient.CONFIG.getConfig().commands.enabled) {
			return;
		}

		registerBase(dispatcher);
	}

	private static void registerBase(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(ClientCommandManager.literal("trialtracker")
			.executes(ClientCommands::openGui)
			.then(ClientCommandManager.literal("gui").executes(ClientCommands::openGui))
			.then(ClientCommandManager.literal("start").executes(context -> {
				TrialTrackerClient.SESSION.start(MinecraftClient.getInstance());
				feedback(context, "Session started");
				return 1;
			}))
			.then(ClientCommandManager.literal("stop").executes(context -> {
				TrialTrackerClient.stopSession(MinecraftClient.getInstance());
				feedback(context, "Session stopped");
				return 1;
			}))
			.then(ClientCommandManager.literal("reset").executes(context -> {
				TrialTrackerClient.SESSION.reset();
				feedback(context, "Session reset");
				return 1;
			}))
			.then(ClientCommandManager.literal("last").executes(ClientCommands::openLastSession))
			.then(ClientCommandManager.literal("history").executes(ClientCommands::openHistory))
			.then(ClientCommandManager.literal("hud").executes(context -> {
				TrialTrackerClient.CONFIG.getConfig().hud.enabled = !TrialTrackerClient.CONFIG.getConfig().hud.enabled;
				TrialTrackerClient.CONFIG.save();
				feedback(context, TrialTrackerClient.CONFIG.getConfig().hud.enabled ? "Compact HUD enabled" : "Compact HUD disabled");
				return 1;
			}))
			.then(ClientCommandManager.literal("toggle").executes(context -> {
				TrialTrackerClient.CONFIG.getConfig().general.globalEnabled = !TrialTrackerClient.CONFIG.getConfig().general.globalEnabled;
				TrialTrackerClient.CONFIG.save();
				feedback(context, TrialTrackerClient.CONFIG.getConfig().general.globalEnabled ? "Mod enabled" : "Mod disabled");
				return 1;
			}))
			.then(ClientCommandManager.literal("markers").executes(context -> {
				TrialTrackerClient.SESSION.toggleMarkers();
				feedback(context, TrialTrackerClient.SESSION.isMarkersEnabled() ? "Markers enabled" : "Markers disabled");
				return 1;
			}))
			.then(ClientCommandManager.literal("reload").executes(context -> {
				TrialTrackerClient.reloadConfig();
				feedback(context, "Configuration reloaded");
				return 1;
			})));
	}

	private static int openGui(CommandContext<FabricClientCommandSource> context) {
		MinecraftClient client = MinecraftClient.getInstance();
		client.execute(() -> client.setScreen(new TrialTrackerScreen()));
		feedback(context, "Opened menu");
		return 1;
	}

	private static int openLastSession(CommandContext<FabricClientCommandSource> context) {
		MinecraftClient client = MinecraftClient.getInstance();
		client.execute(() -> client.setScreen(new LastSessionScreen()));
		feedback(context, "Opened last session");
		return 1;
	}

	private static int openHistory(CommandContext<FabricClientCommandSource> context) {
		MinecraftClient client = MinecraftClient.getInstance();
		client.execute(() -> client.setScreen(new HistoryScreen()));
		feedback(context, "Opened chamber history");
		return 1;
	}

	private static void feedback(CommandContext<FabricClientCommandSource> context, String message) {
		context.getSource().sendFeedback(TextUtil.prefixed(message));
	}
}
