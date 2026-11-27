package de.crazyfx.fx;

import java.util.ArrayList;
import java.util.List;

import de.crazyfx.fx.ShapeBatch.V;

/**
 * Zwei große Flügel aus Flammenfedern. Jede Feder ist ein gebogenes, spitz
 * zulaufendes Band mit Verlauf von tiefem Orange (Ansatz) zu transparentem Gelb (Spitze).
 * Zwei Lagen: breite, dunklere Außenfedern und schmale, helle Innenfedern.
 */
public final class FireWingsEffect extends FxEffect {
	private static final double SHOULDER_UP = 1.25;
	private static final double SHOULDER_BACK = 0.20;
	private static final int SEGMENTS = 6;

	public FireWingsEffect() {
		super("fire_wings");
	}

	@Override
	public void build(ShapeBatch b, Frame f, double time, int intensity) {
		int feathers = 8 + 3 * intensity; // 11 / 14 / 17

		for (int layer = 0; layer < 2; layer++) {
			for (int side = -1; side <= 1; side += 2) {
				for (int i = 0; i < feathers; i++) {
					double u = i / (double) (feathers - 1);
					feather(b, f, side, u, i, time, layer);
				}
			}
		}
	}

	private void feather(ShapeBatch b, Frame f, int side, double u, int i, double time, int layer) {
		// Winkel von der Senkrechten: 6° (innen, steil) bis 72° (außen, flach)
		double phi0 = Math.toRadians(6 + 66 * u);
		double baseLen = 2.55 - 1.45 * Math.abs(u - 0.28);
		double wobble = 1.0 + 0.05 * Math.sin(time * 5.0 + i * 1.3 + side);
		double len = baseLen * wobble * (layer == 0 ? 1.0 : 0.82);
		double maxW = layer == 0 ? 0.20 : 0.085;

		List<V> left = new ArrayList<>();
		List<V> right = new ArrayList<>();

		double pr = side * 0.16; // aktuelle Position (rechts/oben)
		double pu = SHOULDER_UP;

		for (int k = 0; k <= SEGMENTS; k++) {
			double s = k / (double) SEGMENTS;
			// Feder krümmt sich zur Spitze hin leicht nach oben
			double phi = phi0 * (1.0 - 0.35 * s) + 0.04 * Math.sin(time * 4.0 + i + s * 5.0);
			double dr = side * Math.sin(phi);
			double du = Math.cos(phi);
			if (k > 0) {
				double step = len / SEGMENTS;
				pr += dr * step;
				pu += du * step;
			}
			double nr = du; // Normale in der Flügelebene
			double nu = -dr;
			double w = maxW * Math.sin(Math.PI * (0.12 + 0.88 * s)) * (1.0 - 0.55 * s * s);
			if (k == SEGMENTS) {
				w = 0;
			}
			double back = SHOULDER_BACK + 0.08 * s * len + 0.015 * i / 10.0 * layer;

			float[] c = color(s, layer);
			float edgeA = c[3] * 0.55f;
			left.add(f.p(pr - nr * w * side, pu - nu * w * side, back, c[0], c[1] * 0.85f, c[2], edgeA));
			right.add(f.p(pr + nr * w * side, pu + nu * w * side, back, c[0], c[1] * 0.85f, c[2], edgeA));
		}

		// Mittellinie mit voller Deckkraft
		List<V> mid = new ArrayList<>();
		for (int k = 0; k <= SEGMENTS; k++) {
			V l = left.get(k);
			V r = right.get(k);
			float s = k / (float) SEGMENTS;
			float[] c = color(s, layer);
			mid.add(new V((l.x() + r.x()) / 2, (l.y() + r.y()) / 2, (l.z() + r.z()) / 2, c[0], c[1], c[2], c[3]));
		}
		b.strip(left, mid);
		b.strip(mid, right);
	}

	/** Farbverlauf entlang der Feder: dunkelrot-orange -> orange -> gelb, Alpha nimmt zur Spitze ab. */
	private static float[] color(double s, int layer) {
		float r = 1.0f;
		float g;
		float bl;
		float a;
		if (layer == 0) {
			g = (float) (0.22 + 0.55 * s);
			bl = (float) (0.0 + 0.10 * s);
			a = (float) (0.92 * (1.0 - Math.pow(s, 2.2)) + 0.04);
		} else {
			g = (float) (0.65 + 0.30 * s);
			bl = (float) (0.15 + 0.35 * s);
			a = (float) (0.95 * (1.0 - Math.pow(s, 1.8)));
		}
		return new float[] {r, g, bl, Math.max(0f, a)};
	}
}
