package ru.zclient.modules.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import ru.zclient.core.Category;
import ru.zclient.core.ColorSetting;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;
import ru.zclient.util.RenderUtil;

public class ItemESP extends Module {
	private final ColorSetting color = add(new ColorSetting("Color", 0xFF3DFF88));
	private final SliderSetting range = add(new SliderSetting("Range", 8.0, 256.0, 64.0, 0));

	public ItemESP() {
		super("ItemESP", "Highlights dropped items through walls", Category.RENDER);
	}

	@Override
	protected void onWorldRender(WorldRenderContext context) {
		if (mc.player == null || mc.level == null) return;
		try {
			VertexConsumer consumer = context.consumers().getBuffer(RenderTypes.debugFilledBox());
			Matrix4f matrix = RenderUtil.topMatrix(context.matrices());
			for (Entity entity : mc.level.entitiesForRendering()) {
				if (!(entity instanceof ItemEntity item)) continue;
				if (entity.distanceTo(mc.player) > range.get()) continue;
				AABB box = item.getBoundingBox().inflate(0.08, 0.08, 0.08);
				RenderUtil.drawFilledBox(matrix, consumer, box, color.getColor(140));
			}
		} catch (Exception e) {
			// Ignore visual glitches instead of crashing.
		}
	}
}
