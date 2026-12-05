package ru.zclient.modules.misc;

import net.minecraft.world.InteractionHand;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;

public class AntiAFK extends Module {
	private final SliderSetting interval = add(new SliderSetting("Interval (sec)", 5.0, 120.0, 30.0, 0));

	private long lastActionMs;

	public AntiAFK() {
		super("AntiAFK", "Jumps, spins and swings every so often so you are not kicked", Category.MISC);
	}

	@Override
	protected void onTick() {
		if (mc.player == null) return;
		long now = System.currentTimeMillis();
		long wait = (long) (interval.get() * 1000.0);
		if (now - lastActionMs < wait) return;
		lastActionMs = now;

		if (mc.player.onGround()) {
			mc.player.jumpFromGround();
		}
		mc.player.setYRot(mc.player.getYRot() + 180.0F);
		mc.player.swing(InteractionHand.MAIN_HAND);
	}
}
