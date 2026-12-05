package ru.zclient.modules.render;

import java.util.HashSet;
import java.util.Set;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import ru.zclient.core.BoolSetting;
import ru.zclient.core.Category;
import ru.zclient.core.ColorSetting;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;
import ru.zclient.util.RenderUtil;

public class ESP extends Module {
	private final ColorSetting playerColor = add(new ColorSetting("Player Color", 0xFF7C5CFF));
	private final ColorSetting mobColor = add(new ColorSetting("Mob Color", 0xFFFF4455));
	private final BoolSetting players = add(new BoolSetting("Players", true));
	private final BoolSetting mobs = add(new BoolSetting("Mobs", true));
	private final BoolSetting glow = add(new BoolSetting("Glow Outline", false));
	private final SliderSetting range = add(new SliderSetting("Range", 8.0, 256.0, 128.0, 0));
	private final SliderSetting opacity = add(new SliderSetting("Opacity", 10.0, 160.0, 70.0, 0));

	private final Set<Entity> glowing = new HashSet<>();

	public ESP() {
		super("ESP", "Translucent boxes (and optional glow) through walls", Category.RENDER);
	}

	@Override
	protected void onDisable() {
		clearGlow();
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.level == null) return;
		if (!glow.get()) {
			clearGlow();
			return;
		}
		Set<Entity> now = new HashSet<>();
		for (Entity entity : mc.level.entitiesForRendering()) {
			if (matches(entity)) {
				now.add(entity);
				entity.setGlowingTag(true); // Mojang name; sets shared flag 6 -> outline renders
			}
		}
		for (Entity entity : glowing) {
			if (!now.contains(entity)) entity.setGlowingTag(false);
		}
		glowing.clear();
		glowing.addAll(now);
	}

	private void clearGlow() {
		for (Entity entity : glowing) {
			entity.setGlowingTag(false);
		}
		glowing.clear();
	}

	private boolean matches(Entity entity) {
		if (mc.player == null || entity == mc.player) return false;
		if (!entity.isAlive()) return false;
		if (entity.distanceTo(mc.player) > range.get()) return false;
		if (entity instanceof Player) return players.get();
		if (entity instanceof Mob) return mobs.get();
		return false;
	}

	@Override
	protected void onWorldRender(WorldRenderContext context) {
		if (mc.player == null || mc.level == null) return;
		try {
			VertexConsumer consumer = context.consumers().getBuffer(RenderTypes.debugFilledBox());
			Matrix4f matrix = RenderUtil.topMatrix(context.matrices());
			for (Entity entity : mc.level.entitiesForRendering()) {
				if (!(entity instanceof LivingEntity)) continue;
				if (!matches(entity)) continue;
				AABB box = entity.getBoundingBox().inflate(0.05, 0.05, 0.05);
				ColorSetting color = entity instanceof Player ? playerColor : mobColor;
				RenderUtil.drawFilledBox(matrix, consumer, box, color.getColor(opacity.getInt()));
			}
		} catch (Exception e) {
			// Never crash rendering because of a visual module.
		}
	}

	/** Used by ItemESP-style filters elsewhere if needed. */
	public static boolean isItem(Entity entity) {
		return entity instanceof ItemEntity;
	}
}
