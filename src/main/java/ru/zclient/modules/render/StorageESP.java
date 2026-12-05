package ru.zclient.modules.render;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;
import ru.zclient.util.RenderUtil;

public class StorageESP extends Module {
	private final SliderSetting range = add(new SliderSetting("Range", 8.0, 48.0, 24.0, 0));

	private record Found(BlockPos pos, int color) {
	}

	private final List<Found> found = new ArrayList<>();
	private int tickCounter;

	public StorageESP() {
		super("StorageESP", "Highlights chests, barrels, shulkers and more", Category.RENDER);
	}

	@Override
	protected void onDisable() {
		found.clear();
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.level == null) return;
		if (tickCounter++ < 10) return;
		tickCounter = 0;

		int r = range.getInt();
		BlockPos center = mc.player.blockPosition();
		List<Found> out = new ArrayList<>();
		int minY = Math.max(mc.level.getMinY(), center.getY() - 16);
		int maxY = Math.min(mc.level.getMaxY(), center.getY() + 16);

		for (int x = center.getX() - r; x <= center.getX() + r; x++) {
			for (int z = center.getZ() - r; z <= center.getZ() + r; z++) {
				for (int y = minY; y <= maxY; y++) {
					BlockPos pos = new BlockPos(x, y, z);
					Block block = mc.level.getBlockState(pos).getBlock();
					int color = colorFor(block);
					if (color != 0) {
						out.add(new Found(pos, color));
					}
				}
			}
		}
		found.clear();
		found.addAll(out);
	}

	private int colorFor(Block block) {
		if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) return 0xB3FFAA33;
		if (block == Blocks.ENDER_CHEST) return 0xB3B45CFF;
		if (block == Blocks.BARREL) return 0xB3C98A4B;
		if (block == Blocks.FURNACE || block == Blocks.BLAST_FURNACE || block == Blocks.SMOKER) return 0xB3FF6B35;
		if (block == Blocks.DISPENSER || block == Blocks.DROPPER || block == Blocks.HOPPER) return 0xB38A8FA3;
		if (block == Blocks.BREWING_STAND) return 0xB3FF5CA8;
		if (block == Blocks.ENCHANTING_TABLE) return 0xB35CA8FF;
		if (block instanceof ShulkerBoxBlock) return 0xB3E05CFF;
		return 0;
	}

	@Override
	protected void onWorldRender(WorldRenderContext context) {
		if (mc.player == null || found.isEmpty()) return;
		try {
			VertexConsumer consumer = context.consumers().getBuffer(RenderTypes.debugFilledBox());
			Matrix4f matrix = RenderUtil.topMatrix(context.matrices());
			double maxDist = range.get() + 4;
			for (Found entry : found) {
				BlockPos pos = entry.pos();
				if (Math.abs(pos.getX() - mc.player.getX()) > maxDist
						|| Math.abs(pos.getZ() - mc.player.getZ()) > maxDist) {
					continue;
				}
				AABB box = new AABB(
						pos.getX() - 0.02, pos.getY() - 0.02, pos.getZ() - 0.02,
						pos.getX() + 1.02, pos.getY() + 1.02, pos.getZ() + 1.02);
				RenderUtil.drawFilledBox(matrix, consumer, box, entry.color());
			}
		} catch (Exception e) {
			// Ignore visual glitches instead of crashing.
		}
	}
}
