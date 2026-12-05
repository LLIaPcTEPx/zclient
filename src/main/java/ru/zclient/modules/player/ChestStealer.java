package ru.zclient.modules.player;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;

public class ChestStealer extends Module {
	private final SliderSetting delay = add(new SliderSetting("Delay (ticks)", 0.0, 10.0, 1.0, 0));

	private int tickCounter;

	public ChestStealer() {
		super("ChestStealer", "Quick-moves all loot from opened chests", Category.PLAYER);
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.gameMode == null || mc.screen == null) return;
		if (!(mc.screen instanceof AbstractContainerScreen<?> screen)) return;

		AbstractContainerMenu menu = screen.getMenu();
		if (menu == mc.player.inventoryMenu) return;

		if (tickCounter++ < delay.getInt()) return;
		tickCounter = 0;

		// In chest-like menus the player inventory always occupies the last
		// 36 slots (27 main + 9 hotbar); everything before that is loot.
		int containerSlots = menu.slots.size() - 36;
		if (containerSlots <= 0) return;

		for (int i = 0; i < containerSlots; i++) {
			if (!menu.getSlot(i).getItem().isEmpty()) {
				mc.gameMode.handleInventoryMouseClick(
						menu.containerId, i, 0, ClickType.QUICK_MOVE, mc.player);
				return; // one stack per tick, like a human
			}
		}
	}
}
