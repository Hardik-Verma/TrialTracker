package com.pheonix.trialtracker.gui;

import com.pheonix.trialtracker.TrialTrackerClient;
import com.pheonix.trialtracker.data.ChamberRecord;
import com.pheonix.trialtracker.util.TextUtil;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class HistoryScreen extends Screen {
	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy").withZone(ZoneId.systemDefault());
	private static final int PANEL_WIDTH = 492;
	private static final int PANEL_HEIGHT = 302;
	private int scrollOffset;

	public HistoryScreen() {
		super(Text.translatable("trialtracker.history.title"));
	}

	@Override
	protected void init() {
		rebuildWidgets();
	}

	private void rebuildWidgets() {
		this.clearChildren();
		List<ChamberRecord> history = this.client == null ? List.of() : TrialTrackerClient.WORLD_DATA.getChambers(this.client);

		int left = (this.width - PANEL_WIDTH) / 2;
		int top = Math.max(18, (this.height - PANEL_HEIGHT) / 2);
		int visibleRows = 7;
		int baseX = left + 24;
		int baseY = top + 72;
		int lastIndex = Math.min(history.size(), this.scrollOffset + visibleRows);
		for (int index = this.scrollOffset; index < lastIndex; index++) {
			ChamberRecord entry = history.get(index);
			int rowY = baseY + (index - this.scrollOffset) * 26;
			String label = entry.getName() + "  |  " + DATE_FORMAT.format(Instant.ofEpochMilli(entry.getLastVisitedMillis())) + "  |  " + entry.getTotalVisits() + " visits";
			this.addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> {
				if (this.client != null) {
					this.client.setScreen(new HistoryDetailScreen(this, entry));
				}
			}).dimensions(baseX, rowY, 388, 20).build());
		}

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Up"), button -> {
			this.scrollOffset = Math.max(0, this.scrollOffset - 1);
			rebuildWidgets();
		}).dimensions(left + 420, top + 72, 46, 20).build());
		this.addDrawableChild(ButtonWidget.builder(Text.literal("Down"), button -> {
			this.scrollOffset = Math.max(0, Math.min(Math.max(0, history.size() - visibleRows), this.scrollOffset + 1));
			rebuildWidgets();
		}).dimensions(left + 420, top + 98, 46, 20).build());
		this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.screen.back"), button -> {
			if (this.client != null) {
				this.client.setScreen(new TrialTrackerScreen());
			}
		}).dimensions(left + 196, top + PANEL_HEIGHT - 36, 100, 20).build());
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		List<ChamberRecord> history = this.client == null ? List.of() : TrialTrackerClient.WORLD_DATA.getChambers(this.client);
		int maxOffset = Math.max(0, history.size() - 7);
		if (verticalAmount < 0 && this.scrollOffset < maxOffset) {
			this.scrollOffset++;
			rebuildWidgets();
			return true;
		}
		if (verticalAmount > 0 && this.scrollOffset > 0) {
			this.scrollOffset--;
			rebuildWidgets();
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		ScreenStyles.drawBackdrop(context, this.width, this.height);
		int left = (this.width - PANEL_WIDTH) / 2;
		int top = Math.max(18, (this.height - PANEL_HEIGHT) / 2);
		ScreenStyles.drawPanel(context, left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF8A5CF6);
		ScreenStyles.drawInsetPanel(context, left + 16, top + 60, PANEL_WIDTH - 32, 190);
		ScreenStyles.drawInsetPanel(context, left + 16, top + 258, PANEL_WIDTH - 32, 30);
		ScreenStyles.drawDivider(context, left + 16, top + 252, PANEL_WIDTH - 32);
		ScreenStyles.drawHeader(context, this.textRenderer, this.width / 2, top, this.title, Text.translatable("trialtracker.history.subtitle"));
		ScreenStyles.drawSectionLabel(context, this.textRenderer, left + 24, top + 48, Text.literal("Saved Chambers"));
		super.render(context, mouseX, mouseY, delta);
		if (this.client != null && TrialTrackerClient.WORLD_DATA.getChambers(this.client).isEmpty()) {
			context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("No saved chambers yet. Start a run or use Save Current Chamber."), this.width / 2, top + 152, 0xFFD3D9E0);
		}
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
