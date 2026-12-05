package ru.zclient.modules.movement;

import net.minecraft.world.phys.Vec3;
import ru.zclient.core.BoolSetting;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;

public class Speed extends Module {
	private final SliderSetting speed = add(new SliderSetting("Speed", 0.05, 1.2, 0.35, 2));
	private final BoolSetting onlyGround = add(new BoolSetting("Only Ground", false));
	private final BoolSetting jumpBoost = add(new BoolSetting("Jump Boost", false));

	public Speed() {
		super("Speed", "Sets your horizontal movement speed", Category.MOVEMENT);
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.options == null) return;
		if (onlyGround.get() && !mc.player.onGround()) return;

		boolean moving = mc.options.keyUp.isDown() || mc.options.keyDown.isDown()
				|| mc.options.keyLeft.isDown() || mc.options.keyRight.isDown();
		if (!moving) return;

		Vec3 vel = mc.player.getDeltaMovement();
		double horizontal = Math.sqrt(vel.x * vel.x + vel.z * vel.z);
		if (horizontal < 0.001) return;

		double target = speed.get();
		double scale = target / horizontal;
		double y = vel.y;
		if (jumpBoost.get() && mc.player.onGround()) {
			y = 0.42;
		}
		mc.player.setDeltaMovement(new Vec3(vel.x * scale, y, vel.z * scale));
	}
}
