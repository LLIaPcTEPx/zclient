package ru.zclient.modules.player;

import net.minecraft.world.phys.BlockHitResult;
import ru.zclient.core.Category;
import ru.zclient.core.Module;

public class FastBreak extends Module {
	public FastBreak() {
		super("FastBreak", "Mine blocks much faster (instant-ish)", Category.PLAYER);
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.gameMode == null || mc.options == null) return;
		if (!mc.options.keyAttack.isDown()) return;
		if (!(mc.hitResult instanceof BlockHitResult blockHit)) return;

		// Repeatedly continue the destroy progress every tick instead of
		// waiting for the vanilla per-tick delay between destroy steps.
		mc.gameMode.continueDestroyBlock(blockHit.getBlockPos(), blockHit.getDirection());
	}
}
