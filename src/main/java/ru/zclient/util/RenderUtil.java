package ru.zclient.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/**
 * Small 2D helpers for the modern ClickGUI / HUD (rounded rectangles, circles,
 * gradients) plus the 3D filled-box helper used by the visual modules.
 * All 3D drawing goes through {@code RenderTypes.debugFilledBox()} which only
 * needs POSITION_COLOR vertices — the most stable render layer across versions.
 */
public final class RenderUtil {
	private RenderUtil() {
	}

	public static int clamp255(int v) {
		return Math.max(0, Math.min(255, v));
	}

	public static int withAlpha(int argb, int alpha) {
		return (clamp255(alpha) << 24) | (argb & 0x00FFFFFF);
	}

	public static int lerpColor(int c1, int c2, float t) {
		int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
		int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
		int a = (int) (a1 + (a2 - a1) * t);
		int r = (int) (r1 + (r2 - r1) * t);
		int g = (int) (g1 + (g2 - g1) * t);
		int b = (int) (b1 + (b2 - b1) * t);
		return (clamp255(a) << 24) | (clamp255(r) << 16) | (clamp255(g) << 8) | clamp255(b);
	}

	/** Rounded rectangle drawn with horizontal scanlines (no shader/texture needed). */
	public static void roundRect(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
		if (w <= 0 || h <= 0) return;
		int r = Math.min(radius, Math.min(w, h) / 2);
		if (r <= 0) {
			g.fill(x, y, x + w, y + h, color);
			return;
		}
		for (int row = 0; row < h; row++) {
			int inset = 0;
			if (row < r) {
				int dy = r - row;
				inset = r - (int) Math.floor(Math.sqrt((double) r * r - (double) dy * dy));
			} else if (row >= h - r) {
				int dy = row - (h - r) + 1;
				inset = r - (int) Math.floor(Math.sqrt((double) r * r - (double) dy * dy));
			}
			g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
		}
	}

	/** Filled circle (scanline based). */
	public static void circle(GuiGraphics g, int centerX, int centerY, int radius, int color) {
		for (int dy = -radius; dy <= radius; dy++) {
			int dx = (int) Math.floor(Math.sqrt((double) radius * radius - (double) dy * dy));
			g.fill(centerX - dx, centerY + dy, centerX + dx + 1, centerY + dy + 1, color);
		}
	}

	/** Horizontal gradient made of thin vertical strips. */
	public static void horizontalGradient(GuiGraphics g, int x, int y, int w, int h, int colorLeft, int colorRight) {
		if (w <= 0 || h <= 0) return;
		int strip = 4;
		for (int sx = 0; sx < w; sx += strip) {
			float t = w <= 1 ? 0f : (float) sx / (float) w;
			g.fill(x + sx, y, Math.min(x + w, x + sx + strip), y + h, lerpColor(colorLeft, colorRight, t));
		}
	}

	/** Soft fake shadow: two layered rounded rects behind the window. */
	public static void shadow(GuiGraphics g, int x, int y, int w, int h, int radius) {
		roundRect(g, x - 2, y + 3, w + 4, h + 4, radius + 2, 0x38000000);
		roundRect(g, x - 1, y + 2, w + 2, h + 2, radius + 1, 0x46000000);
	}

	// ---------------------------------------------------------------------
	// 3D helpers (visual modules). Coordinates are world coordinates; the
	// caller translates the PoseStack by -cameraPos before drawing.
	// ---------------------------------------------------------------------

	/** Translucent filled box — same technique as Fabric API's own render test. */
	public static void drawFilledBox(Matrix4f matrix, VertexConsumer consumer, AABB box, int color) {
		// Front
		consumer.addVertex(matrix, (float) box.minX, (float) box.minY, (float) box.minZ).setColor(color);
		consumer.addVertex(matrix, (float) box.maxX, (float) box.minY, (float) box.minZ).setColor(color);
		consumer.addVertex(matrix, (float) box.maxX, (float) box.maxY, (float) box.minZ).setColor(color);
		consumer.addVertex(matrix, (float) box.minX, (float) box.maxY, (float) box.minZ).setColor(color);
		// Back
		consumer.addVertex(matrix, (float) box.maxX, (float) box.minY, (float) box.maxZ).setColor(color);
		consumer.addVertex(matrix, (float) box.minX, (float) box.minY, (float) box.maxZ).setColor(color);
		consumer.addVertex(matrix, (float) box.minX, (float) box.maxY, (float) box.maxZ).setColor(color);
		consumer.addVertex(matrix, (float) box.maxX, (float) box.maxY, (float) box.maxZ).setColor(color);
		// Left
		consumer.addVertex(matrix, (float) box.minX, (float) box.minY, (float) box.maxZ).setColor(color);
		consumer.addVertex(matrix, (float) box.minX, (float) box.minY, (float) box.minZ).setColor(color);
		consumer.addVertex(matrix, (float) box.minX, (float) box.maxY, (float) box.minZ).setColor(color);
		consumer.addVertex(matrix, (float) box.minX, (float) box.maxY, (float) box.maxZ).setColor(color);
		// Right
		consumer.addVertex(matrix, (float) box.maxX, (float) box.minY, (float) box.minZ).setColor(color);
		consumer.addVertex(matrix, (float) box.maxX, (float) box.minY, (float) box.maxZ).setColor(color);
		consumer.addVertex(matrix, (float) box.maxX, (float) box.maxY, (float) box.maxZ).setColor(color);
		consumer.addVertex(matrix, (float) box.maxX, (float) box.maxY, (float) box.minZ).setColor(color);
		// Top
		consumer.addVertex(matrix, (float) box.minX, (float) box.maxY, (float) box.minZ).setColor(color);
		consumer.addVertex(matrix, (float) box.maxX, (float) box.maxY, (float) box.minZ).setColor(color);
		consumer.addVertex(matrix, (float) box.maxX, (float) box.maxY, (float) box.maxZ).setColor(color);
		consumer.addVertex(matrix, (float) box.minX, (float) box.maxY, (float) box.maxZ).setColor(color);
		// Bottom
		consumer.addVertex(matrix, (float) box.minX, (float) box.minY, (float) box.maxZ).setColor(color);
		consumer.addVertex(matrix, (float) box.maxX, (float) box.minY, (float) box.maxZ).setColor(color);
		consumer.addVertex(matrix, (float) box.maxX, (float) box.minY, (float) box.minZ).setColor(color);
		consumer.addVertex(matrix, (float) box.minX, (float) box.minY, (float) box.minZ).setColor(color);
	}

	public static Matrix4f topMatrix(PoseStack matrices) {
		return matrices.last().pose();
	}
}
