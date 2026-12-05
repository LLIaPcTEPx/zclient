package ru.zclient.core;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Base class for every ZClient module.
 *
 * <p>Lifecycle: {@link #onTick()} runs every client tick while enabled,
 * {@link #onHud(GuiGraphics)} runs during HUD rendering while enabled and
 * {@link #onWorldRender(WorldRenderContext)} runs in the BEFORE_TRANSLUCENT
 * world pass while enabled (the shared PoseStack is already translated by
 * -cameraPos, so draw in world coordinates).
 */
public abstract class Module {
	public static final Minecraft mc = Minecraft.getInstance();

	private final String name;
	private final String description;
	private final Category category;
	private final List<Setting> settings = new ArrayList<>();

	private boolean enabled;
	private int bind = -1; // GLFW key code, -1 = unbound
	private boolean bindWasDown;
	/** 0..1 GUI toggle-switch animation progress. */
	public float anim;

	protected Module(String name, String description, Category category) {
		this.name = name;
		this.description = description;
		this.category = category;
	}

	protected <T extends Setting> T add(T setting) {
		settings.add(setting);
		return setting;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public Category getCategory() {
		return category;
	}

	public List<Setting> getSettings() {
		return settings;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public int getBind() {
		return bind;
	}

	public void setBind(int bind) {
		this.bind = bind;
	}

	public boolean isBindWasDown() {
		return bindWasDown;
	}

	public void setBindWasDown(boolean bindWasDown) {
		this.bindWasDown = bindWasDown;
	}

	public void setEnabled(boolean enabled) {
		if (this.enabled == enabled) return;
		this.enabled = enabled;
		if (enabled) {
			onEnable();
		} else {
			onDisable();
		}
	}

	public void toggle() {
		setEnabled(!enabled);
	}

	protected void onEnable() {
	}

	protected void onDisable() {
	}

	protected void onTick() {
	}

	protected void onHud(GuiGraphics graphics) {
	}

	protected void onWorldRender(WorldRenderContext context) {
	}

	// Public dispatchers used by ZClient / ModuleManager.
	public final void tick() {
		if (enabled) onTick();
	}

	public final void hud(GuiGraphics graphics) {
		if (enabled) onHud(graphics);
	}

	public final void worldRender(WorldRenderContext context) {
		if (enabled) onWorldRender(context);
	}
}
