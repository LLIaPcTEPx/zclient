package ru.zclient.modules.movement;

import net.minecraft.world.entity.ai.attributes.Attributes;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;

public class Step extends Module {
	private final SliderSetting height = add(new SliderSetting("Height", 0.6, 2.5, 1.0, 1));

	private double prevValue = 0.6;
	private boolean saved;

	public Step() {
		super("Step", "Walk up blocks without jumping", Category.MOVEMENT);
	}

	@Override
	protected void onEnable() {
		if (mc.player == null) return;
		var attribute = mc.player.getAttribute(Attributes.STEP_HEIGHT);
		if (attribute != null) {
			prevValue = attribute.getBaseValue();
			saved = true;
			attribute.setBaseValue(height.get());
		}
	}

	@Override
	protected void onDisable() {
		if (mc.player == null || !saved) return;
		var attribute = mc.player.getAttribute(Attributes.STEP_HEIGHT);
		if (attribute != null) {
			attribute.setBaseValue(prevValue);
		}
		saved = false;
	}

	@Override
	protected void onTick() {
		if (mc.player == null) return;
		var attribute = mc.player.getAttribute(Attributes.STEP_HEIGHT);
		if (attribute != null) {
			if (!saved) {
				prevValue = attribute.getBaseValue();
				saved = true;
			}
			if (Math.abs(attribute.getBaseValue() - height.get()) > 0.001) {
				attribute.setBaseValue(height.get());
			}
		}
	}
}
