package ru.zclient.modules.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import ru.zclient.core.BoolSetting;
import ru.zclient.core.Category;
import ru.zclient.core.ColorSetting;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;
import ru.zclient.util.RenderUtil;

/**
 * Dotted tracers from the camera to entities. Implemented as a chain of tiny
 * filled boxes along the line — visually clean and only uses the stable
 * debugFilledBox render layer.
 */
public class Tracers extends Module {
	private final ColorSetting color = add(new ColorSetting("Color", 0xFF00C2FF));
	private final BoolSetting playersOnly = add(new BoolSetting("Players Only", true));
	private final SliderSetting range = add(new SliderSetting("Range", 8.0, 256.0, 128.0, 0));

	public Tracers() {
		super("Tracers", "Dotted lines from your camera to entities", Category.RENDER);
	}

	@Override
	protected void onWorldRender(WorldRenderContext context) {
		if (mc.player == null || mc.level == null) return;
		try {
			Vec3 camera = context.worldState().cameraRenderState.pos;
			VertexConsumer consumer = context.consumers().getBuffer(RenderTypes.debugFilledBox());
			Matrix4f matrix = RenderUtil.topMatrix(context.matrices());
			int argb = color.getColor(200);

			for (Entity entity : mc.level.entitiesForRendering()) {
				if (!(entity instanceof LivingEntity living)) continue;
				if (entity == mc.player) continue;
				if (!living.isAlive()) continue;
				if (playersOnly.get() && !(entity instanceof Player)) continue;
				if (entity.distanceTo(mc.player) > range.get()) continue;

				Vec3 target = new Vec3(
						entity.getX(),
						entity.getY() + entity.getBbHeight() * 0.5,
						entity.getZ());
				drawDottedLine(matrix, consumer, camera, target, argb);
			}
		} catch (Exception e) {
			// Ignore visual glitches instead of crashing.
		}
	}

	private void drawDottedLine(Matrix4f matrix, VertexConsumer consumer, Vec3 from, Vec3 to, int argb) {
		double length = from.distanceTo(to);
		if (length < 0.5) return;
		double step = 0.9;
		double half = 0.045;
		int steps = (int) Math.ceil(length / step);
		for (int i = 1; i <= steps; i++) {
			double t = (double) i / (double) steps;
			double x = from.x + (to.x - from.x) * t;
			double y = from.y + (to.y - from.y) * t;
			double z = from.z + (to.z - from.z) * t;
			AABB dot = new AABB(x - half, y - half, z - half, x + half, y + half, z + half);
			RenderUtil.drawFilledBox(matrix, consumer, dot, argb);
		}
	}
}
