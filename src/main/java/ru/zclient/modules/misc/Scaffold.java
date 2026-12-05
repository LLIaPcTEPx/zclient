package ru.zclient.modules.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ru.zclient.core.Category;
import ru.zclient.core.Module;

public class Scaffold extends Module {
	public Scaffold() {
		super("Scaffold", "Places blocks under you while bridging", Category.MISC);
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.level == null || mc.gameMode == null || mc.options == null) return;

		boolean moving = mc.options.keyUp.isDown() || mc.options.keyDown.isDown()
				|| mc.options.keyLeft.isDown() || mc.options.keyRight.isDown();
		if (!moving) return;

		BlockPos feet = mc.player.blockPosition();
		BlockPos below = feet.below();

		// Feet cell must be free and the cell below must be air.
		if (!mc.level.getBlockState(feet).isAir()) return;
		BlockState belowState = mc.level.getBlockState(below);
		if (!belowState.isAir()) return;

		int slot = findBlockSlot();
		if (slot < 0) return;
		mc.player.getInventory().setSelectedSlot(slot);

		// Find a solid neighbour to place against.
		Direction[] directions = {Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
		for (Direction dir : directions) {
			BlockPos support = below.relative(dir);
			BlockState supportState = mc.level.getBlockState(support);
			if (supportState.isAir()) continue;
			if (supportState.getCollisionShape(mc.level, support).isEmpty()) continue;

			Direction face = dir.getOpposite();
			Vec3 hitPos = Vec3.atCenterOf(support).add(
					face.getStepX() * 0.5,
					face.getStepY() * 0.5,
					face.getStepZ() * 0.5);
			BlockHitResult hit = new BlockHitResult(hitPos, face, support, false);
			mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
			return;
		}
	}

	private int findBlockSlot() {
		for (int i = 0; i < 9; i++) {
			ItemStack stack = mc.player.getInventory().getItem(i);
			if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
				return i;
			}
		}
		return -1;
	}
}
