package ru.zclient.modules.combat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import ru.zclient.core.BoolSetting;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;
import ru.zclient.util.PlayerUtil;

public class KillAura extends Module {
	private final SliderSetting range = add(new SliderSetting("Range", 1.0, 6.0, 3.0, 1));
	private final SliderSetting cps = add(new SliderSetting("CPS", 1.0, 20.0, 8.0, 0));
	private final BoolSetting onlyPlayers = add(new BoolSetting("Only Players", true));
	private final BoolSetting rotate = add(new BoolSetting("Rotate", true));
	private final BoolSetting swing = add(new BoolSetting("Swing", true));
	private final BoolSetting cooldown = add(new BoolSetting("Cooldown", false));

	private long lastAttackMs;

	public KillAura() {
		super("KillAura", "Attacks the nearest entity in range", Category.COMBAT);
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.level == null || mc.gameMode == null) return;

		LivingEntity target = findTarget();
		if (target == null) return;

		if (rotate.get()) {
			Vec3 eye = PlayerUtil.eyePos(mc.player);
			Vec3 aim = PlayerUtil.centerPos(target);
			mc.player.setYRot(PlayerUtil.yawTo(eye, aim));
			mc.player.setXRot(PlayerUtil.pitchTo(eye, aim));
		}

		if (cooldown.get() && mc.player.getAttackStrengthScale(0.5F) < 1.0F) return;

		long interval = (long) (1000.0 / Math.max(1.0, cps.get()));
		long now = System.currentTimeMillis();
		if (now - lastAttackMs < interval) return;
		lastAttackMs = now;

		mc.gameMode.attack(mc.player, target);
		if (swing.get()) {
			mc.player.swing(InteractionHand.MAIN_HAND);
		}
	}

	private LivingEntity findTarget() {
		double maxDist = range.get();
		LivingEntity best = null;
		double bestDist = maxDist;
		for (var entity : mc.level.entitiesForRendering()) {
			if (!(entity instanceof LivingEntity living)) continue;
			if (!PlayerUtil.isValidTarget(living, onlyPlayers.get())) continue;
			double dist = mc.player.distanceTo(living);
			if (dist <= bestDist) {
				best = living;
				bestDist = dist;
			}
		}
		return best;
	}

	public LivingEntity getCurrentTarget() {
		return findTarget();
	}
}
