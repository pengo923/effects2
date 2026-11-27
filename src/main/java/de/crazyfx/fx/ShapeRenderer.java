package de.crazyfx.fx;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.StagedVertexBuffer; // Paket evtl. anpassen (siehe Build-Fehler)
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/**
 * Zeichnet die Effekt-Dreiecke direkt in die Welt (eigene Render-Pipeline, keine Partikel).
 *
 * ALLE Low-Level-Aufrufe (Pipeline, Vertex-Puffer, RenderPass) stehen nur in dieser Klasse.
 * Falls sich beim Build etwas an der 26.3-API unterscheidet, muss nur hier korrigiert werden.
 */
public final class ShapeRenderer {
	/** Farbige Dreiecke, durchscheinend, beidseitig sichtbar. */
	private static final RenderPipeline PIPELINE = RenderPipelines.register(
			RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
					.withLocation(Identifier.fromNamespaceAndPath("crazyfx", "pipeline/shapes"))
					.withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLES)
					.withCull(false)
					.withDepthStencilState(Optional.empty())
					.build());

	private static final StagedVertexBuffer BUFFER = new StagedVertexBuffer(1 << 21);

	private static final long START = System.nanoTime();

	private ShapeRenderer() {
	}

	public static void init() {
		LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(ShapeRenderer::render);
	}

	private static void render(LevelRenderContext context) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || !EffectManager.anyEnabled()) {
			return;
		}

		float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		double time = (System.nanoTime() - START) / 1.0e9;
		Frame frame = new Frame(player, partialTick);

		ShapeBatch batch = new ShapeBatch();
		for (FxEffect e : EffectManager.EFFECTS) {
			if (e.isEnabled()) {
				e.build(batch, frame, time, EffectManager.intensity());
			}
		}
		if (batch.isEmpty()) {
			return;
		}

		PoseStack poseStack = context.poseStack();
		Vec3 cam = context.levelState().cameraRenderState.pos;
		poseStack.pushPose();
		poseStack.translate(-cam.x, -cam.y, -cam.z);
		Matrix4f matrix = poseStack.last().pose();

		var draw = BUFFER.appendDraw(PIPELINE.getVertexFormat(), PIPELINE.getPrimitiveTopology(), null);
		VertexConsumer vc = BUFFER.getVertexBuilder(draw);
		batch.emit(vc, matrix);
		poseStack.popPose();

		BUFFER.upload();
		var info = BUFFER.getExecuteInfo(draw);
		if (info != null) {
			RenderTarget target = mc.getMainRenderTarget();
			try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
					() -> "CrazyFX shapes",
					target.getColorTextureView(), OptionalInt.empty(),
					target.getDepthTextureView(), OptionalDouble.empty())) {
				pass.setPipeline(PIPELINE);
				RenderSystem.bindDefaultUniforms(pass);
				pass.setUniform("DynamicTransforms", RenderSystem.getDynamicUniforms().writeTransform(
						new Matrix4f(), new Vector4f(1f, 1f, 1f, 1f), new Vector3f(), new Matrix4f()));
				pass.setVertexBuffer(0, info.vertexBuffer());
				pass.setIndexBuffer(info.indexBuffer(), info.indexType());
				pass.drawIndexed(info.baseVertex(), info.firstIndex(), info.indexCount(), 1);
			}
		}
		BUFFER.endFrame();
	}
}
