package ru.zclient.modules.render;

import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;

public class FullBright extends Module {
	private final SliderSetting brightness = add(new SliderSetting("Brightness", 1.0, 20.0, 10.0, 1));

	private Double prevGamma;
	private boolean saved;

	public FullBright() {
		super("FullBright", "Maximum gamma — see everything in the dark", Category.RENDER);
	}

	@Override
	protected void onEnable() {
		if (mc.options == null) return;
		try {
			prevGamma = mc.options.gamma().get();
			saved = true;
		} catch (Exception ignored) {
		}
	}

	@Override
	protected void onDisable() {
		if (mc.options == null || !saved || prevGamma == null) return;
		try {
			mc.options.gamma().set(prevGamma);
		} catch (Exception ignored) {
		}
		saved = false;
	}

	@Override
	protected void onTick() {
		if (mc.options == null) return;
		try {
			mc.options.gamma().set(brightness.get());
		} catch (Exception ignored) {
		}
	}
}
