package ru.zclient.core;

/** Base class for every module setting that can be rendered in the ClickGUI. */
public abstract class Setting {
	public enum Type { BOOL, SLIDER, MODE, COLOR }

	private final String name;
	private final Type type;

	protected Setting(String name, Type type) {
		this.name = name;
		this.type = type;
	}

	public String getName() {
		return name;
	}

	public Type getType() {
		return type;
	}
}
