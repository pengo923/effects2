package de.crazyfx.fx;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/**
 * Lokales Koordinatensystem um den Spieler (rechts / oben / hinten),
 * interpoliert mit partialTick für ruckelfreie Darstellung.
 */
public final class Frame {
	public final double x, y, z;
	private final double fx, fz; // vorwärts
	private final double rx, rz; // rechte Hand des Spielers

	public Frame(LocalPlayer p, float partialTick) {
		this.x = Mth.lerp(partialTick, p.xo, p.getX());
		this.y = Mth.lerp(partialTick, p.yo, p.getY());
		this.z = Mth.lerp(partialTick, p.zo, p.getZ());
		double yaw = Math.toRadians(Mth.rotLerp(partialTick, p.yBodyRotO, p.yBodyRot));
		this.fx = -Math.sin(yaw);
		this.fz = Math.cos(yaw);
		this.rx = -Math.cos(yaw);
		this.rz = -Math.sin(yaw);
	}

	/** Weltkoordinate X für (rechts, hinten). */
	public double wx(double right, double back) {
		return x + rx * right - fx * back;
	}

	/** Weltkoordinate Z für (rechts, hinten). */
	public double wz(double right, double back) {
		return z + rz * right - fz * back;
	}

	/** Punkt im Spieler-Koordinatensystem mit Farbe. */
	public ShapeBatch.V p(double right, double up, double back, float r, float g, float b, float a) {
		return new ShapeBatch.V(wx(right, back), y + up, wz(right, back), r, g, b, a);
	}
}
