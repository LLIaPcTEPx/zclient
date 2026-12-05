package ru.zclient.modules.misc;

import ru.zclient.core.Category;
import ru.zclient.core.Module;

public class AutoRespawn extends Module {
	public AutoRespawn() {
		super("AutoRespawn", "Instantly respawns after death", Category.MISC);
	}

	@Override
	protected void onTick() {
		if (mc.player == null) return;
		if (mc.player.isDeadOrDying() || mc.player.getHealth() <= 0) {
			try {
				mc.player.respawn();
			} catch (Exception ignored) {
			}
		}
	}
}
