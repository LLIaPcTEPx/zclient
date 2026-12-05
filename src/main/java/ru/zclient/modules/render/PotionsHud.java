package ru.zclient.modules.render;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import ru.zclient.ZClient;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.util.RenderUtil;

public class PotionsHud extends Module {
	public PotionsHud() {
		super("PotionsHUD", "Lists active potion effects on the left side", Category.RENDER);
	}

	@Override
	protected void onHud(GuiGraphics g) {
		if (mc.player == null || mc.font == null) return;
		Font font = mc.font;

		List<MobEffectInstance> effects = new ArrayList<>(mc.player.getActiveEffects());
		if (effects.isEmpty()) return;

		int x = 6;
		int y = 34;
		for (MobEffectInstance effect : effects) {
			String name;
			try {
				name = effect.getEffect().value().getDisplayName().getString();
			} catch (Exception e) {
				continue;
			}
			int amplifier = effect.getAmplifier();
			if (amplifier > 0) name += " " + (amplifier + 1);
			int seconds = effect.getDuration() / 20;
			String time = effect.isInfiniteDuration() ? "inf" : (seconds / 60) + ":" + String.format("%02d", seconds % 60);
			String text = name + "  " + time;

			int w = font.width(text) + 16;
			int h = font.lineHeight + 6;
			RenderUtil.roundRect(g, x, y, w, h, 4, 0xCC12121A);
			g.fill(x, y + 3, x + 2, y + h - 3, ZClient.accent());
			g.drawString(font, text, x + 7, y + 3, 0xFFE8E8F2);
			y += h + 3;
		}
	}
}
