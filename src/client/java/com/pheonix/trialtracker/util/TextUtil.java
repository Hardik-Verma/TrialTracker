package com.pheonix.trialtracker.util;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class TextUtil {
	private TextUtil() {
	}

	public static Text prefixed(String content) {
		return Text.literal("[")
			.formatted(Formatting.DARK_GRAY)
			.append(Text.literal("TrialTracker").formatted(Formatting.AQUA))
			.append(Text.literal("] ").formatted(Formatting.DARK_GRAY))
			.append(Text.literal(content).formatted(Formatting.WHITE));
	}

	public static MutableText labelValue(String label, String value, Formatting valueColor) {
		return Text.literal(label + ": ").formatted(Formatting.GRAY).append(Text.literal(value).formatted(valueColor));
	}

	public static String formatDuration(long millis) {
		long totalSeconds = Math.max(0L, millis / 1000L);
		long minutes = totalSeconds / 60L;
		long seconds = totalSeconds % 60L;
		return String.format("%02d:%02d", minutes, seconds);
	}
}
