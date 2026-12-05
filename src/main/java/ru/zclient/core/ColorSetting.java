package ru.zclient.core;

import ru.zclient.util.RenderUtil;

/** RGB color setting, edited with three sliders in the ClickGUI. Stored as 0xAARRGGBB. */
public class ColorSetting extends Setting {
	private int red;
	private int green;
	private int blue;
	private int alpha = 255;

	public ColorSetting(String name, int rgb) {
		super(name, Type.COLOR);
		this.red = (rgb >> 16) & 0xFF;
		this.green = (rgb >> 8) & 0xFF;
		this.blue = rgb & 0xFF;
	}

	public int getColor() {
		return (alpha << 24) | (red << 16) | (green << 8) | blue;
	}

	/** Color with a replaced alpha channel (used for translucent fills). */
	public int getColor(int alpha) {
		return (alpha << 24) | (red << 16) | (green << 8) | blue;
	}

	public int getRed() { return red; }
	public int getGreen() { return green; }
	public int getBlue() { return blue; }
	public int getAlpha() { return alpha; }

	public void setRed(int value) { this.red = RenderUtil.clamp255(value); }
	public void setGreen(int value) { this.green = RenderUtil.clamp255(value); }
	public void setBlue(int value) { this.blue = RenderUtil.clamp255(value); }
	public void setAlpha(int value) { this.alpha = RenderUtil.clamp255(value); }

	public void setColor(int argb) {
		this.alpha = (argb >> 24) & 0xFF;
		this.red = (argb >> 16) & 0xFF;
		this.green = (argb >> 8) & 0xFF;
		this.blue = argb & 0xFF;
	}

	public int getComponent(int index) {
		return switch (index) {
			case 0 -> red;
			case 1 -> green;
			default -> blue;
		};
	}

	public void setComponent(int index, int value) {
		switch (index) {
			case 0 -> setRed(value);
			case 1 -> setGreen(value);
			default -> setBlue(value);
		}
	}
}
