package ru.zclient.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import ru.zclient.ZClient;
import ru.zclient.core.BoolSetting;
import ru.zclient.core.Category;
import ru.zclient.core.ColorSetting;
import ru.zclient.core.ModeSetting;
import ru.zclient.core.Module;
import ru.zclient.core.Setting;
import ru.zclient.core.SliderSetting;

/**
 * Persists modules (enabled state, keybinds, every setting) and GUI state
 * (accent theme, window position, selected category) to
 * {@code config/zclient.json}.
 */
public class ConfigManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private final Path file;

	public ConfigManager() {
		this.file = FabricLoader.getInstance().getConfigDir().resolve("zclient.json");
	}

	public void load() {
		if (!Files.exists(file)) return;
		try {
			String text = Files.readString(file, StandardCharsets.UTF_8);
			JsonObject root = JsonParser.parseString(text).getAsJsonObject();

			if (root.has("accentIndex")) {
				ZClient.accentIndex = root.get("accentIndex").getAsInt();
			}
			if (root.has("windowX")) ZClient.windowX = root.get("windowX").getAsInt();
			if (root.has("windowY")) ZClient.windowY = root.get("windowY").getAsInt();
			if (root.has("category")) {
				try {
					ZClient.selectedCategory = Category.valueOf(root.get("category").getAsString());
				} catch (Exception ignored) {
				}
			}

			if (root.has("modules") && root.get("modules").isJsonArray()) {
				for (var element : root.getAsJsonArray("modules")) {
					if (!element.isJsonObject()) continue;
					JsonObject obj = element.getAsJsonObject();
					if (!obj.has("name")) continue;
					Module module = ZClient.modules.getByName(obj.get("name").getAsString());
					if (module == null) continue;

					if (obj.has("bind")) module.setBind(obj.get("bind").getAsInt());

					if (obj.has("settings") && obj.get("settings").isJsonObject()) {
						JsonObject settings = obj.getAsJsonObject("settings");
						for (Setting setting : module.getSettings()) {
							if (!settings.has(setting.getName())) continue;
							var value = settings.get(setting.getName());
							try {
								switch (setting.getType()) {
									case BOOL -> ((BoolSetting) setting).set(value.getAsBoolean());
									case SLIDER -> ((SliderSetting) setting).set(value.getAsDouble());
									case MODE -> ((ModeSetting) setting).setIndex(value.getAsInt());
									case COLOR -> ((ColorSetting) setting).setColor(value.getAsInt());
								}
							} catch (Exception ignored) {
							}
						}
					}

					if (obj.has("enabled") && obj.get("enabled").getAsBoolean()) {
						module.setEnabled(true);
					}
				}
			}
		} catch (Exception e) {
			ZClient.LOGGER.warn("Failed to load zclient.json, using defaults", e);
		}
	}

	public void save() {
		try {
			JsonObject root = new JsonObject();
			root.addProperty("accentIndex", ZClient.accentIndex);
			root.addProperty("windowX", ZClient.windowX);
			root.addProperty("windowY", ZClient.windowY);
			root.addProperty("category", ZClient.selectedCategory.name());

			JsonArray modules = new JsonArray();
			for (Module module : ZClient.modules.getModules()) {
				JsonObject obj = new JsonObject();
				obj.addProperty("name", module.getName());
				obj.addProperty("enabled", module.isEnabled());
				obj.addProperty("bind", module.getBind());

				JsonObject settings = new JsonObject();
				for (Setting setting : module.getSettings()) {
					switch (setting.getType()) {
						case BOOL -> settings.addProperty(setting.getName(), ((BoolSetting) setting).get());
						case SLIDER -> settings.addProperty(setting.getName(), ((SliderSetting) setting).get());
						case MODE -> settings.addProperty(setting.getName(), ((ModeSetting) setting).getIndex());
						case COLOR -> settings.addProperty(setting.getName(), ((ColorSetting) setting).getColor());
					}
				}
				obj.add("settings", settings);
				modules.add(obj);
			}
			root.add("modules", modules);

			Files.createDirectories(file.getParent());
			Files.writeString(file, GSON.toJson(root), StandardCharsets.UTF_8);
		} catch (IOException e) {
			ZClient.LOGGER.warn("Failed to save zclient.json", e);
		}
	}
}
