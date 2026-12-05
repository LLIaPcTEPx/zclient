package ru.zclient.core;

public class SliderSetting extends Setting {
	private final double min;
	private final double max;
	private final int decimals;
	private double value;

	public SliderSetting(String name, double min, double max, double defaultValue, int decimals) {
		super(name, Type.SLIDER);
		this.min = min;
		this.max = max;
		this.decimals = decimals;
		this.value = clamp(defaultValue);
	}

	public double get() {
		return value;
	}

	public float getFloat() {
		return (float) value;
	}

	public int getInt() {
		return (int) Math.round(value);
	}

	public void set(double value) {
		this.value = clamp(value);
	}

	public double getMin() {
		return min;
	}

	public double getMax() {
		return max;
	}

	public double clamp(double v) {
		return Math.max(min, Math.min(max, v));
	}

	public String getFormatted() {
		return String.format(java.util.Locale.US, "%." + decimals + "f", value);
	}
}
