package de.crazyfx.fx;

import java.util.ArrayList;
import java.util.List;

import de.crazyfx.fx.ShapeBatch.V;

/**
 * Weiße Engelsflügel aus feinen, langen Federstrahlen, goldener Heiligenschein
 * und eine rotierende Spielkarte (Pik-Ass) über dem Kopf.
 */
public final class AngelWingsEffect extends FxEffect {
	public AngelWingsEffect() {
		super("angel_wings");
	}

	@Override
	public void build(ShapeBatch b, Frame f, double time, int intensity) {
		wings(b, f, time, intensity);
		halo(b, f, time);
		card(b, f, time);
	}

	private void wings(ShapeBatch b, Frame f, double time, int intensity) {
		int rays = 16 + 5 * intensity; // 21 / 26 / 31
		double sh = 1.35;
		double back0 = 0.2;
		double beat = Math.sin(time * 1.5) * 0.05;

		for (int side = -1; side <= 1; side += 2) {
			// weicher Schimmer hinter dem Flügel
			double span = 2.9;
			b.tri(f.p(side * 0.15, sh, back0, 1f, 1f, 1f, 0.22f),
					f.p(side * span, sh + 0.2 + beat * 3, back0 + 0.15, 0.8f, 0.9f, 1f, 0f),
					f.p(side * (span - 0.5), sh + 1.5 + beat * 4, back0 + 0.15, 0.8f, 0.9f, 1f, 0f));
			b.tri(f.p(side * 0.15, sh, back0, 1f, 1f, 1f, 0.22f),
					f.p(side * (span - 0.5), sh - 0.9, back0 + 0.15, 0.8f, 0.9f, 1f, 0f),
					f.p(side * span, sh + 0.2 + beat * 3, back0 + 0.15, 0.8f, 0.9f, 1f, 0f));

			for (int i = 0; i < rays; i++) {
				double u = i / (double) (rays - 1);
				// -22° (leicht nach unten) bis 58° (steil nach oben) gegenüber der Waagerechten
				double phi = Math.toRadians(-22 + 80 * u) + beat;
				double len = 1.6 + 1.5 * (1.0 - Math.abs(u - 0.4) * 1.1);
				len *= 1.0 + 0.02 * Math.sin(time * 2.0 + i);
				double w = 0.035;

				double dr = side * Math.cos(phi);
				double du = Math.sin(phi);
				double nr = -du * side;
				double nu = dr * side;
				// Strahl als schmales Dreieck: weiß am Ansatz, transparent zur Spitze
				V a1 = f.p(side * 0.15 + nr * w, sh + nu * w, back0, 1f, 1f, 1f, 0.95f);
				V a2 = f.p(side * 0.15 - nr * w, sh - nu * w, back0, 1f, 1f, 1f, 0.95f);
				V m1 = f.p(side * 0.15 + dr * len * 0.5 + nr * w * 0.7, sh + du * len * 0.5 + nu * w * 0.7,
						back0 + 0.04 * len, 0.95f, 0.98f, 1f, 0.8f);
				V m2 = f.p(side * 0.15 + dr * len * 0.5 - nr * w * 0.7, sh + du * len * 0.5 - nu * w * 0.7,
						back0 + 0.04 * len, 0.95f, 0.98f, 1f, 0.8f);
				V tip = f.p(side * 0.15 + dr * len, sh + du * len, back0 + 0.08 * len, 0.85f, 0.95f, 1f, 0.05f);
				b.quad(a1, a2, m2, m1);
				b.tri(m1, m2, tip);
			}
		}
	}

	private void halo(ShapeBatch b, Frame f, double time) {
		int n = 40;
		double y = 2.35 + 0.03 * Math.sin(time * 2.0);
		double rIn = 0.30;
		double rOut = 0.40;
		for (int i = 0; i < n; i++) {
			double a0 = i * 2 * Math.PI / n;
			double a1 = (i + 1) * 2 * Math.PI / n;
			b.quad(new V(f.x + Math.cos(a0) * rIn, f.y + y, f.z + Math.sin(a0) * rIn, 1f, 0.95f, 0.6f, 0.9f),
					new V(f.x + Math.cos(a0) * rOut, f.y + y, f.z + Math.sin(a0) * rOut, 1f, 0.85f, 0.4f, 0.5f),
					new V(f.x + Math.cos(a1) * rOut, f.y + y, f.z + Math.sin(a1) * rOut, 1f, 0.85f, 0.4f, 0.5f),
					new V(f.x + Math.cos(a1) * rIn, f.y + y, f.z + Math.sin(a1) * rIn, 1f, 0.95f, 0.6f, 0.9f));
		}
	}

	// ---- Spielkarte ----

	private void card(ShapeBatch b, Frame f, double time) {
		double cx = f.x;
		double cz = f.z;
		double cy = f.y + 4.0 + Math.sin(time * 1.8) * 0.12;
		double theta = time * 1.4;
		double ax = Math.cos(theta);
		double az = Math.sin(theta);
		double halfW = 0.5;
		double halfH = 0.72;

		// Schimmer hinter der Karte
		quad2(b, cx, cy, cz, ax, az, -0.75, -1.0, 0.75, 1.0, 1f, 0.95f, 0.7f, 0.13f);
		// Rand und Fläche
		quad2(b, cx, cy, cz, ax, az, -halfW - 0.03, -halfH - 0.03, halfW + 0.03, halfH + 0.03, 0.12f, 0.12f, 0.14f, 1f);
		quad2(b, cx, cy, cz, ax, az, -halfW, -halfH, halfW, halfH, 0.97f, 0.97f, 0.96f, 1f);

		// großes Pik in der Mitte
		spade(b, cx, cy, cz, ax, az, 0, 0.0, 0.30);
		// kleine Piks in den Ecken
		spade(b, cx, cy, cz, ax, az, -0.33, 0.42, 0.075);
		spade(b, cx, cy, cz, ax, az, 0.33, -0.42, 0.075);
		// "A" in den Ecken
		letterA(b, cx, cy, cz, ax, az, -0.33, 0.57, 0.11);
		letterA(b, cx, cy, cz, ax, az, 0.33, -0.57, 0.11);
	}

	private static V cp(double cx, double cy, double cz, double ax, double az, double u, double v,
			float r, float g, float bl, float a) {
		return new V(cx + ax * u, cy + v, cz + az * u, r, g, bl, a);
	}

	private static void quad2(ShapeBatch b, double cx, double cy, double cz, double ax, double az,
			double u0, double v0, double u1, double v1, float r, float g, float bl, float a) {
		b.quad(cp(cx, cy, cz, ax, az, u0, v0, r, g, bl, a),
				cp(cx, cy, cz, ax, az, u1, v0, r, g, bl, a),
				cp(cx, cy, cz, ax, az, u1, v1, r, g, bl, a),
				cp(cx, cy, cz, ax, az, u0, v1, r, g, bl, a));
	}

	/** Pik-Symbol: gespiegelte Herzkurve als Dreiecksfächer + Stiel. s = Größe. */
	private static void spade(ShapeBatch b, double cx, double cy, double cz, double ax, double az,
			double ou, double ov, double s) {
		int n = 28;
		float c = 0.05f;
		V center = cp(cx, cy, cz, ax, az, ou, ov - 0.12 * s, c, c, c, 1f);
		V prev = null;
		V first = null;
		for (int i = 0; i <= n; i++) {
			double a = i * 2 * Math.PI / n;
			double hx = 16 * Math.pow(Math.sin(a), 3);
			double hy = 13 * Math.cos(a) - 5 * Math.cos(2 * a) - 2 * Math.cos(3 * a) - Math.cos(4 * a);
			V p = cp(cx, cy, cz, ax, az, ou + hx / 16.0 * s, ov - hy / 16.0 * s + 0.1 * s, c, c, c, 1f);
			if (prev != null) {
				b.tri(center, prev, p);
			} else {
				first = p;
			}
			prev = p;
		}
		// Stiel
		b.quad(cp(cx, cy, cz, ax, az, ou - 0.09 * s, ov - 0.55 * s, c, c, c, 1f),
				cp(cx, cy, cz, ax, az, ou + 0.09 * s, ov - 0.55 * s, c, c, c, 1f),
				cp(cx, cy, cz, ax, az, ou + 0.32 * s, ov - 1.25 * s, c, c, c, 1f),
				cp(cx, cy, cz, ax, az, ou - 0.32 * s, ov - 1.25 * s, c, c, c, 1f));
	}

	/** Einfaches "A" aus zwei Schrägen und einem Querbalken. h = Höhe. */
	private static void letterA(ShapeBatch b, double cx, double cy, double cz, double ax, double az,
			double ou, double ov, double h) {
		float c = 0.05f;
		double hw = h * 0.5;
		double t = h * 0.11;
		// linke Schräge
		b.quad(cp(cx, cy, cz, ax, az, ou - hw, ov - h / 2, c, c, c, 1f),
				cp(cx, cy, cz, ax, az, ou - hw + t * 2, ov - h / 2, c, c, c, 1f),
				cp(cx, cy, cz, ax, az, ou + t, ov + h / 2, c, c, c, 1f),
				cp(cx, cy, cz, ax, az, ou - t, ov + h / 2, c, c, c, 1f));
		// rechte Schräge
		b.quad(cp(cx, cy, cz, ax, az, ou + hw - t * 2, ov - h / 2, c, c, c, 1f),
				cp(cx, cy, cz, ax, az, ou + hw, ov - h / 2, c, c, c, 1f),
				cp(cx, cy, cz, ax, az, ou + t, ov + h / 2, c, c, c, 1f),
				cp(cx, cy, cz, ax, az, ou - t, ov + h / 2, c, c, c, 1f));
		// Querbalken
		b.quad(cp(cx, cy, cz, ax, az, ou - hw * 0.55, ov - h * 0.12, c, c, c, 1f),
				cp(cx, cy, cz, ax, az, ou + hw * 0.55, ov - h * 0.12, c, c, c, 1f),
				cp(cx, cy, cz, ax, az, ou + hw * 0.55, ov - h * 0.12 + t * 1.6, c, c, c, 1f),
				cp(cx, cy, cz, ax, az, ou - hw * 0.55, ov - h * 0.12 + t * 1.6, c, c, c, 1f));
	}
}
