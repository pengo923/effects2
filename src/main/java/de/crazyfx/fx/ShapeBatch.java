package de.crazyfx.fx;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

/** Sammelt farbige Dreiecke (Weltkoordinaten) für einen Frame. Reihenfolge = Zeichenreihenfolge. */
public final class ShapeBatch {
	public record V(double x, double y, double z, float r, float g, float b, float a) {
		public V withAlpha(float na) {
			return new V(x, y, z, r, g, b, na);
		}
	}

	private final List<V> verts = new ArrayList<>(8192);

	public boolean isEmpty() {
		return verts.isEmpty();
	}

	public void tri(V a, V b, V c) {
		verts.add(a);
		verts.add(b);
		verts.add(c);
	}

	/** Viereck a-b-c-d (im Umlaufsinn). */
	public void quad(V a, V b, V c, V d) {
		tri(a, b, c);
		tri(a, c, d);
	}

	/** Band zwischen zwei gleich langen Punktreihen. */
	public void strip(List<V> left, List<V> right) {
		for (int i = 0; i + 1 < left.size(); i++) {
			quad(left.get(i), left.get(i + 1), right.get(i + 1), right.get(i));
		}
	}

	public void emit(VertexConsumer vc, Matrix4f m) {
		for (V v : verts) {
			vc.addVertex(m, (float) v.x(), (float) v.y(), (float) v.z()).setColor(v.r(), v.g(), v.b(), v.a());
		}
	}
}
