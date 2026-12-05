package ru.zclient.modules.render;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.util.RenderUtil;

public class ArmorHud extends Module {
	private static final EquipmentSlot[] SLOTS = {
			EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
	};

	public ArmorHud() {
		super("ArmorHUD", "Shows your equipped armor above the hotbar", Category.RENDER);
	}

	@Override
	protected void onHud(GuiGraphics g) {
		if (mc.player == null) return;

		int slot = 18;
		int gap = 2;
		int totalW = SLOTS.length * slot + (SLOTS.length - 1) * gap;
		int startX = g.guiWidth() / 2 - totalW / 2;
		int y = g.guiHeight() - 82;

		for (int i = 0; i < SLOTS.length; i++) {
			ItemStack stack = mc.player.getItemBySlot(SLOTS[i]);
			int x = startX + i * (slot + gap);
			RenderUtil.roundRect(g, x, y, slot, slot, 4, 0xA612121A);
			if (stack != null && !stack.isEmpty()) {
				try {
					g.renderItem(stack, x + 1, y + 1);
					g.renderItemDecorations(mc.font, stack, x + 1, y + 1, null);
				} catch (Exception ignored) {
				}
			}
		}
	}
}
