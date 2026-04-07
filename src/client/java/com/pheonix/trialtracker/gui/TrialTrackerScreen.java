package com.pheonix.trialtracker.gui;

import com.pheonix.trialtracker.TrialTrackerClient;
import com.pheonix.trialtracker.config.VaultRenderMode;
import com.pheonix.trialtracker.session.TrialSession;
import com.pheonix.trialtracker.util.TextUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class TrialTrackerScreen extends Screen {
	private static final int PANEL_WIDTH = 430;
	private static final int PANEL_HEIGHT = 334;
	private ButtonWidget startButton;
	private ButtonWidget stopButton;
	private ButtonWidget resetButton;
	private ButtonWidget saveButton;
	private ButtonWidget lastSessionButton;
	private ButtonWidget historyButton;
	private ButtonWidget configButton;
	private ButtonWidget toggleHudButton;
	private ButtonWidget toggleMarkersButton;
	private ButtonWidget closeButton;

	public TrialTrackerScreen() {
		super(Text.translatable("trialtracker.screen.title"));
	}

	@Override
	protected void init() {
		int left = (this.width - PANEL_WIDTH) / 2;
		int top = Math.max(20, (this.height - PANEL_HEIGHT) / 2);
		int buttonWidth = 122;
		int buttonHeight = 20;
		int gap = 10;
		int firstColumn = left + 22;
		int secondColumn = firstColumn + buttonWidth + gap;
		int thirdColumn = secondColumn + buttonWidth + gap;
		int firstRow = top + 188;
		int secondRow = firstRow + buttonHeight + 8;
		int thirdRow = secondRow + buttonHeight + 8;
		int fourthRow = thirdRow + buttonHeight + 8;

		this.startButton = this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.screen.start"), button -> TrialTrackerClient.SESSION.start(this.client))
			.dimensions(firstColumn, firstRow, buttonWidth, buttonHeight)
			.build());
		this.stopButton = this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.screen.stop"), button -> {
			if (this.client != null) {
				TrialTrackerClient.stopSession(this.client);
			}
		}).dimensions(secondColumn, firstRow, buttonWidth, buttonHeight).build());
		this.resetButton = this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.screen.reset"), button -> TrialTrackerClient.SESSION.reset())
			.dimensions(thirdColumn, firstRow, buttonWidth, buttonHeight)
			.build());
		this.saveButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Save Current Chamber"), button -> {
			if (this.client != null) {
				TrialTrackerClient.saveCurrentChamber(this.client, true);
			}
		}).dimensions(firstColumn, secondRow, buttonWidth, buttonHeight).build());
		this.lastSessionButton = this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.screen.last_session"), button -> {
			if (this.client != null) {
				this.client.setScreen(new LastSessionScreen());
			}
		}).dimensions(secondColumn, secondRow, buttonWidth, buttonHeight).build());
		this.historyButton = this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.history.title"), button -> {
			if (this.client != null) {
				this.client.setScreen(new HistoryScreen());
			}
		}).dimensions(thirdColumn, secondRow, buttonWidth, buttonHeight).build());
		this.configButton = this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.screen.config"), button -> {
			if (this.client != null) {
				this.client.setScreen(ConfigScreenFactory.create(this));
			}
		}).dimensions(firstColumn, thirdRow, buttonWidth, buttonHeight).build());
		this.toggleHudButton = this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.screen.toggle_hud"), button -> {
			TrialTrackerClient.CONFIG.getConfig().hud.enabled = !TrialTrackerClient.CONFIG.getConfig().hud.enabled;
			TrialTrackerClient.CONFIG.save();
		}).dimensions(secondColumn, thirdRow, buttonWidth, buttonHeight).build());
		this.toggleMarkersButton = this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.screen.toggle_markers"), button -> TrialTrackerClient.SESSION.toggleMarkers())
			.dimensions(thirdColumn, thirdRow, buttonWidth, buttonHeight)
			.build());
		this.closeButton = this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.screen.close"), button -> this.close())
			.dimensions(secondColumn, fourthRow, buttonWidth, buttonHeight)
			.build());

		updateButtonStates();
	}

	private void updateButtonStates() {
		TrialSession session = TrialTrackerClient.SESSION;
		boolean hasSessionData = session.isActive()
			|| session.getElapsedMillis() > 0L
			|| session.getVaultsSeen() > 0
			|| session.getVaultsOpened() > 0
			|| session.getOminousVaultsOpened() > 0
			|| session.getSpawnersSeen() > 0
			|| session.getSpawnersActivated() > 0
			|| session.getKills() > 0
			|| session.getKeysUsed() > 0;
		this.startButton.active = !session.isActive();
		this.stopButton.active = session.isActive();
		this.resetButton.active = hasSessionData;
		this.saveButton.active = TrialTrackerClient.hasSavableChamberData();
		this.lastSessionButton.active = true;
		this.historyButton.active = true;
		this.configButton.active = true;
		this.toggleHudButton.active = true;
		this.toggleMarkersButton.active = true;
		this.closeButton.active = true;
	}

	@Override
	public void tick() {
		super.tick();
		updateButtonStates();
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		TrialSession session = TrialTrackerClient.SESSION;
		int left = (this.width - PANEL_WIDTH) / 2;
		int top = Math.max(20, (this.height - PANEL_HEIGHT) / 2);
		int statsLeft = left + 22;
		int statsTop = top + 58;
		int columnGap = 196;

		ScreenStyles.drawBackdrop(context, this.width, this.height);
		ScreenStyles.drawPanel(context, left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF2AA8A1);
		ScreenStyles.drawInsetPanel(context, left + 16, top + 50, PANEL_WIDTH - 32, 96);
		ScreenStyles.drawInsetPanel(context, left + 16, top + 176, PANEL_WIDTH - 32, 118);
		ScreenStyles.drawDivider(context, left + 16, top + 164, PANEL_WIDTH - 32);
		ScreenStyles.drawHeader(context, this.textRenderer, this.width / 2, top, this.title, Text.translatable("trialtracker.screen.subtitle"));
		ScreenStyles.drawSectionLabel(context, this.textRenderer, statsLeft, statsTop - 16, Text.translatable("trialtracker.screen.current_stats"));
		ScreenStyles.drawStatRow(context, this.textRenderer, statsLeft, statsTop, 112, "Status", session.isActive() ? "Active" : "Idle");
		ScreenStyles.drawStatRow(context, this.textRenderer, statsLeft, statsTop + 18, 112, "Elapsed", TextUtil.formatDuration(session.getElapsedMillis()));
		ScreenStyles.drawStatRow(context, this.textRenderer, statsLeft, statsTop + 36, 112, "Vaults Seen", Integer.toString(session.getVaultsSeen()));
		ScreenStyles.drawStatRow(context, this.textRenderer, statsLeft, statsTop + 54, 112, "Vaults Opened", Integer.toString(session.getVaultsOpened()));
		ScreenStyles.drawStatRow(context, this.textRenderer, statsLeft, statsTop + 72, 112, "Ominous Vaults", Integer.toString(session.getOminousVaultsOpened()));
		ScreenStyles.drawStatRow(context, this.textRenderer, statsLeft + columnGap, statsTop, 128, "Spawners Seen", Integer.toString(session.getSpawnersSeen()));
		ScreenStyles.drawStatRow(context, this.textRenderer, statsLeft + columnGap, statsTop + 18, 128, "Spawners Triggered", Integer.toString(session.getSpawnersActivated()));
		ScreenStyles.drawStatRow(context, this.textRenderer, statsLeft + columnGap, statsTop + 36, 128, "Mobs Killed", Integer.toString(session.getKills()));
		ScreenStyles.drawStatRow(context, this.textRenderer, statsLeft + columnGap, statsTop + 54, 128, "Keys Used", Integer.toString(session.getKeysUsed()));
		ScreenStyles.drawStatRow(context, this.textRenderer, statsLeft + columnGap, statsTop + 72, 128, "Inside Chamber", session.isInsideTrialChamber() ? "Yes" : "No");
		ScreenStyles.drawSectionLabel(context, this.textRenderer, statsLeft, top + 172, Text.literal("Actions"));

		if (TrialTrackerClient.CONFIG.getConfig().markers.vaultRenderMode == VaultRenderMode.COORDS_ONLY && !session.getRecentVaultCoords().isEmpty()) {
			ScreenStyles.drawStatRow(context, this.textRenderer, statsLeft, top + 308, 112, "Recent Vaults", String.join(" | ", session.getRecentVaultCoords()));
		}

		super.render(context, mouseX, mouseY, delta);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
