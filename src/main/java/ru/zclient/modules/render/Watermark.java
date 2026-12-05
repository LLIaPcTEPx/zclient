package ru.zclient.modules.render;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import ru.zclient.ZClient;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.util.RenderUtil;

public class Watermark extends Module {
	// Own FPS counter (frames per 500 ms window) — no reliance on internal fields.
	private int frames;
	private long lastSampleMs;
	private int fps;

	public Watermark() {
		super("Watermark", "ZClient logo with FPS / ping / coords", Category.RENDER);
	}

	@Override
	protected void onHud(GuiGraphics g) {
		if (mc.player == null || mc.font == null) return;
		Font font = mc.font;

		frames++;
		long now = System.currentTimeMillis();
		if (now - lastSampleMs >= 500) {
			fps = (int) Math.round(frames * 1000.0 / Math.max(1, now - lastSampleMs));
			frames = 0;
			lastSampleMs = now;
		}
		int ping = 0;
		try {
			if (mc.player.connection != null) {
				var info = mc.player.connection.getPlayerInfo(mc.player.getUUID());
				if (info != null) ping = info.getLatency();
			}
		} catch (Exception ignored) {
		}

		String coords = String.format(java.util.Locale.US, "XYZ: %d / %d / %d",
				(int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ());
		String text = "ZCLIENT";
		String suffix = " | " + fps + " FPS | " + ping + " ms | " + coords;

		int padX = 8;
		int padY = 5;
		int textW = font.width(text) + font.width(suffix);
		int w = textW + padX * 2 + 10;
		int h = font.lineHeight + padY * 2;
		int x = 6;
		int y = 6;

		RenderUtil.roundRect(g, x, y, w, h, 6, 0xE6121218);
		RenderUtil.roundRect(g, x, y, w, 1, 0, RenderUtil.withAlpha(ZClient.accent(), 160));
		RenderUtil.circle(g, x + padX + 2, y + h / 2, 3, ZClient.accent());
		g.drawString(font, text, x + padX + 10, y + padY, ZClient.accent());
		g.drawString(font, suffix, x + padX + 10 + font.width(text), y + padY, 0xFFD8D8E2);
	}
}
