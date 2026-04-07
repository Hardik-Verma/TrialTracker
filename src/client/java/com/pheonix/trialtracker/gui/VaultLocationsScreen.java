package com.pheonix.trialtracker.gui;

import com.pheonix.trialtracker.data.ChamberRecord;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class VaultLocationsScreen extends Screen {
	private static final int PANEL_WIDTH = 446;
	private static final int PANEL_HEIGHT = 292;
	private final Screen parent;
	private final ChamberRecord chamber;
	private int scrollOffset;

	public VaultLocationsScreen(Screen parent, ChamberRecord chamber) {
		super(Text.literal("Vault Locations"));
		this.parent = parent;
		this.chamber = chamber;
	}

	@Override
	protected void init() {
		int left = (this.width - PANEL_WIDTH) / 2;
		int top = Math.max(18, (this.height - PANEL_HEIGHT) / 2);
		this.addDrawableChild(ButtonWidget.builder(Text.literal("Up"), button -> {
			this.scrollOffset = Math.max(0, this.scrollOffset - 1);
		}).dimensions(left + 382, top + 70, 46, 20).build());
		this.addDrawableChild(ButtonWidget.builder(Text.literal("Down"), button -> {
			this.scrollOffset = Math.min(getMaxOffset(), this.scrollOffset + 1);
		}).dimensions(left + 382, top + 96, 46, 20).build());
		this.addDrawableChild(ButtonWidget.builder(Text.translatable("trialtracker.screen.back"), button -> {
			if (this.client != null) {
				this.client.setScreen(this.parent);
			}
		}).dimensions(left + 173, top + PANEL_HEIGHT - 36, 100, 20).build());
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		int maxOffset = getMaxOffset();
		if (verticalAmount < 0 && this.scrollOffset < maxOffset) {
			this.scrollOffset++;
			return true;
		}
		if (verticalAmount > 0 && this.scrollOffset > 0) {
			this.scrollOffset--;
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		ScreenStyles.drawBackdrop(context, this.width, this.height);

		int left = (this.width - PANEL_WIDTH) / 2;
		int top = Math.max(18, (this.height - PANEL_HEIGHT) / 2);
		ScreenStyles.drawPanel(context, left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF42A5F5);
		ScreenStyles.drawInsetPanel(context, left + 16, top + 60, PANEL_WIDTH - 32, 188);
		ScreenStyles.drawInsetPanel(context, left + 16, top + 252, PANEL_WIDTH - 32, 28);
		ScreenStyles.drawDivider(context, left + 16, top + 246, PANEL_WIDTH - 32);
		ScreenStyles.drawHeader(context, this.textRenderer, this.width / 2, top, this.title, Text.literal(this.chamber.getName()));
		super.render(context, mouseX, mouseY, delta);

		int normalX = left + 22;
		int ominousX = left + 230;
		int startY = top + 74;
		ScreenStyles.drawSectionLabel(context, this.textRenderer, normalX, startY - 14, Text.literal("Normal Vaults"));
		ScreenStyles.drawSectionLabel(context, this.textRenderer, ominousX, startY - 14, Text.literal("Ominous Vaults"));
		drawList(context, normalX, startY, this.chamber.getNormalVaultLocations(), "No opened normal vaults");
		drawList(context, ominousX, startY, this.chamber.getOminousVaultLocations(), "No opened ominous vaults");
	}

	private void drawList(DrawContext context, int x, int startY, List<String> entries, String emptyText) {
		if (entries.isEmpty()) {
			context.drawText(this.textRenderer, emptyText, x, startY, 0xFFD0D8DF, false);
			return;
		}

		int end = Math.min(entries.size(), this.scrollOffset + 5);
		for (int index = this.scrollOffset; index < end; index++) {
			context.drawText(this.textRenderer, entries.get(index), x, startY + (index - this.scrollOffset) * 18, 0xFFF0F4F8, false);
		}
	}

	private int getMaxOffset() {
		return Math.max(0, Math.max(this.chamber.getNormalVaultLocations().size(), this.chamber.getOminousVaultLocations().size()) - 5);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
