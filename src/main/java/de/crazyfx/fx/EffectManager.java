package de.crazyfx.fx;

import java.util.List;

/** Hält alle Effekte und deren Einstellungen (nur im Speicher, pro Spielstart). */
public final class EffectManager {
	public static final List<FxEffect> EFFECTS = List.of(
			new SwordFanEffect(),
			new FireWingsEffect(),
			new AngelWingsEffect());

	/** 1 = niedrig, 2 = mittel, 3 = hoch */
	private static int intensity = 2;

	private EffectManager() {
	}

	public static int intensity() {
		return intensity;
	}

	public static void cycleIntensity() {
		intensity = intensity % 3 + 1;
	}

	public static void disableAll() {
		for (FxEffect e : EFFECTS) {
			e.setEnabled(false);
		}
	}

	public static boolean anyEnabled() {
		for (FxEffect e : EFFECTS) {
			if (e.isEnabled()) {
				return true;
			}
		}
		return false;
	}
}
