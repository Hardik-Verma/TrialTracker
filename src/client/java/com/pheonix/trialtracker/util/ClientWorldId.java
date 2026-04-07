package com.pheonix.trialtracker.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.server.integrated.IntegratedServer;

public final class ClientWorldId {
	private ClientWorldId() {
	}

	public static String resolve(MinecraftClient client) {
		if (client.isIntegratedServerRunning()) {
			IntegratedServer server = client.getServer();
			if (server != null) {
				return "singleplayer/" + server.getSavePath(net.minecraft.util.WorldSavePath.ROOT).getFileName();
			}
		}

		ServerInfo serverInfo = client.getCurrentServerEntry();
		if (serverInfo != null) {
			return "server/" + serverInfo.address;
		}

		return "menu";
	}

	public static String toSafeDirectory(String worldId) {
		return worldId.replaceAll("[^a-zA-Z0-9._-]", "_");
	}
}
