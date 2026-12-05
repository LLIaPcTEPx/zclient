package ru.zclient.modules.render;

import ru.zclient.core.Category;
import ru.zclient.core.Module;

/** Disables the camera shake when you take damage. Implemented by a mixin. */
public class NoHurtCam extends Module {
	private static NoHurtCam instance;

	public NoHurtCam() {
		super("NoHurtCam", "Removes camera shake on damage", Category.RENDER);
		instance = this;
	}

	public static boolean isActive() {
		return instance != null && instance.isEnabled();
	}
}
