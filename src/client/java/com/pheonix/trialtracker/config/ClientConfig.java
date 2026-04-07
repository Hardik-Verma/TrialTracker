package com.pheonix.trialtracker.config;

public final class ClientConfig {
	public final General general = new General();
	public final Hud hud = new Hud();
	public final Tracking tracking = new Tracking();
	public final Markers markers = new Markers();
	public final Commands commands = new Commands();
	public final Debug debug = new Debug();

	public ClientConfig copy() {
		ClientConfig copy = new ClientConfig();
		copy.general.globalEnabled = this.general.globalEnabled;
		copy.general.autoHideHudOutsideChamber = this.general.autoHideHudOutsideChamber;
		copy.general.showLeaveMessage = this.general.showLeaveMessage;

		copy.hud.enabled = this.hud.enabled;
		copy.hud.expandedDefault = this.hud.expandedDefault;
		copy.hud.x = this.hud.x;
		copy.hud.y = this.hud.y;
		copy.hud.scale = this.hud.scale;

		copy.tracking.scanRadius = this.tracking.scanRadius;
		copy.tracking.autoStart = this.tracking.autoStart;
		copy.tracking.autoResetDistance = this.tracking.autoResetDistance;

		copy.markers.enabled = this.markers.enabled;
		copy.markers.openedVaults = this.markers.openedVaults;
		copy.markers.seenVaults = this.markers.seenVaults;
		copy.markers.spawners = this.markers.spawners;
		copy.markers.vaultRenderMode = this.markers.vaultRenderMode;

		copy.commands.enabled = this.commands.enabled;

		copy.debug.logging = this.debug.logging;
		return copy;
	}

	public static final class General {
		public boolean globalEnabled = true;
		public boolean autoHideHudOutsideChamber = true;
		public boolean showLeaveMessage = true;
	}

	public static final class Hud {
		public boolean enabled = false;
		public boolean expandedDefault = false;
		public int x = 8;
		public int y = 8;
		public double scale = 1.0D;
	}

	public static final class Tracking {
		public int scanRadius = 8;
		public boolean autoStart = false;
		public int autoResetDistance = 256;
	}

	public static final class Markers {
		public boolean enabled = true;
		public boolean openedVaults = true;
		public boolean seenVaults = true;
		public boolean spawners = true;
		public VaultRenderMode vaultRenderMode = VaultRenderMode.NEAR_ONLY;
	}

	public static final class Commands {
		public boolean enabled = true;
	}

	public static final class Debug {
		public boolean logging = false;
	}
}
