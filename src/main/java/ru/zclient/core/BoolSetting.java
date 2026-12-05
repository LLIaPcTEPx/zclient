package ru.zclient.core;

public class BoolSetting extends Setting {
	private boolean value;

	public BoolSetting(String name, boolean defaultValue) {
		super(name, Type.BOOL);
		this.value = defaultValue;
	}

	public boolean get() {
		return value;
	}

	public void set(boolean value) {
		this.value = value;
	}

	public void toggle() {
		this.value = !this.value;
	}
}
