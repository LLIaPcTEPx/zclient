package ru.zclient.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import ru.zclient.modules.combat.AutoClicker;
import ru.zclient.modules.combat.KillAura;
import ru.zclient.modules.combat.TriggerBot;
import ru.zclient.modules.misc.AntiAFK;
import ru.zclient.modules.misc.AutoRespawn;
import ru.zclient.modules.misc.Scaffold;
import ru.zclient.modules.movement.AutoJump;
import ru.zclient.modules.movement.Fly;
import ru.zclient.modules.movement.NoFall;
import ru.zclient.modules.movement.Speed;
import ru.zclient.modules.movement.Sprint;
import ru.zclient.modules.movement.Step;
import ru.zclient.modules.player.AutoEat;
import ru.zclient.modules.player.AutoTool;
import ru.zclient.modules.player.AutoTotem;
import ru.zclient.modules.player.ChestStealer;
import ru.zclient.modules.player.FastBreak;
import ru.zclient.modules.render.ArrayListHud;
import ru.zclient.modules.render.ArmorHud;
import ru.zclient.modules.render.Crosshair;
import ru.zclient.modules.render.ESP;
import ru.zclient.modules.render.FullBright;
import ru.zclient.modules.render.ItemESP;
import ru.zclient.modules.render.NoHurtCam;
import ru.zclient.modules.render.PotionsHud;
import ru.zclient.modules.render.StorageESP;
import ru.zclient.modules.render.Tracers;
import ru.zclient.modules.render.Watermark;

public class ModuleManager {
	private final List<Module> modules = new ArrayList<>();

	public ModuleManager() {
		register(new KillAura());
		register(new TriggerBot());
		register(new AutoClicker());

		register(new Sprint());
		register(new Speed());
		register(new Fly());
		register(new NoFall());
		register(new Step());
		register(new AutoJump());

		register(new AutoTotem());
		register(new AutoEat());
		register(new AutoTool());
		register(new FastBreak());
		register(new ChestStealer());

		register(new ESP());
		register(new Tracers());
		register(new StorageESP());
		register(new ItemESP());
		register(new FullBright());
		register(new NoHurtCam());
		register(new Watermark());
		register(new ArrayListHud());
		register(new ArmorHud());
		register(new PotionsHud());
		register(new Crosshair());

		register(new AntiAFK());
		register(new AutoRespawn());
		register(new Scaffold());
	}

	private void register(Module module) {
		modules.add(module);
	}

	public List<Module> getModules() {
		return modules;
	}

	public List<Module> getByCategory(Category category) {
		List<Module> out = new ArrayList<>();
		for (Module module : modules) {
			if (module.getCategory() == category) out.add(module);
		}
		out.sort(Comparator.comparing(Module::getName));
		return out;
	}

	public Module getByName(String name) {
		for (Module module : modules) {
			if (module.getName().equalsIgnoreCase(name)) return module;
		}
		return null;
	}

	@SuppressWarnings("unchecked")
	public <T extends Module> T get(Class<T> clazz) {
		for (Module module : modules) {
			if (clazz.isInstance(module)) return (T) module;
		}
		return null;
	}

	public List<Module> getEnabled() {
		List<Module> out = new ArrayList<>();
		for (Module module : modules) {
			if (module.isEnabled()) out.add(module);
		}
		return out;
	}

	public void tickAll() {
		for (Module module : modules) {
			module.tick();
		}
	}
}
