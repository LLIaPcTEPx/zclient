package ru.zclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Shared gameplay helpers used by combat / movement / player modules. */
public final class PlayerUtil {
	private PlayerUtil() {
	}

	public static Minecraft mc() {
		return Minecraft.getInstance();
	}

	public static boolean ready() {
		Minecraft mc = mc();
		return mc.player != null && mc.level != null && mc.gameMode != null;
	}

	/** Yaw (degrees) that faces {@code from} -> {@code to} (vanilla convention). */
	public static float yawTo(Vec3 from, Vec3 to) {
		double dx = to.x - from.x;
		double dz = to.z - from.z;
		return (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
	}

	/** Pitch (degrees) that faces {@code from} -> {@code to} (vanilla convention). */
	public static float pitchTo(Vec3 from, Vec3 to) {
		double dx = to.x - from.x;
		double dz = to.z - from.z;
		double dy = to.y - from.y;
		double horizontal = Math.sqrt(dx * dx + dz * dz);
		return (float) -Math.toDegrees(Math.atan2(dy, horizontal));
	}

	public static Vec3 eyePos(Entity entity) {
		return entity.getEyePosition();
	}

	public static Vec3 centerPos(LivingEntity entity) {
		return new Vec3(entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ());
	}

	public static boolean isValidTarget(LivingEntity entity, boolean onlyPlayers) {
		Minecraft mc = mc();
		if (entity == mc.player) return false;
		if (!entity.isAlive()) return false;
		if (entity.isSpectator()) return false;
		if (onlyPlayers) {
			return entity instanceof Player;
		}
		// Never attack armor stands / harmless decorations in non-player mode.
		return !(entity instanceof net.minecraft.world.entity.decoration.ArmorStand);
	}

	public static String keyName(int code) {
		if (code < 0) return "None";
		if (code >= 65 && code <= 90) return String.valueOf((char) code); // GLFW letters == ASCII
		if (code >= 48 && code <= 57) return String.valueOf((char) code); // GLFW digits == ASCII
		if (code >= 290 && code <= 301) return "F" + (code - 289);
		return switch (code) {
			case 32 -> "Space";
			case 256 -> "Esc";
			case 257 -> "Enter";
			case 258 -> "Tab";
			case 259 -> "Backspace";
			case 260 -> "Insert";
			case 261 -> "Delete";
			case 262 -> "Right";
			case 263 -> "Left";
			case 264 -> "Down";
			case 265 -> "Up";
			case 266 -> "PgUp";
			case 267 -> "PgDn";
			case 268 -> "Home";
			case 269 -> "End";
			case 340 -> "LShift";
			case 341 -> "LCtrl";
			case 342 -> "LAlt";
			case 344 -> "RShift";
			case 345 -> "RCtrl";
			case 346 -> "RAlt";
			case 39 -> "'";
			case 44 -> ",";
			case 45 -> "-";
			case 46 -> ".";
			case 47 -> "/";
			case 59 -> ";";
			case 61 -> "=";
			case 91 -> "[";
			case 92 -> "\\";
			case 93 -> "]";
			case 96 -> "`";
			default -> "Key " + code;
		};
	}

	/** First hotbar slot (0..8) holding the given item, or -1. */
	public static int findInHotbar(Item item) {
		Minecraft mc = mc();
		if (mc.player == null) return -1;
		for (int i = 0; i < 9; i++) {
			ItemStack stack = mc.player.getInventory().getItem(i);
			if (!stack.isEmpty() && stack.getItem() == item) return i;
		}
		return -1;
	}

	public static BlockPos blockPosOf(Entity entity) {
		return new BlockPos(
				(int) Math.floor(entity.getX()),
				(int) Math.floor(entity.getY()),
				(int) Math.floor(entity.getZ()));
	}
}
