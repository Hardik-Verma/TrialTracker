package com.pheonix.trialtracker.hud;

import com.pheonix.trialtracker.TrialTrackerClient;
import com.pheonix.trialtracker.config.ClientConfig;
import com.pheonix.trialtracker.session.TrialSession;
import com.pheonix.trialtracker.util.TextUtil;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;

public final class HudRenderer {
	public void register() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.of(TrialTrackerClient.MOD_ID, "session_hud"), this::onHudRender);
	}

	public void onHudRender(DrawContext drawContext, RenderTickCounter tickCounter) {
		MinecraftClient client = MinecraftClient.getInstance();
		ClientConfig config = TrialTrackerClient.CONFIG.getConfig();
		TrialSession session = TrialTrackerClient.SESSION;
		if (!config.general.globalEnabled || !config.hud.enabled || client.options.hudHidden || client.player == null) {
			return;
		}

		if (config.general.autoHideHudOutsideChamber && !session.isInsideTrialChamber()) {
			return;
		}

		List<String> lines = new ArrayList<>();
		lines.add("TrialTracker");
		lines.add("Status: " + (session.isActive() ? "Active" : "Idle"));
		lines.add("Elapsed: " + TextUtil.formatDuration(session.getElapsedMillis()));
		lines.add("Vaults Opened: " + session.getVaultsOpened());
		lines.add("Spawners Triggered: " + session.getSpawnersActivated());

		float scale = (float) config.hud.scale;
		int x = config.hud.x;
		int y = config.hud.y;
		int maxWidth = 0;
		for (String line : lines) {
			maxWidth = Math.max(maxWidth, client.textRenderer.getWidth(line));
		}

		int lineHeight = Math.max(12, Math.round(12 * scale));
		int width = Math.max(maxWidth + 14, Math.round((maxWidth + 14) * scale));
		int height = lines.size() * lineHeight + 8;
		drawContext.fill(x - 6, y - 6, x - 6 + width, y - 6 + height, 0xB2161C22);
		drawContext.fill(x - 6, y - 6, x - 6 + width, y - 3, 0xFF2AA8A1);

		for (int index = 0; index < lines.size(); index++) {
			int color = index == 0 ? 0xFFE8F8F8 : 0xFFD6DEE3;
			drawContext.drawText(client.textRenderer, lines.get(index), x, y + index * lineHeight, color, false);
		}
	}
}
