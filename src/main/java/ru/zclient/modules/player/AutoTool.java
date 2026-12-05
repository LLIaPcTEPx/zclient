package ru.zclient.modules.player;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import ru.zclient.core.Category;
import ru.zclient.core.Module;

public class AutoTool extends Module {
	public AutoTool() {
		super("AutoTool", "Selects the best tool for the block you are mining", Category.PLAYER);
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.level == null || mc.options == null) return;
		if (!mc.options.keyAttack.isDown()) return;
		if (!(mc.hitResult instanceof BlockHitResult blockHit)) return;

		BlockState state = mc.level.getBlockState(blockHit.getBlockPos());
		if (state.isAir()) return;

		int bestSlot = mc.player.getInventory().getSelectedSlot();
		float bestSpeed = mc.player.getMainHandItem().getDestroySpeed(state);
		for (int i = 0; i < 9; i++) {
			ItemStack stack = mc.player.getInventory().getItem(i);
			if (stack.isEmpty()) continue;
			float speed = stack.getDestroySpeed(state);
			if (speed > bestSpeed) {
				bestSpeed = speed;
				bestSlot = i;
			}
		}
		mc.player.getInventory().setSelectedSlot(bestSlot);
	}
}
