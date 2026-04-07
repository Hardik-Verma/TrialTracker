package com.pheonix.trialtracker.gui;

import com.pheonix.trialtracker.data.ChamberRecord;
import com.pheonix.trialtracker.util.TextUtil;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class HistoryDetailScreen extends Screen {
	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm").withZone(ZoneId.systemDefault());
	private static final int PANEL_WIDTH = 446;
	private static final int PANEL_HEIGHT = 286;
	private final Screen parent;
	private final ChamberRecord entry;

	public HistoryDetailScreen(Screen parent, ChamberRecord entry) {
		super(Text.translatable("trialtracker.history.detail"));
		this.parent = parent;
		this.entry = entry;
	}

	@Override
	protected void init() {
		int left = (this.width - PANEL_WIDTH) / 2;
		int top = Math.max(18, (this.height - PANEL_HEIGHT) / 2);
		int buttonY = top + PANEL_HEIGHT - 34;
		this.addDrawableChild(ButtonWidget.builder(Text.literal("Rename"), button -> {
			if (this.client != null) {
				this.client.setScreen(new RenameChamberScreen(this, this.entry));
			}
		}).dimensions(left + 42, buttonY, 96, 20).build());
		this.addDrawableChild(ButtonWidget.builder(Text.literal("Show Vault Locations"), button -> {
			if (this.client != null) {
				this.client.setScreen(new VaultLocationsScreen(this, this.entry));
			}
		}).dimensions(left + 154, buttonY, 140, 20).build());
		this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.screen.back"), button -> {
			if (this.client != null) {
				this.client.setScreen(this.parent);
			}
		}).dimensions(left + 310, buttonY, 96, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		ScreenStyles.drawBackdrop(context, this.width, this.height);

		int left = (this.width - PANEL_WIDTH) / 2;
		int top = Math.max(18, (this.height - PANEL_HEIGHT) / 2);

		ScreenStyles.drawPanel(context, left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF346AEB);
		ScreenStyles.drawInsetPanel(context, left + 16, top + 56, PANEL_WIDTH - 32, 172);
		ScreenStyles.drawInsetPanel(context, left + 16, top + 238, PANEL_WIDTH - 32, 34);
		ScreenStyles.drawDivider(context, left + 16, top + 232, PANEL_WIDTH - 32);
		ScreenStyles.drawHeader(context, this.textRenderer, this.width / 2, top, Text.literal(this.entry.getName()), Text.literal(FORMATTER.format(Instant.ofEpochMilli(this.entry.getLastVisitedMillis()))));
		super.render(context, mouseX, mouseY, delta);

		int x = left + 18;
		int y = top + 64;
		ScreenStyles.drawSectionLabel(context, this.textRenderer, x, y - 14, Text.literal("Chamber Details"));
		ScreenStyles.drawStatRow(context, this.textRenderer, x, y, 126, "Coordinates", this.entry.getOrigin());
		ScreenStyles.drawStatRow(context, this.textRenderer, x, y + 18, 126, "Created", FORMATTER.format(Instant.ofEpochMilli(this.entry.getCreatedAtMillis())));
		ScreenStyles.drawStatRow(context, this.textRenderer, x, y + 36, 126, "Updated", FORMATTER.format(Instant.ofEpochMilli(this.entry.getUpdatedAtMillis())));
		ScreenStyles.drawStatRow(context, this.textRenderer, x, y + 54, 126, "First Seen", FORMATTER.format(Instant.ofEpochMilli(this.entry.getFirstSeenMillis())));
		ScreenStyles.drawStatRow(context, this.textRenderer, x, y + 72, 126, "Last Visited", FORMATTER.format(Instant.ofEpochMilli(this.entry.getLastVisitedMillis())));
		ScreenStyles.drawStatRow(context, this.textRenderer, x, y + 90, 126, "Visits", Integer.toString(this.entry.getTotalVisits()));
		ScreenStyles.drawStatRow(context, this.textRenderer, x, y + 108, 126, "Last Duration", TextUtil.formatDuration(this.entry.getLastSessionDurationMillis()));
		ScreenStyles.drawStatRow(context, this.textRenderer, x + 194, y, 136, "Vaults Opened", Integer.toString(this.entry.getTotalVaultsOpened()));
		ScreenStyles.drawStatRow(context, this.textRenderer, x + 194, y + 18, 136, "Ominous Vaults", Integer.toString(this.entry.getTotalOminousVaultsOpened()));
		ScreenStyles.drawStatRow(context, this.textRenderer, x + 194, y + 36, 136, "Spawners Seen", Integer.toString(this.entry.getTotalSpawnersSeen()));
		ScreenStyles.drawStatRow(context, this.textRenderer, x + 194, y + 54, 136, "Spawners Triggered", Integer.toString(this.entry.getTotalSpawnersTriggered()));
		ScreenStyles.drawStatRow(context, this.textRenderer, x + 194, y + 72, 136, "Mobs Killed", Integer.toString(this.entry.getTotalKills()));
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
