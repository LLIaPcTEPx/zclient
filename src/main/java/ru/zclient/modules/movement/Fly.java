package ru.zclient.modules.movement;

import net.minecraft.world.phys.Vec3;
import ru.zclient.core.Category;
import ru.zclient.core.ModeSetting;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;

public class Fly extends Module {
	private final ModeSetting mode = add(new ModeSetting("Mode", "Jetpack", "Jetpack", "Creative"));
	private final SliderSetting speed = add(new SliderSetting("Speed", 0.1, 2.0, 0.6, 2));

	private boolean prevMayfly;
	private boolean prevFlying;

	public Fly() {
		super("Fly", "Fly around: Jetpack (velocity) or Creative (abilities)", Category.MOVEMENT);
	}

	@Override
	protected void onEnable() {
		if (mc.player == null) return;
		prevMayfly = mc.player.getAbilities().mayfly;
		prevFlying = mc.player.getAbilities().flying;
		if (mode.is("Creative")) {
			mc.player.getAbilities().mayfly = true;
			mc.player.getAbilities().flying = true;
		}
	}

	@Override
	protected void onDisable() {
		if (mc.player == null) return;
		if (mode.is("Creative")) {
			mc.player.getAbilities().mayfly = prevMayfly;
			mc.player.getAbilities().flying = prevFlying;
		} else {
			mc.player.setDeltaMovement(new Vec3(0, mc.player.getDeltaMovement().y, 0));
		}
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.options == null) return;

		if (mode.is("Creative")) {
			// Abilities handle everything; just keep mayfly on (some servers reset it).
			mc.player.getAbilities().mayfly = true;
			return;
		}

		// Jetpack mode: direct velocity control relative to yaw.
		double s = speed.get();
		double yawRad = Math.toRadians(mc.player.getYRot());
		double sin = Math.sin(yawRad);
		double cos = Math.cos(yawRad);
		double x = 0;
		double z = 0;

		if (mc.options.keyUp.isDown()) {
			x += -sin * s;
			z += cos * s;
		}
		if (mc.options.keyDown.isDown()) {
			x += sin * s;
			z += -cos * s;
		}
		if (mc.options.keyLeft.isDown()) {
			x += cos * s;
			z += sin * s;
		}
		if (mc.options.keyRight.isDown()) {
			x += -cos * s;
			z += -sin * s;
		}

		double y = 0;
		if (mc.options.keyJump.isDown()) y = s * 0.8;
		if (mc.options.keyShift.isDown()) y = -s * 0.8;

		mc.player.setDeltaMovement(new Vec3(x, y, z));
		mc.player.fallDistance = 0;
	}
}
