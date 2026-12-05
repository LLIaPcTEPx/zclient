package ru.zclient.modules.player;

import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;

public class AutoTotem extends Module {
	private final SliderSetting health = add(new SliderSetting("Health", 1.0, 20.0, 8.0, 0));

	public AutoTotem() {
		super("AutoTotem", "Puts a totem in your offhand when health is low", Category.PLAYER);
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.gameMode == null) return;
		if (mc.player.getHealth() > health.get()) return;
		if (mc.player.getOffhandItem().getItem() == Items.TOTEM_OF_UNDYING) return;

		// Find a totem in the hotbar.
		for (int i = 0; i < 9; i++) {
			if (mc.player.getInventory().getItem(i).getItem() == Items.TOTEM_OF_UNDYING) {
				// Player inventory menu: hotbar slot i == menu slot 36+i, offhand == 45.
				// SWAP with button=i swaps the offhand slot with hotbar slot i.
				mc.gameMode.handleInventoryMouseClick(
						mc.player.inventoryMenu.containerId, 45, i, ClickType.SWAP, mc.player);
				return;
			}
		}
	}
}
