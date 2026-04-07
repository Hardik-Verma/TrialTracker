package com.pheonix.trialtracker.gui;

import com.pheonix.trialtracker.TrialTrackerClient;
import com.pheonix.trialtracker.data.ChamberRecord;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class RenameChamberScreen extends Screen {
	private final Screen parent;
	private final ChamberRecord chamber;
	private TextFieldWidget nameField;

	public RenameChamberScreen(Screen parent, ChamberRecord chamber) {
		super(Text.literal("Rename Chamber"));
		this.parent = parent;
		this.chamber = chamber;
	}

	@Override
	protected void init() {
		int panelWidth = 360;
		int panelHeight = 168;
		int left = (this.width - panelWidth) / 2;
		int top = Math.max(20, (this.height - panelHeight) / 2);

		this.nameField = new TextFieldWidget(this.textRenderer, left + 28, top + 72, 304, 20, Text.literal("Name"));
		this.nameField.setMaxLength(48);
		this.nameField.setText(this.chamber.getName());
		this.nameField.setFocused(true);
		this.addSelectableChild(this.nameField);
		this.setInitialFocus(this.nameField);

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Save"), button -> saveAndClose())
			.dimensions(left + 76, top + 116, 90, 20)
			.build());
		this.addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), button -> closeToParent())
			.dimensions(left + 194, top + 116, 90, 20)
			.build());
	}

	private void saveAndClose() {
		if (this.client != null) {
			TrialTrackerClient.WORLD_DATA.renameChamber(this.client, this.chamber.getId(), this.nameField.getText());
			ChamberRecord updated = TrialTrackerClient.WORLD_DATA.getChamber(this.client, this.chamber.getId());
			this.client.setScreen(updated == null ? this.parent : new HistoryDetailScreen(new HistoryScreen(), updated));
		}
	}

	private void closeToParent() {
		if (this.client != null) {
			this.client.setScreen(this.parent);
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		ScreenStyles.drawBackdrop(context, this.width, this.height);

		int panelWidth = 360;
		int panelHeight = 182;
		int left = (this.width - panelWidth) / 2;
		int top = Math.max(20, (this.height - panelHeight) / 2);
		ScreenStyles.drawPanel(context, left, top, panelWidth, panelHeight, 0xFFEAAC3A);
		ScreenStyles.drawInsetPanel(context, left + 16, top + 56, panelWidth - 32, 54);
		ScreenStyles.drawInsetPanel(context, left + 16, top + 122, panelWidth - 32, 32);
		ScreenStyles.drawHeader(context, this.textRenderer, this.width / 2, top, this.title, Text.literal("Edit the chamber name"));
		super.render(context, mouseX, mouseY, delta);
		ScreenStyles.drawSectionLabel(context, this.textRenderer, left + 28, top + 56, Text.literal("Display Name"));
		this.nameField.render(context, mouseX, mouseY, delta);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
