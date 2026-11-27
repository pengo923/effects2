package de.crazyfx.fx;

/** Basisklasse für einen an-/ausschaltbaren Form-Effekt (gerenderte Geometrie, keine Partikel). */
public abstract class FxEffect {
	private final String id;
	private boolean enabled;

	protected FxEffect(String id) {
		this.id = id;
	}

	public String id() {
		return id;
	}

	/** Übersetzungsschlüssel für den Namen im Menü. */
	public String translationKey() {
		return "crazyfx.effect." + id;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public void toggle() {
		this.enabled = !this.enabled;
	}

	/**
	 * Fügt die Dreiecke dieses Effekts für den aktuellen Frame hinzu.
	 *
	 * @param time      Sekunden seit Start (kontinuierlich)
	 * @param intensity 1 (niedrig) bis 3 (hoch) = Detailgrad
	 */
	public abstract void build(ShapeBatch batch, Frame f, double time, int intensity);
}
