package dev.cluttercraft.gameplay;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Hands an item to a player: into the inventory, or dropped at their feet if it is full. */
public final class Gifts {
	private Gifts() {}

	public static void give(Player player, ItemStack stack) {
		if (!stack.isEmpty() && !player.getInventory().add(stack)) {
			player.spawnAtLocation((net.minecraft.server.level.ServerLevel) player.level(), stack);
		}
	}
}
