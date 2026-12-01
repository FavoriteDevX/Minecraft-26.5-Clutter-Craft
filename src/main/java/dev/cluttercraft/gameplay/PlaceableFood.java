package dev.cluttercraft.gameplay;

import dev.cluttercraft.block.PlacedStewBlock;
import dev.cluttercraft.registry.CCBlocks;
import java.util.Map;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Sneak + use a Mushroom Stew, Beetroot Soup, Rabbit Stew, Pumpkin Pie or an empty Bowl on a
 * block to set it down like any block. Use the placed food to eat it.
 */
public final class PlaceableFood {
	private PlaceableFood() {}

	public static BlockState placedState(ItemStack stack) {
		Map<Item, BlockState> table = Map.of(
			Items.MUSHROOM_STEW, CCBlocks.PLACED_MUSHROOM_STEW.defaultBlockState(),
			Items.BEETROOT_SOUP, CCBlocks.PLACED_BEETROOT_SOUP.defaultBlockState(),
			Items.RABBIT_STEW, CCBlocks.PLACED_RABBIT_STEW.defaultBlockState(),
			Items.PUMPKIN_PIE, CCBlocks.PLACED_PUMPKIN_PIE.defaultBlockState(),
			Items.BOWL, CCBlocks.PLACED_MUSHROOM_STEW.defaultBlockState().setValue(PlacedStewBlock.FILLED, false));
		return table.get(stack.getItem());
	}

	public static void init() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (!player.isSecondaryUseActive() || player.isSpectator()) {
				return InteractionResult.PASS;
			}
			BlockState state = placedState(player.getItemInHand(hand));
			return state == null ? InteractionResult.PASS : Placement.place(player, level, hand, hit, state);
		});
	}
}
