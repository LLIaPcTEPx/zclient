package ru.zclient.modules.combat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import ru.zclient.core.Category;
import ru.zclient.core.ModeSetting;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;
import ru.zclient.util.PlayerUtil;

public class AutoClicker extends Module {
	private final ModeSetting button = add(new ModeSetting("Button", "Attack", "Attack", "Use"));
	private final SliderSetting cps = add(new SliderSetting("CPS", 1.0, 20.0, 10.0, 0));

	private long lastClickMs;

	public AutoClicker() {
		super("AutoClicker", "Automatically clicks while you hold the button", Category.COMBAT);
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.gameMode == null || mc.options == null) return;

		boolean held = button.is("Attack")
				? mc.options.keyAttack.isDown()
				: mc.options.keyUse.isDown();
		if (!held) return;

		long interval = (long) (1000.0 / Math.max(1.0, cps.get()));
		long now = System.currentTimeMillis();
		if (now - lastClickMs < interval) return;
		lastClickMs = now;

		if (button.is("Attack")) {
			if (mc.hitResult instanceof EntityHitResult hit
					&& hit.getEntity() instanceof LivingEntity living
					&& PlayerUtil.isValidTarget(living, false)) {
				mc.gameMode.attack(mc.player, living);
				mc.player.swing(InteractionHand.MAIN_HAND);
			}
		} else {
			mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
		}
	}
}
