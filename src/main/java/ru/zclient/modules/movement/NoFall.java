package ru.zclient.modules.movement;

import net.minecraft.world.phys.Vec3;
import ru.zclient.core.Category;
import ru.zclient.core.Module;

public class NoFall extends Module {
	public NoFall() {
		super("NoFall", "Prevents fall damage", Category.MOVEMENT);
	}

	@Override
	protected void onTick() {
		if (mc.player == null) return;
		if (mc.player.onGround()) {
			mc.player.fallDistance = 0;
			return;
		}
		Vec3 vel = mc.player.getDeltaMovement();
		if (vel.y < 0 && mc.player.fallDistance > 2.5) {
			// Cancel the fall: stop downward velocity and reset the distance.
			// Doing this every tick keeps accumulated fall damage at zero.
			mc.player.setDeltaMovement(new Vec3(vel.x, 0, vel.z));
			mc.player.fallDistance = 0;
		}
	}
}
