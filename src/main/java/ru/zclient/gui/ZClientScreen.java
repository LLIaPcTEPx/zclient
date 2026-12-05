package ru.zclient.gui;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import ru.zclient.ZClient;
import ru.zclient.core.BoolSetting;
import ru.zclient.core.Category;
import ru.zclient.core.ColorSetting;
import ru.zclient.core.ModeSetting;
import ru.zclient.core.Module;
import ru.zclient.core.Setting;
import ru.zclient.core.SliderSetting;
import ru.zclient.util.PlayerUtil;
import ru.zclient.util.RenderUtil;

/**
 * ZClient ClickGUI — a single modern window (PulseVisuals-inspired):
 * gradient header, category sidebar, module cards with animated toggle
 * switches, sliders, mode pills, RGB color pickers and keybind capture.
 *
 * <p>Controls: LMB on a card toggles the module, RMB (or the arrow) expands
 * settings, drag the header to move the window, mouse wheel scrolls,
 * Right Shift / Esc closes.
 */
public class ZClientScreen extends Screen {
	private static final int WIN_W = 540;
	private static final int WIN_H = 316;
	private static final int HEADER_H = 36;
	private static final int FOOTER_H = 24;
	private static final int SIDEBAR_W = 124;
	private static final int PAD = 10;

	private static final int COL_WINDOW = 0xF20D0D16;
	private static final int COL_SIDEBAR = 0xFF0B0B12;
	private static final int COL_CARD = 0xFF16161F;
	private static final int COL_CARD_HOVER = 0xFF1D1D2A;
	private static final int COL_BORDER = 0xFF262633;
	private static final int COL_TEXT = 0xFFF2F2F8;
	private static final int COL_MUTED = 0xFF8E8EA3;
	private static final int COL_FAINT = 0xFF5C5C70;
	private static final int COL_TRACK = 0xFF2A2A3A;

	private int winX;
	private int winY;
	private boolean positioned;

	private final Map<Category, Integer> scrolls = new EnumMap<>(Category.class);
	private final Set<Module> expanded = new HashSet<>();
	private final Set<ColorSetting> expandedColors = new HashSet<>();
	private final List<Region> regions = new ArrayList<>();

	private boolean draggingWindow;
	private double dragOffX;
	private double dragOffY;

	private SliderSetting draggingSlider;
	private ColorSetting draggingColor;
	private int draggingColorComp = -1;
	private int dragTrackX;
	private int dragTrackW;

	private Module bindingModule;
	private long openTime;

	private static final class Region {
		int x, y, w, h;
		int button; // -1 = any
		boolean content;
		Runnable action;
		SliderSetting slider;
		ColorSetting color;
		int colorComp = -1;
		int trackX;
		int trackW;

		boolean contains(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + h;
		}
	}

	public ZClientScreen() {
		super(Component.literal("ZClient"));
	}

	@Override
	protected void init() {
		super.init();
		openTime = System.currentTimeMillis();
		if (!positioned) {
			int w = Math.min(WIN_W, width - 16);
			int h = Math.min(WIN_H, height - 16);
			if (ZClient.windowX >= 0 && ZClient.windowY >= 0) {
				winX = ZClient.windowX;
				winY = ZClient.windowY;
			} else {
				winX = (width - w) / 2;
				winY = (height - h) / 2;
			}
			positioned = true;
		}
	}

	private int winW() {
		return Math.min(WIN_W, Math.max(280, width - 12));
	}

	private int winH() {
		return Math.min(WIN_H, Math.max(180, height - 12));
	}

	private int contentX() {
		return winX + SIDEBAR_W;
	}

	private int contentY() {
		return winY + HEADER_H;
	}

	private int contentW() {
		return winW() - SIDEBAR_W;
	}

	private int contentH() {
		return winH() - HEADER_H - FOOTER_H;
	}

	// ------------------------------------------------------------------
	// Rendering
	// ------------------------------------------------------------------

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		// Do NOT call renderBackground() here: in 1.21.11 it applies a
		// full-screen blur, and the game has already blurred once this
		// frame before rendering the screen ("Can only blur once per
		// frame" crash). Draw a simple translucent dim instead.
		g.fill(0, 0, width, height, 0xA6080810);
		regions.clear();

		int w = winW();
		int h = winH();
		winX = Math.max(4, Math.min(winX, Math.max(4, width - w - 4)));
		winY = Math.max(4, Math.min(winY, Math.max(4, height - h - 4)));

		float fade = Math.min(1.0F, (System.currentTimeMillis() - openTime) / 180.0F);
		int fadeAlpha = (int) (255 * fade);

		// Window shadow + frame
		RenderUtil.shadow(g, winX, winY, w, h, 12);
		RenderUtil.roundRect(g, winX, winY, w, h, 12, RenderUtil.withAlpha(COL_WINDOW, fadeAlpha));
		strokeRoundRect(g, winX, winY, w, h, 12, RenderUtil.withAlpha(COL_BORDER, fadeAlpha));

		drawSidebar(g, mouseX, mouseY, fadeAlpha);
		drawHeader(g, mouseX, mouseY, fadeAlpha);
		drawContent(g, mouseX, mouseY, fadeAlpha);
		drawFooter(g, fadeAlpha);
	}

	private void strokeRoundRect(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
		// Cheap 1px stroke using the scanline inset trick on the edges.
		g.fill(x + r, y, x + w - r, y + 1, color);
		g.fill(x + r, y + h - 1, x + w - r, y + h, color);
		g.fill(x, y + r, x + 1, y + h - r, color);
		g.fill(x + w - 1, y + r, x + w, y + h - r, color);
	}

	private void drawHeader(GuiGraphics g, int mouseX, int mouseY, int fadeAlpha) {
		int accent = ZClient.accent();
		int accent2 = RenderUtil.lerpColor(accent, 0xFF00C2FF, 0.55F);

		// Gradient strip at the very top of the window.
		RenderUtil.horizontalGradient(g, winX + 8, winY + 1, winW() - 16, 2, RenderUtil.withAlpha(accent, fadeAlpha), RenderUtil.withAlpha(accent2, fadeAlpha));

		int logoY = winY + 11;
		RenderUtil.circle(g, winX + 18, logoY + 5, 5, RenderUtil.withAlpha(accent, fadeAlpha));
		g.drawString(font, "ZCLIENT", winX + 28, logoY, RenderUtil.withAlpha(0xFFFFFFFF, fadeAlpha));
		int nameW = font.width("ZCLIENT");
		g.drawString(font, " v" + ZClient.VERSION, winX + 28 + nameW, logoY, RenderUtil.withAlpha(COL_MUTED, fadeAlpha));
		g.drawString(font, "Minecraft 1.21.11", winX + 28, logoY + 11, RenderUtil.withAlpha(COL_FAINT, fadeAlpha));

		// Right side buttons: theme dot, Reset, Close
		int btnY = winY + 9;
		int closeX = winX + winW() - 30;
		int resetW = 52;
		int resetX = closeX - resetW - 8;
		int dotX = resetX - 26;

		// Theme dot
		RenderUtil.circle(g, dotX + 9, btnY + 9, 8, RenderUtil.withAlpha(accent, fadeAlpha));
		RenderUtil.circle(g, dotX + 9, btnY + 9, 4, 0xFFFFFFFF);
		addRegion(dotX, btnY, 18, 18, 0, false, () -> {
			ZClient.accentIndex = (ZClient.accentIndex + 1) % ZClient.ACCENTS.length;
			ZClient.config.save();
		});

		// Reset all
		boolean resetHover = isHover(mouseX, mouseY, resetX, btnY, resetW, 18);
		RenderUtil.roundRect(g, resetX, btnY, resetW, 18, 5, resetHover ? 0xFF2A2A3A : 0xFF1A1A26);
		g.drawString(font, "Reset", resetX + 13, btnY + 5, COL_TEXT);
		addRegion(resetX, btnY, resetW, 18, 0, false, () -> {
			for (Module module : ZClient.modules.getModules()) {
				module.setEnabled(false);
			}
			ZClient.config.save();
		});

		// Close
		boolean closeHover = isHover(mouseX, mouseY, closeX, btnY, 20, 18);
		RenderUtil.roundRect(g, closeX, btnY, 20, 18, 5, closeHover ? 0xFFE04455 : 0xFF1A1A26);
		g.drawString(font, "x", closeX + 7, btnY + 5, 0xFFFFFFFF);
		addRegion(closeX, btnY, 20, 18, 0, false, this::closeGui);

		// Header drag region (added last => highest priority under buttons already added? regions are hit-tested in reverse, so add drag first visually;
		// we add it now but buttons were added before, reverse order means drag would win. To avoid that, header drag is handled separately in mouseClicked.)
		g.fill(winX + 8, winY + HEADER_H - 1, winX + winW() - 8, winY + HEADER_H, RenderUtil.withAlpha(COL_BORDER, fadeAlpha));
	}

	private void drawSidebar(GuiGraphics g, int mouseX, int mouseY, int fadeAlpha) {
		int accent = ZClient.accent();
		int x = winX + 8;
		int y = winY + HEADER_H + 10;
		int w = SIDEBAR_W - 16;

		RenderUtil.roundRect(g, winX + 4, winY + HEADER_H + 4, SIDEBAR_W - 8, winH() - HEADER_H - FOOTER_H - 8, 8, RenderUtil.withAlpha(COL_SIDEBAR, fadeAlpha));

		g.drawString(font, "CATEGORIES", x + 6, y, RenderUtil.withAlpha(COL_FAINT, fadeAlpha));
		y += 14;

		for (Category category : Category.values()) {
			boolean selected = ZClient.selectedCategory == category;
			boolean hover = isHover(mouseX, mouseY, x, y, w, 26);
			if (selected) {
				RenderUtil.roundRect(g, x, y, w, 26, 6, RenderUtil.withAlpha(accent, 52));
				g.fill(x, y + 5, x + 3, y + 21, accent);
			} else if (hover) {
				RenderUtil.roundRect(g, x, y, w, 26, 6, 0xFF171722);
			}
			RenderUtil.circle(g, x + 12, y + 13, 3, selected ? accent : 0xFF4A4A5E);
			g.drawString(font, category.getDisplayName(), x + 22, y + 9,
					selected ? RenderUtil.withAlpha(0xFFFFFFFF, fadeAlpha) : RenderUtil.withAlpha(COL_MUTED, fadeAlpha));
			int count = ZClient.modules.getByCategory(category).size();
			String countText = String.valueOf(count);
			g.drawString(font, countText, x + w - font.width(countText) - 8, y + 9, RenderUtil.withAlpha(COL_FAINT, fadeAlpha));

			final Category cat = category;
			addRegion(x, y, w, 26, 0, false, () -> {
				ZClient.selectedCategory = cat;
				ZClient.config.save();
			});
			y += 30;
		}

		// Bottom info block (only if it fits below the categories;
		// on short windows it would overlap them, so skip it there)
		int infoY = winY + winH() - FOOTER_H - 62;
		if (infoY < y + 6) return;
		String playerName = minecraft != null && minecraft.player != null ? minecraft.player.getName().getString() : "-";
		long enabledCount = ZClient.modules.getModules().stream().filter(Module::isEnabled).count();
		g.drawString(font, "Player", x + 6, infoY, RenderUtil.withAlpha(COL_FAINT, fadeAlpha));
		g.drawString(font, trim(playerName, 18), x + 6, infoY + 10, RenderUtil.withAlpha(COL_TEXT, fadeAlpha));
		g.drawString(font, "Enabled: " + enabledCount + "/" + ZClient.modules.getModules().size(), x + 6, infoY + 22, RenderUtil.withAlpha(COL_MUTED, fadeAlpha));
		g.drawString(font, "Right Shift - menu", x + 6, infoY + 34, RenderUtil.withAlpha(COL_FAINT, fadeAlpha));
	}

	private void drawContent(GuiGraphics g, int mouseX, int mouseY, int fadeAlpha) {
		int cx = contentX() + PAD;
		int cy = contentY() + PAD;
		int cw = contentW() - PAD * 2;
		int ch = contentH() - PAD * 2;

		List<Module> modules = ZClient.modules.getByCategory(ZClient.selectedCategory);
		int totalH = computeContentHeight(modules);
		int maxScroll = Math.max(0, totalH - ch);
		int scroll = scrolls.getOrDefault(ZClient.selectedCategory, 0);
		scroll = Math.max(0, Math.min(scroll, maxScroll));
		scrolls.put(ZClient.selectedCategory, scroll);

		// Scrollbar
		if (maxScroll > 0) {
			int barX = contentX() + contentW() - 7;
			int barH = Math.max(18, (int) ((float) ch * ch / Math.max(1, totalH)));
			int barY = cy + (int) ((float) (ch - barH) * scroll / Math.max(1, maxScroll));
			RenderUtil.roundRect(g, barX, cy, 4, ch, 2, 0xFF1A1A26);
			RenderUtil.roundRect(g, barX, barY, 4, barH, 2, RenderUtil.withAlpha(ZClient.accent(), fadeAlpha));
		}

		g.enableScissor(cx - 2, cy - 2, cx + cw + 2, cy + ch + 2);
		int y = cy - scroll;
		for (Module module : modules) {
			y = drawModuleCard(g, module, cx, y, cw, mouseX, mouseY, fadeAlpha);
		}
		g.disableScissor();
	}

	private int computeContentHeight(List<Module> modules) {
		int h = 0;
		for (Module module : modules) {
			h += cardHeight(module) + 8;
		}
		return Math.max(0, h - 8);
	}

	private int cardHeight(Module module) {
		int h = 34;
		if (expanded.contains(module)) {
			h += 6;
			for (Setting setting : module.getSettings()) {
				h += settingHeight(setting);
			}
			h += 24; // bind row
		}
		return h;
	}

	private int settingHeight(Setting setting) {
		return switch (setting.getType()) {
			case BOOL, MODE -> 20;
			case SLIDER -> 27;
			case COLOR -> expandedColors.contains(setting) ? 20 + 3 * 17 : 20;
		};
	}

	private int drawModuleCard(GuiGraphics g, Module module, int x, int y, int w, int mouseX, int mouseY, int fadeAlpha) {
		int h = cardHeight(module);
		boolean hover = isHover(mouseX, mouseY, x, y, w, Math.min(h, 34));
		int accent = ZClient.accent();

		// Toggle animation
		float target = module.isEnabled() ? 1.0F : 0.0F;
		module.anim += (target - module.anim) * 0.25F;
		if (Math.abs(module.anim - target) < 0.01F) module.anim = target;

		RenderUtil.roundRect(g, x, y, w, h, 8, hover ? COL_CARD_HOVER : COL_CARD);
		if (module.isEnabled()) {
			RenderUtil.roundRect(g, x, y, w, h, 8, RenderUtil.withAlpha(accent, (int) (26 * module.anim)));
			g.fill(x, y + 8, x + 3, y + h - 8, accent);
		}

		// Name + description
		g.drawString(font, module.getName(), x + 12, y + 5, module.isEnabled() ? COL_TEXT : 0xFFB9B9C9);
		g.drawString(font, trim(module.getDescription(), 44), x + 12, y + 17, RenderUtil.withAlpha(COL_FAINT, fadeAlpha));

		// Bind hint
		int rightEdge = x + w - 12;
		if (module.getBind() >= 0) {
			String bindText = "[" + PlayerUtil.keyName(module.getBind()) + "]";
			rightEdge -= font.width(bindText) + 8;
			g.drawString(font, bindText, rightEdge + 2, y + 6, RenderUtil.withAlpha(accent, fadeAlpha));
		}

		// Card body regions added FIRST: hit-testing runs in reverse, so
		// the switch/arrow regions added later take priority over the body.
		addRegion(x, y, w, 34, 0, true, () -> {
			module.toggle();
			ZClient.config.save();
		});
		addRegion(x, y, w, 34, 1, true, () -> toggleExpanded(module));

		// Toggle switch
		int swW = 30;
		int swH = 15;
		int swX = rightEdge - swW - 6;
		int swY = y + 6;
		int trackColor = RenderUtil.lerpColor(0xFF33334A, accent, module.anim);
		RenderUtil.roundRect(g, swX, swY, swW, swH, 7, trackColor);
		int knobX = swX + 3 + (int) ((swW - 12) * module.anim);
		RenderUtil.circle(g, knobX + 4, swY + swH / 2, 4, 0xFFFFFFFF);
		addRegion(swX - 4, y, swW + 8, 34, 0, true, () -> {
			module.toggle();
			ZClient.config.save();
		});

		// Expand arrow (rightmost)
		String arrow = expanded.contains(module) ? "v" : ">";
		int arrowX = x + w - 22;
		g.drawString(font, arrow, arrowX + 5, y + 6, RenderUtil.withAlpha(COL_MUTED, fadeAlpha));
		addRegion(arrowX - 2, y, 20, 34, 0, true, () -> toggleExpanded(module));
		addRegion(arrowX - 2, y, 20, 34, 1, true, () -> toggleExpanded(module));

		if (expanded.contains(module)) {
			int sy = y + 40;
			g.fill(x + 12, sy - 4, x + w - 12, sy - 3, RenderUtil.withAlpha(COL_BORDER, fadeAlpha));
			for (Setting setting : module.getSettings()) {
				sy = drawSetting(g, module, setting, x + 12, sy, w - 24, mouseX, mouseY, fadeAlpha);
			}
			sy = drawBindRow(g, module, x + 12, sy, w - 24, fadeAlpha);
			return y + h + 8;
		}

		return y + h + 8;
	}

	private void toggleExpanded(Module module) {
		if (!expanded.remove(module)) {
			expanded.add(module);
		}
	}

	private int drawSetting(GuiGraphics g, Module module, Setting setting, int x, int y, int w, int mouseX, int mouseY, int fadeAlpha) {
		int accent = ZClient.accent();
		switch (setting.getType()) {
			case BOOL -> {
				BoolSetting bool = (BoolSetting) setting;
				g.drawString(font, bool.getName(), x, y + 3, RenderUtil.withAlpha(0xFFC9C9D9, fadeAlpha));
				int swW = 26, swH = 13;
				int swX = x + w - swW;
				int swY = y + 2;
				RenderUtil.roundRect(g, swX, swY, swW, swH, 6, bool.get() ? accent : 0xFF33334A);
				int knobX = swX + 3 + (bool.get() ? swW - 12 : 0);
				RenderUtil.circle(g, knobX + 4, swY + swH / 2, 4, 0xFFFFFFFF);
				addRegion(x, y, w, 20, 0, true, () -> {
					bool.toggle();
					ZClient.config.save();
				});
				return y + 20;
			}
			case MODE -> {
				ModeSetting mode = (ModeSetting) setting;
				g.drawString(font, mode.getName(), x, y + 3, RenderUtil.withAlpha(0xFFC9C9D9, fadeAlpha));
				String value = mode.get();
				int pillW = font.width(value) + 20;
				int pillX = x + w - pillW;
				RenderUtil.roundRect(g, pillX, y + 1, pillW, 16, 5, RenderUtil.withAlpha(accent, 46));
				g.drawString(font, "<", pillX + 5, y + 5, RenderUtil.withAlpha(accent, fadeAlpha));
				g.drawString(font, value, pillX + 13, y + 5, COL_TEXT);
				g.drawString(font, ">", pillX + pillW - 11, y + 5, RenderUtil.withAlpha(accent, fadeAlpha));
				addRegion(pillX, y, pillW, 18, 0, true, () -> {
					mode.cycle(1);
					ZClient.config.save();
				});
				addRegion(pillX, y, pillW, 18, 1, true, () -> {
					mode.cycle(-1);
					ZClient.config.save();
				});
				return y + 20;
			}
			case SLIDER -> {
				SliderSetting slider = (SliderSetting) setting;
				g.drawString(font, slider.getName(), x, y + 1, RenderUtil.withAlpha(0xFFC9C9D9, fadeAlpha));
				String val = slider.getFormatted();
				g.drawString(font, val, x + w - font.width(val), y + 1, RenderUtil.withAlpha(accent, fadeAlpha));
				int trackX = x + 2;
				int trackW = w - 4;
				int trackY = y + 17;
				drawSliderTrack(g, trackX, trackY, trackW, slider.getMin(), slider.getMax(), slider.get(), accent);
				addSliderRegion(trackX, y + 11, trackW, 16, slider, null, -1);
				return y + 27;
			}
			case COLOR -> {
				ColorSetting color = (ColorSetting) setting;
				g.drawString(font, color.getName(), x, y + 3, RenderUtil.withAlpha(0xFFC9C9D9, fadeAlpha));
				int swX = x + w - 30;
				RenderUtil.roundRect(g, swX, y + 2, 28, 14, 4, color.getColor());
				strokeRoundRect(g, swX, y + 2, 28, 14, 4, 0xFF3A3A4E);
				addRegion(swX, y, 30, 18, 0, true, () -> {
					if (!expandedColors.remove(color)) expandedColors.add(color);
				});
				int sy = y + 20;
				if (expandedColors.contains(color)) {
					String[] labels = {"R", "G", "B"};
					int[] fills = {0xFFFF5555, 0xFF55FF55, 0xFF5555FF};
					for (int i = 0; i < 3; i++) {
						final int comp = i;
						g.drawString(font, labels[i], x + 4, sy + 2, RenderUtil.withAlpha(0xFFC9C9D9, fadeAlpha));
						String val = String.valueOf(color.getComponent(i));
						g.drawString(font, val, x + w - font.width(val) - 2, sy + 2, RenderUtil.withAlpha(0xFFC9C9D9, fadeAlpha));
						int trackX = x + 16;
						int trackW = w - 36;
						int trackY = sy + 10;
						drawSliderTrack(g, trackX, trackY, trackW, 0, 255, color.getComponent(i), fills[i]);
						addSliderRegion(trackX, sy + 4, trackW, 16, null, color, comp);
						sy += 17;
					}
				}
				return sy;
			}
		}
		return y + 20;
	}

	private void drawSliderTrack(GuiGraphics g, int trackX, int trackY, int trackW, double min, double max, double value, int fillColor) {
		double frac = (value - min) / Math.max(0.0001, max - min);
		frac = Math.max(0.0, Math.min(1.0, frac));
		RenderUtil.roundRect(g, trackX, trackY, trackW, 4, 2, COL_TRACK);
		int filled = (int) (trackW * frac);
		if (filled > 3) {
			RenderUtil.roundRect(g, trackX, trackY, filled, 4, 2, fillColor);
		}
		int knobX = trackX + (int) (trackW * frac);
		RenderUtil.circle(g, knobX, trackY + 2, 5, fillColor);
		RenderUtil.circle(g, knobX, trackY + 2, 2, 0xFFFFFFFF);
	}

	private int drawBindRow(GuiGraphics g, Module module, int x, int y, int w, int fadeAlpha) {
		int accent = ZClient.accent();
		g.drawString(font, "Bind", x, y + 5, RenderUtil.withAlpha(0xFFC9C9D9, fadeAlpha));
		String label;
		boolean capturing = bindingModule == module;
		if (capturing) {
			label = "Press a key... (Esc = clear)";
		} else if (module.getBind() >= 0) {
			label = PlayerUtil.keyName(module.getBind());
		} else {
			label = "None";
		}
		int pillW = font.width(label) + 18;
		int pillX = x + w - pillW;
		RenderUtil.roundRect(g, pillX, y + 2, pillW, 16, 5, capturing ? RenderUtil.withAlpha(accent, 70) : 0xFF1F1F2C);
		g.drawString(font, label, pillX + 9, y + 6, capturing ? accent : COL_TEXT);
		addRegion(pillX, y, pillW, 18, 0, true, () -> bindingModule = module);
		return y + 24;
	}

	private void drawFooter(GuiGraphics g, int fadeAlpha) {
		int y = winY + winH() - FOOTER_H;
		g.fill(winX + 8, y, winX + winW() - 8, y + 1, RenderUtil.withAlpha(COL_BORDER, fadeAlpha));
		String left = "LMB - toggle  |  RMB - settings  |  Drag header to move";
		g.drawString(font, left, winX + 14, y + 8, RenderUtil.withAlpha(COL_FAINT, fadeAlpha));
		String right = "Right Shift - close";
		g.drawString(font, right, winX + winW() - 14 - font.width(right), y + 8, RenderUtil.withAlpha(COL_FAINT, fadeAlpha));
	}

	// ------------------------------------------------------------------
	// Input
	// ------------------------------------------------------------------

	private void addRegion(int x, int y, int w, int h, int button, boolean content, Runnable action) {
		Region region = new Region();
		region.x = x;
		region.y = y;
		region.w = w;
		region.h = h;
		region.button = button;
		region.content = content;
		region.action = action;
		regions.add(region);
	}

	private void addSliderRegion(int trackX, int y, int trackW, int h, SliderSetting slider, ColorSetting color, int colorComp) {
		Region region = new Region();
		region.x = trackX - 4;
		region.y = y;
		region.w = trackW + 8;
		region.h = h;
		region.button = 0;
		region.content = true;
		region.slider = slider;
		region.color = color;
		region.colorComp = colorComp;
		region.trackX = trackX;
		region.trackW = trackW;
		regions.add(region);
	}

	private boolean isHover(int mouseX, int mouseY, int x, int y, int w, int h) {
		return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
	}

	private boolean inContentViewport(double mx, double my) {
		return mx >= contentX() && mx < contentX() + contentW()
				&& my >= contentY() && my < contentY() + contentH();
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
		double mx = click.x();
		double my = click.y();
		int button = click.button();

		// Header drag (when not clicking a header button).
		if (button == 0 && my >= winY && my < winY + HEADER_H
				&& mx >= winX && mx < winX + winW()) {
			boolean hitButton = false;
			for (int i = regions.size() - 1; i >= 0; i--) {
				Region r = regions.get(i);
				if (!r.content && r.button == button && r.contains(mx, my)) {
					hitButton = true;
					break;
				}
			}
			if (!hitButton) {
				draggingWindow = true;
				dragOffX = mx - winX;
				dragOffY = my - winY;
				return true;
			}
		}

		for (int i = regions.size() - 1; i >= 0; i--) {
			Region r = regions.get(i);
			if (r.button != -1 && r.button != button) continue;
			if (!r.contains(mx, my)) continue;
			if (r.content && !inContentViewport(mx, my)) continue;

			if (r.slider != null || r.color != null) {
				draggingSlider = r.slider;
				draggingColor = r.color;
				draggingColorComp = r.colorComp;
				dragTrackX = r.trackX;
				dragTrackW = r.trackW;
				updateSliderDrag(mx);
				return true;
			}
			if (r.action != null) {
				r.action.run();
				return true;
			}
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent click) {
		boolean wasDragging = draggingSlider != null || draggingColor != null;
		draggingSlider = null;
		draggingColor = null;
		draggingColorComp = -1;
		draggingWindow = false;
		if (wasDragging) {
			ZClient.config.save();
		}
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent click, double dragX, double dragY) {
		double mx = click.x();
		double my = click.y();
		if (draggingWindow) {
			winX = (int) (mx - dragOffX);
			winY = (int) (my - dragOffY);
			winX = Math.max(-winW() + 60, Math.min(winX, width - 60));
			winY = Math.max(0, Math.min(winY, height - 30));
			ZClient.windowX = winX;
			ZClient.windowY = winY;
			return true;
		}
		if (draggingSlider != null || draggingColor != null) {
			updateSliderDrag(mx);
			return true;
		}
		return super.mouseDragged(click, dragX, dragY);
	}

	private void updateSliderDrag(double mx) {
		if (dragTrackW <= 0) return;
		double frac = (mx - dragTrackX) / (double) dragTrackW;
		frac = Math.max(0.0, Math.min(1.0, frac));
		if (draggingSlider != null) {
			double value = draggingSlider.getMin() + frac * (draggingSlider.getMax() - draggingSlider.getMin());
			draggingSlider.set(value);
		} else if (draggingColor != null) {
			draggingColor.setComponent(draggingColorComp, (int) Math.round(frac * 255.0));
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (inContentViewport(mouseX, mouseY)) {
			int scroll = scrolls.getOrDefault(ZClient.selectedCategory, 0);
			scroll -= (int) (verticalAmount * 22);
			scrolls.put(ZClient.selectedCategory, Math.max(0, scroll));
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		int key = event.key();

		if (bindingModule != null) {
			if (key == GLFW.GLFW_KEY_ESCAPE) {
				bindingModule.setBind(-1);
			} else {
				bindingModule.setBind(key);
			}
			bindingModule = null;
			ZClient.config.save();
			return true;
		}

		if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
			closeGui();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private void closeGui() {
		ZClient.config.save();
		if (minecraft != null) {
			minecraft.setScreen(null);
		}
	}

	@Override
	public void removed() {
		super.removed();
		ZClient.config.save();
	}

	private static String trim(String text, int maxChars) {
		if (text.length() <= maxChars) return text;
		return text.substring(0, Math.max(0, maxChars - 3)) + "...";
	}
}
