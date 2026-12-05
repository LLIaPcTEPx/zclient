package ru.zclient.modules.render;

import net.minecraft.client.gui.GuiGraphics;
import ru.zclient.ZClient;
import ru.zclient.core.Category;
import ru.zclient.core.Module;

public class Crosshair extends Module {
	public Crosshair() {
		super("Crosshair", "Custom crosshair with a center dot", Category.RENDER);
	}

	@Override
	protected void onHud(GuiGraphics g) {
		if (mc.player == null || mc.screen != null) return;
		int cx = g.guiWidth() / 2;
		int cy = g.guiHeight() / 2;
		int len = 6;
		int gap = 3;
		int color = ZClient.accent();
		int shadow = 0xAA000000;

		// shadow pass
		draw(g, cx, cy, len, gap, shadow, 1);
		draw(g, cx, cy, len, gap, color, 0);
	}

	private void draw(GuiGraphics g, int cx, int cy, int len, int gap, int color, int off) {
		g.fill(cx - gap - len + off, cy - 1 + off, cx - gap + off, cy + off, color); // left
		g.fill(cx + gap + off, cy - 1 + off, cx + gap + len + off, cy + off, color); // right
		g.fill(cx - 1 + off, cy - gap - len + off, cx + off, cy - gap + off, color); // top
		g.fill(cx - 1 + off, cy + gap + off, cx + off, cy + gap + len + off, color); // bottom
		g.fill(cx - 1 + off, cy - 1 + off, cx + 1 + off, cy + 1 + off, color); // dot
	}
}
