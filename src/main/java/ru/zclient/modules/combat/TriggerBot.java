package ru.zclient.modules.combat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import ru.zclient.core.BoolSetting;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;
import ru.zclient.util.PlayerUtil;

public class TriggerBot extends Module {
	private final SliderSetting range = add(new SliderSetting("Range", 1.0, 6.0, 3.0, 1));
	private final SliderSetting cps = add(new SliderSetting("CPS", 1.0, 20.0, 10.0, 0));
	private final BoolSetting onlyPlayers = add(new BoolSetting("Only Players", true));

	private long lastAttackMs;

	public TriggerBot() {
		super("TriggerBot", "Attacks whatever is under your crosshair", Category.COMBAT);
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.gameMode == null) return;
		if (!(mc.hitResult instanceof EntityHitResult hit)) return;
		if (!(hit.getEntity() instanceof LivingEntity living)) return;
		if (!PlayerUtil.isValidTarget(living, onlyPlayers.get())) return;
		if (mc.player.distanceTo(living) > range.get()) return;

		long interval = (long) (1000.0 / Math.max(1.0, cps.get()));
		long now = System.currentTimeMillis();
		if (now - lastAttackMs < interval) return;
		lastAttackMs = now;

		mc.gameMode.attack(mc.player, living);
		mc.player.swing(InteractionHand.MAIN_HAND);
	}
}
