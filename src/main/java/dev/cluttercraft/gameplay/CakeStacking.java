package dev.cluttercraft.gameplay;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Tiered cakes: use a cake on top of a cake to stack it (instead of eating the one below). A cake
 * with another cake (or a candle cake) on top grows to a full block, so the stack reads as one tall
 * layered cake. Works for the plain cake and every flavoured cake.
 */
public final class CakeStacking {
	/** Added to every cake by {@code CakeBlockMixin}. */
	public static final BooleanProperty TALL = BooleanProperty.create("tall");

	private CakeStacking() {}

	public static boolean supportsTier(BlockState above) {
		return above.getBlock() instanceof CakeBlock || above.getBlock() instanceof CandleCakeBlock;
	}

	public static void init() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (!(stack.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof CakeBlock) || hit.getDirection() != Direction.UP
				|| !(level.getBlockState(hit.getBlockPos()).getBlock() instanceof CakeBlock) || player.isSpectator()) {
				return InteractionResult.PASS;
			}
			return item.useOn(new UseOnContext(player, hand, hit));
		});
	}
}
