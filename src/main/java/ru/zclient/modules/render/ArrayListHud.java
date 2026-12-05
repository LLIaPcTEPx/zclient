package ru.zclient.modules.render;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import ru.zclient.ZClient;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.util.RenderUtil;

public class ArrayListHud extends Module {
	public ArrayListHud() {
		super("ArrayList", "List of currently enabled modules (top right)", Category.RENDER);
	}

	@Override
	protected void onHud(GuiGraphics g) {
		if (mc.font == null) return;
		Font font = mc.font;

		List<Module> enabled = new ArrayList<>();
		for (Module module : ZClient.modules.getModules()) {
			if (!module.isEnabled()) continue;
			if (module instanceof ArrayListHud) continue;
			enabled.add(module);
		}
		if (enabled.isEmpty()) return;
		enabled.sort(Comparator.comparingInt((Module m) -> -font.width(m.getName())));

		int screenW = g.guiWidth();
		int x = screenW - 6;
		int y = 6;
		int rowH = font.lineHeight + 6;

		for (Module module : enabled) {
			String name = module.getName();
			int textW = font.width(name);
			int w = textW + 16;
			int left = x - w;
			RenderUtil.roundRect(g, left, y, w, rowH, 4, 0xCC12121A);
			g.fill(left, y + 3, left + 2, y + rowH - 3, ZClient.accent());
			g.drawString(font, name, left + 7, y + 3, 0xFFE8E8F2);
			y += rowH + 3;
		}
	}
}
