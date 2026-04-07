package com.pheonix.trialtracker.gui;

import com.pheonix.trialtracker.TrialTrackerClient;
import com.pheonix.trialtracker.session.SessionSnapshot;
import com.pheonix.trialtracker.util.TextUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class LastSessionScreen extends Screen {
	private static final int PANEL_WIDTH = 430;
	private static final int PANEL_HEIGHT = 252;

	public LastSessionScreen() {
		super(Text.translatable("trialtracker.screen.last_session"));
	}

	@Override
	protected void init() {
		int left = (this.width - PANEL_WIDTH) / 2;
		int top = Math.max(20, (this.height - PANEL_HEIGHT) / 2);
		int buttonY = top + PANEL_HEIGHT - 34;
		this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.screen.back"), button -> {
			if (this.client != null) {
				this.client.setScreen(new TrialTrackerScreen());
			}
		}).dimensions(left + 110, buttonY, 96, 20).build());
		this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.screen.done"), button -> this.close())
			.dimensions(left + 224, buttonY, 96, 20)
			.build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		ScreenStyles.drawBackdrop(context, this.width, this.height);

		SessionSnapshot snapshot = SessionSnapshot.empty();
		MinecraftClient client = this.client;
		if (client != null) {
			snapshot = TrialTrackerClient.WORLD_DATA.getLastSession(client);
		}

		int left = (this.width - PANEL_WIDTH) / 2;
		int top = Math.max(20, (this.height - PANEL_HEIGHT) / 2);

		ScreenStyles.drawPanel(context, left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF346AEB);
		ScreenStyles.drawInsetPanel(context, left + 16, top + 52, PANEL_WIDTH - 32, 124);
		ScreenStyles.drawInsetPanel(context, left + 16, top + 190, PANEL_WIDTH - 32, 38);
		ScreenStyles.drawDivider(context, left + 16, top + 182, PANEL_WIDTH - 32);
		ScreenStyles.drawHeader(context, this.textRenderer, this.width / 2, top, this.title, Text.translatable("trialtracker.screen.last_session_subtitle"));
		super.render(context, mouseX, mouseY, delta);

		if (!snapshot.isAvailable()) {
			context.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("trialtracker.screen.last_session_empty"), this.width / 2, top + 114, 0xFFD3D9E0);
			return;
		}

		int textX = left + 24;
		int textY = top + 58;
		ScreenStyles.drawSectionLabel(context, this.textRenderer, textX, textY - 14, Text.literal("Last Completed Session"));
		ScreenStyles.drawStatRow(context, this.textRenderer, textX, textY, 118, "Duration", TextUtil.formatDuration(snapshot.getDurationMillis()));
		ScreenStyles.drawStatRow(context, this.textRenderer, textX, textY + 20, 118, "Vaults Seen", Integer.toString(snapshot.getVaultsSeen()));
		ScreenStyles.drawStatRow(context, this.textRenderer, textX, textY + 40, 118, "Vaults Opened", Integer.toString(snapshot.getVaultsOpened()));
		ScreenStyles.drawStatRow(context, this.textRenderer, textX, textY + 60, 118, "Ominous Vaults", Integer.toString(snapshot.getOminousVaultsOpened()));
		ScreenStyles.drawStatRow(context, this.textRenderer, textX, textY + 80, 118, "Spawners Seen", Integer.toString(snapshot.getSpawnersSeen()));
		ScreenStyles.drawStatRow(context, this.textRenderer, textX + 206, textY, 126, "Spawners Triggered", Integer.toString(snapshot.getSpawnersTriggered()));
		ScreenStyles.drawStatRow(context, this.textRenderer, textX + 206, textY + 20, 126, "Mobs Killed", Integer.toString(snapshot.getMobsKilled()));
		ScreenStyles.drawStatRow(context, this.textRenderer, textX + 206, textY + 40, 126, "Keys Used", Integer.toString(snapshot.getKeysUsed()));
		ScreenStyles.drawStatRow(context, this.textRenderer, textX + 206, textY + 60, 126, "Origin", snapshot.getChamberOrigin().isBlank() ? "Unknown" : snapshot.getChamberOrigin());
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
