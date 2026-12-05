package ru.zclient.core;

public class ModeSetting extends Setting {
	private final String[] options;
	private int index;

	public ModeSetting(String name, String defaultOption, String... options) {
		super(name, Type.MODE);
		this.options = options;
		this.index = 0;
		for (int i = 0; i < options.length; i++) {
			if (options[i].equalsIgnoreCase(defaultOption)) {
				this.index = i;
				break;
			}
		}
	}

	public String get() {
		return options[index];
	}

	public boolean is(String option) {
		return get().equalsIgnoreCase(option);
	}

	public int getIndex() {
		return index;
	}

	public void setIndex(int index) {
		if (index >= 0 && index < options.length) {
			this.index = index;
		}
	}

	public void cycle(int direction) {
		index += direction;
		if (index >= options.length) index = 0;
		if (index < 0) index = options.length - 1;
	}

	public String[] getOptions() {
		return options;
	}
}
