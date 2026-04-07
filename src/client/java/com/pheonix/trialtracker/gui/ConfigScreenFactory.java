package com.pheonix.trialtracker.gui;

import com.pheonix.trialtracker.TrialTrackerClient;
import com.pheonix.trialtracker.config.ClientConfig;
import com.pheonix.trialtracker.config.VaultRenderMode;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ConfigScreenFactory {
	private ConfigScreenFactory() {
	}

	public static Screen create(Screen parent) {
		ClientConfig copy = TrialTrackerClient.CONFIG.getConfig().copy();
		ConfigBuilder builder = ConfigBuilder.create()
			.setParentScreen(parent)
			.setTitle(Text.translatable("trialtracker.screen.title"))
			.setSavingRunnable(() -> TrialTrackerClient.applyConfig(copy));

		ConfigEntryBuilder entries = builder.entryBuilder();

		ConfigCategory general = builder.getOrCreateCategory(Text.translatable("trialtracker.config.category.general"));
		general.addEntry(entries.startBooleanToggle(Text.translatable("trialtracker.config.general.global_enable"), copy.general.globalEnabled)
			.setDefaultValue(true)
			.setSaveConsumer(value -> copy.general.globalEnabled = value)
			.build());
		general.addEntry(entries.startBooleanToggle(Text.translatable("trialtracker.config.general.auto_hide_hud_outside_chamber"), copy.general.autoHideHudOutsideChamber)
			.setDefaultValue(true)
			.setSaveConsumer(value -> copy.general.autoHideHudOutsideChamber = value)
			.build());
		general.addEntry(entries.startBooleanToggle(Text.translatable("trialtracker.config.general.show_leave_message"), copy.general.showLeaveMessage)
			.setDefaultValue(true)
			.setSaveConsumer(value -> copy.general.showLeaveMessage = value)
			.build());
		general.addEntry(entries.startBooleanToggle(Text.translatable("trialtracker.config.commands.enabled"), copy.commands.enabled)
			.setDefaultValue(true)
			.setSaveConsumer(value -> copy.commands.enabled = value)
			.build());

		ConfigCategory hud = builder.getOrCreateCategory(Text.translatable("trialtracker.config.category.hud"));
		hud.addEntry(entries.startBooleanToggle(Text.translatable("trialtracker.config.hud.enabled"), copy.hud.enabled)
			.setDefaultValue(false)
			.setSaveConsumer(value -> copy.hud.enabled = value)
			.build());
		hud.addEntry(entries.startBooleanToggle(Text.translatable("trialtracker.config.hud.expanded_default"), copy.hud.expandedDefault)
			.setDefaultValue(false)
			.setSaveConsumer(value -> copy.hud.expandedDefault = value)
			.build());
		hud.addEntry(entries.startIntField(Text.translatable("trialtracker.config.hud.x"), copy.hud.x)
			.setDefaultValue(8)
			.setSaveConsumer(value -> copy.hud.x = value)
			.build());
		hud.addEntry(entries.startIntField(Text.translatable("trialtracker.config.hud.y"), copy.hud.y)
			.setDefaultValue(8)
			.setSaveConsumer(value -> copy.hud.y = value)
			.build());
		hud.addEntry(entries.startDoubleField(Text.translatable("trialtracker.config.hud.scale"), copy.hud.scale)
			.setDefaultValue(1.0D)
			.setMin(0.5D)
			.setMax(3.0D)
			.setSaveConsumer(value -> copy.hud.scale = value)
			.build());

		ConfigCategory tracking = builder.getOrCreateCategory(Text.translatable("trialtracker.config.category.tracking"));
		tracking.addEntry(entries.startIntSlider(Text.translatable("trialtracker.config.tracking.scan_radius"), copy.tracking.scanRadius, 2, 32)
			.setDefaultValue(8)
			.setSaveConsumer(value -> copy.tracking.scanRadius = value)
			.build());
		tracking.addEntry(entries.startBooleanToggle(Text.translatable("trialtracker.config.tracking.auto_start_session"), copy.tracking.autoStart)
			.setDefaultValue(false)
			.setSaveConsumer(value -> copy.tracking.autoStart = value)
			.build());
		tracking.addEntry(entries.startIntField(Text.translatable("trialtracker.config.tracking.auto_reset_distance"), copy.tracking.autoResetDistance)
			.setDefaultValue(256)
			.setSaveConsumer(value -> copy.tracking.autoResetDistance = value)
			.build());

		ConfigCategory markers = builder.getOrCreateCategory(Text.translatable("trialtracker.config.category.markers"));
		markers.addEntry(entries.startBooleanToggle(Text.translatable("trialtracker.config.markers.enabled"), copy.markers.enabled)
			.setDefaultValue(true)
			.setSaveConsumer(value -> copy.markers.enabled = value)
			.build());
		markers.addEntry(entries.startBooleanToggle(Text.translatable("trialtracker.config.markers.opened_vaults"), copy.markers.openedVaults)
			.setDefaultValue(true)
			.setSaveConsumer(value -> copy.markers.openedVaults = value)
			.build());
		markers.addEntry(entries.startBooleanToggle(Text.translatable("trialtracker.config.markers.seen_vaults"), copy.markers.seenVaults)
			.setDefaultValue(true)
			.setSaveConsumer(value -> copy.markers.seenVaults = value)
			.build());
		markers.addEntry(entries.startBooleanToggle(Text.translatable("trialtracker.config.markers.spawners"), copy.markers.spawners)
			.setDefaultValue(true)
			.setSaveConsumer(value -> copy.markers.spawners = value)
			.build());
		markers.addEntry(entries.startEnumSelector(Text.translatable("trialtracker.config.markers.vault_render_mode"), VaultRenderMode.class, copy.markers.vaultRenderMode)
			.setDefaultValue(VaultRenderMode.NEAR_ONLY)
			.setEnumNameProvider(mode -> Text.translatable("trialtracker.config.markers.vault_render_mode." + mode.name().toLowerCase(java.util.Locale.ROOT)))
			.setSaveConsumer(value -> copy.markers.vaultRenderMode = value)
			.build());

		ConfigCategory debug = builder.getOrCreateCategory(Text.translatable("trialtracker.config.category.debug"));
		debug.addEntry(entries.startBooleanToggle(Text.translatable("trialtracker.config.debug.logging"), copy.debug.logging)
			.setDefaultValue(false)
			.setSaveConsumer(value -> copy.debug.logging = value)
			.build());

		return builder.build();
	}
}
