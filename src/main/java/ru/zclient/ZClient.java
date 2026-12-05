package ru.zclient;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.zclient.config.ConfigManager;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.core.ModuleManager;
import ru.zclient.gui.ZClientScreen;
import ru.zclient.modules.render.ESP;
import ru.zclient.modules.render.ItemESP;
import ru.zclient.modules.render.StorageESP;
import ru.zclient.modules.render.Tracers;

/**
 * ZClient — a modern visual/cheat client for Minecraft 1.21.11 (Fabric).
 *
 * <p>Press <b>Right Shift</b> anywhere in-game to open the ClickGUI.
 * Modules can also be bound to any key from inside the GUI
 * (expand a module -> "Bind" -> press a key).
 */
public class ZClient implements ClientModInitializer {
	public static final String MOD_ID = "zclient";
	public static final String NAME = "ZClient";
	public static final String VERSION = "1.0.0";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static ModuleManager modules;
	public static ConfigManager config;
	public static KeyMapping openGuiKey;

	/** Accent theme presets (ClickGUI header dot cycles through them). */
	public static final int[] ACCENTS = {
			0xFF7C5CFF, // violet
			0xFF00C2FF, // cyan
			0xFFFF5CA8, // pink
			0xFF3DFF88, // green
			0xFFFFAA33, // orange
			0xFFFF4455  // red
	};
	public static int accentIndex = 0;
	public static int windowX = -1;
	public static int windowY = -1;
	public static Category selectedCategory = Category.RENDER;

	public static int accent() {
		int index = Math.abs(accentIndex) % ACCENTS.length;
		return ACCENTS[index];
	}

	public static int accentSoft() {
		return ru.zclient.util.RenderUtil.withAlpha(accent(), 46);
	}

	@Override
	public void onInitializeClient() {
		modules = new ModuleManager();
		config = new ConfigManager();
		config.load();

		openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.zclient.open_gui",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_RIGHT_SHIFT,
				KeyMapping.Category.MISC));

		// Main tick: GUI key, module binds, module logic.
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (openGuiKey.consumeClick() && client.screen == null) { // Mojang name for Yarn wasPressed
				client.setScreen(new ZClientScreen());
			}
			tickModuleBinds(client);
			if (client.player != null && client.level != null) {
				modules.tickAll();
			}
		});

		// HUD elements (Watermark, ArrayList, ArmorHUD, ...).
		HudRenderCallback.EVENT.register((graphics, tickCounter) -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null || mc.level == null) return;
			if (mc.options.hideGui) return;
			for (Module module : modules.getModules()) {
				module.hud(graphics);
			}
		});

		// 3D visual modules (ESP / Tracers / StorageESP / ItemESP).
		// BEFORE_TRANSLUCENT is the pass Fabric recommends for translucent
		// overlays on top of the world.
		WorldRenderEvents.BEFORE_TRANSLUCENT.register(ZClient::renderWorld);
	}

	private static void tickModuleBinds(Minecraft client) {
		if (client.screen != null) return;
		if (client.getWindow() == null) return;
		long handle = client.getWindow().handle();
		for (Module module : modules.getModules()) {
			int bind = module.getBind();
			if (bind < 0) continue;
			boolean down = GLFW.glfwGetKey(handle, bind) == GLFW.GLFW_PRESS;
			if (down && !module.isBindWasDown()) {
				module.toggle();
				config.save();
			}
			module.setBindWasDown(down);
		}
	}

	private static void renderWorld(WorldRenderContext context) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;

		ESP esp = modules.get(ESP.class);
		Tracers tracers = modules.get(Tracers.class);
		StorageESP storage = modules.get(StorageESP.class);
		ItemESP items = modules.get(ItemESP.class);
		boolean any = (esp != null && esp.isEnabled())
				|| (tracers != null && tracers.isEnabled())
				|| (storage != null && storage.isEnabled())
				|| (items != null && items.isEnabled());
		if (!any) return;

		try {
			Vec3 camera = context.worldState().cameraRenderState.pos;
			PoseStack matrices = context.matrices();
			matrices.pushPose();
			matrices.translate(-camera.x, -camera.y, -camera.z);
			try {
				if (esp != null) esp.worldRender(context);
				if (items != null) items.worldRender(context);
				if (storage != null) storage.worldRender(context);
				if (tracers != null) tracers.worldRender(context);
			} finally {
				matrices.popPose();
			}
		} catch (Exception e) {
			// A visual module must never crash the whole game.
			LOGGER.warn("ZClient world render error: {}", e.toString());
		}
	}
}
