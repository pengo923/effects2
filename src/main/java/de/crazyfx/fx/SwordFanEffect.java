package de.crazyfx.fx;

import de.crazyfx.fx.ShapeBatch.V;

/**
 * Fächer aus leuchtenden Eisschwertern hinter dem Spieler (Pfauenrad-Look).
 * Jedes Schwert: weicher Glow, Klinge mit hellem Kern, Parierstange, Griff.
 */
public final class SwordFanEffect extends FxEffect {
	private static final double CENTER_UP = 1.35;
	private static final double CENTER_BACK = 0.75;

	public SwordFanEffect() {
		super("sword_fan");
	}

	@Override
	public void build(ShapeBatch b, Frame f, double time, int intensity) {
		int blades = 13 + 4 * intensity; // 17 / 21 / 25
		double breathe = 1.0 + 0.04 * Math.sin(time * 2.0);

		// zuerst alle Glows (weich, hinten), dann alle Klingen darüber
		for (int pass = 0; pass < 2; pass++) {
			for (int i = 0; i < blades; i++) {
				double u = (i + 0.5) / blades;
				double alpha = Math.toRadians(-105 + 210 * u) * breathe + Math.sin(time * 1.6 + i * 0.9) * 0.025;
				if (pass == 0) {
					glow(b, f, alpha);
				} else {
					blade(b, f, alpha, time, i);
				}
			}
		}
	}

	private static V pt(Frame f, double alpha, double t, double w, float r, float g, float bl, float a) {
		double dr = Math.sin(alpha);
		double du = Math.cos(alpha);
		double nr = du;
		double nu = -dr;
		double right = dr * t + nr * w;
		double up = CENTER_UP + du * t + nu * w;
		double back = CENTER_BACK + 0.05 * t;
		return f.p(right, up, back, r, g, bl, a);
	}

	private void glow(ShapeBatch b, Frame f, double alpha) {
		double[] ts = {0.4, 1.4, 2.7};
		float[] ga = {0.0f, 0.30f, 0.0f};
		java.util.List<V> l = new java.util.ArrayList<>();
		java.util.List<V> c = new java.util.ArrayList<>();
		java.util.List<V> r = new java.util.ArrayList<>();
		for (int k = 0; k < ts.length; k++) {
			l.add(pt(f, alpha, ts[k], -0.20, 0.25f, 0.55f, 1f, 0f));
			c.add(pt(f, alpha, ts[k], 0, 0.35f, 0.70f, 1f, ga[k]));
			r.add(pt(f, alpha, ts[k], 0.20, 0.25f, 0.55f, 1f, 0f));
		}
		b.strip(l, c);
		b.strip(c, r);
	}

	private void blade(ShapeBatch b, Frame f, double alpha, double time, int i) {
		// pulsierender Glanz, der als Welle durch den Fächer läuft
		float pulse = (float) (0.85 + 0.15 * Math.sin(time * 3.0 - i * 0.5));

		// Griff
		b.quad(pt(f, alpha, 0.35, -0.022, 0.35f, 0.55f, 0.9f, 0.85f),
				pt(f, alpha, 0.35, 0.022, 0.35f, 0.55f, 0.9f, 0.85f),
				pt(f, alpha, 0.64, 0.022, 0.45f, 0.65f, 1f, 0.85f),
				pt(f, alpha, 0.64, -0.022, 0.45f, 0.65f, 1f, 0.85f));

		// Parierstange
		b.quad(pt(f, alpha, 0.64, -0.19, 0.55f, 0.85f, 1f, 0.9f),
				pt(f, alpha, 0.64, 0.19, 0.55f, 0.85f, 1f, 0.9f),
				pt(f, alpha, 0.72, 0.19, 0.75f, 0.95f, 1f, 0.9f),
				pt(f, alpha, 0.72, -0.19, 0.75f, 0.95f, 1f, 0.9f));

		// Klinge: Kante (kräftiges Blau) -> Kern (fast weiß)
		double[] ts = {0.72, 1.6, 2.2};
		double[] ws = {0.062, 0.055, 0.030};
		java.util.List<V> l = new java.util.ArrayList<>();
		java.util.List<V> c = new java.util.ArrayList<>();
		java.util.List<V> r = new java.util.ArrayList<>();
		for (int k = 0; k < ts.length; k++) {
			l.add(pt(f, alpha, ts[k], -ws[k], 0.30f, 0.62f, 1f, 0.80f * pulse));
			c.add(pt(f, alpha, ts[k], 0, 0.92f, 0.98f, 1f, 1f));
			r.add(pt(f, alpha, ts[k], ws[k], 0.30f, 0.62f, 1f, 0.80f * pulse));
		}
		b.strip(l, c);
		b.strip(c, r);

		// Spitze
		V tip = pt(f, alpha, 2.45, 0, 0.9f, 0.97f, 1f, 0.95f);
		b.tri(l.get(2), tip, c.get(2));
		b.tri(c.get(2), tip, r.get(2));
	}
}
