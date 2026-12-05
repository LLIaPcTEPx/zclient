package ru.zclient.modules.player;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import ru.zclient.core.Category;
import ru.zclient.core.Module;
import ru.zclient.core.SliderSetting;

public class AutoEat extends Module {
	private final SliderSetting hunger = add(new SliderSetting("Hunger", 1.0, 19.0, 14.0, 0));
	private final SliderSetting health = add(new SliderSetting("Health", 1.0, 20.0, 10.0, 0));

	private int prevSlot = -1;
	private boolean eating;

	public AutoEat() {
		super("AutoEat", "Automatically eats food from your hotbar when hungry", Category.PLAYER);
	}

	@Override
	protected void onTick() {
		if (mc.player == null || mc.gameMode == null) return;

		boolean hungry = mc.player.getFoodData().getFoodLevel() <= hunger.getInt();
		boolean hurt = mc.player.getHealth() <= health.get();
		if (!hungry && !hurt) {
			stopEating();
			return;
		}

		// Already eating the selected food? Keep using it.
		ItemStack held = mc.player.getMainHandItem();
		if (eating && isFood(held) && mc.player.isUsingItem()) {
			return;
		}

		int slot = findFood();
		if (slot < 0) {
			stopEating();
			return;
		}

		if (prevSlot < 0) {
			prevSlot = mc.player.getInventory().getSelectedSlot();
		}
		mc.player.getInventory().setSelectedSlot(slot);
		eating = true;
		mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
	}

	private void stopEating() {
		if (!eating) return;
		eating = false;
		if (prevSlot >= 0 && mc.player != null) {
			mc.player.getInventory().setSelectedSlot(prevSlot);
		}
		prevSlot = -1;
	}

	@Override
	protected void onDisable() {
		stopEating();
	}

	private boolean isFood(ItemStack stack) {
		return !stack.isEmpty() && stack.get(DataComponents.FOOD) != null;
	}

	private int findFood() {
		for (int i = 0; i < 9; i++) {
			if (isFood(mc.player.getInventory().getItem(i))) return i;
		}
		return -1;
	}
}
