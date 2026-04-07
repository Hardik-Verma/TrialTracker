package com.pheonix.trialtracker.gui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class ScreenStyles {
	private ScreenStyles() {
	}

	public static void drawBackdrop(DrawContext context, int width, int height) {
		context.fillGradient(0, 0, width, height, 0xF0181B22, 0xF00B0D12);
		context.fillGradient(0, 0, width, height / 3, 0x302AA8A1, 0x00000000);
	}

	public static void drawPanel(DrawContext context, int left, int top, int width, int height, int accentColor) {
		context.fill(left, top, left + width, top + height, 0xE814181E);
		context.fill(left, top, left + width, top + 3, accentColor);
		context.fill(left + 1, top + 1, left + width - 1, top + height - 1, 0x1CFFFFFF);
	}

	public static void drawInsetPanel(DrawContext context, int left, int top, int width, int height) {
		context.fill(left, top, left + width, top + height, 0x7011161B);
		context.fill(left, top, left + width, top + 1, 0x22FFFFFF);
		context.fill(left, top + height - 1, left + width, top + height, 0x22000000);
	}

	public static void drawDivider(DrawContext context, int left, int y, int width) {
		context.fill(left, y, left + width, y + 1, 0x30FFFFFF);
	}

	public static void drawHeader(DrawContext context, TextRenderer textRenderer, int centerX, int top, Text title, Text subtitle) {
		context.drawCenteredTextWithShadow(textRenderer, title, centerX, top + 14, 0xFFF1F5F8);
		context.drawCenteredTextWithShadow(textRenderer, subtitle, centerX, top + 30, 0xFF9BB1BA);
	}

	public static void drawSectionLabel(DrawContext context, TextRenderer textRenderer, int x, int y, Text label) {
		context.drawText(textRenderer, label, x, y, 0xFF7FC7C2, false);
	}

	public static void drawStatRow(DrawContext context, TextRenderer textRenderer, int x, int y, int labelWidth, String label, String value) {
		context.drawText(textRenderer, label, x, y, 0xFF8397AB, false);
		context.drawText(textRenderer, value, x + labelWidth, y, 0xFFF0F4F8, false);
	}
}
