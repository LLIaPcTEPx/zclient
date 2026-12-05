package ru.zclient.modules.movement;

import ru.zclient.core.Category;
import ru.zclient.core.Module;

public class AutoJump extends Module {
	public AutoJump() {
		super("AutoJump", "Automatically jumps while moving forward", Category.MOVEMENT);
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.options == null) return;
		if (!mc.player.onGround()) return;
		if (mc.options.keyUp.isDown()) {
			mc.player.jumpFromGround();
		}
	}
}
