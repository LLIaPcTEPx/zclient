package ru.zclient.modules.movement;

import ru.zclient.core.Category;
import ru.zclient.core.Module;

public class Sprint extends Module {
	public Sprint() {
		super("Sprint", "Keeps you sprinting while you walk forward", Category.MOVEMENT);
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.options == null) return;
		if (mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown()) {
			mc.player.setSprinting(true);
		}
	}

	@Override
	protected void onDisable() {
		if (mc.player != null) {
			mc.player.setSprinting(false);
		}
	}
}
