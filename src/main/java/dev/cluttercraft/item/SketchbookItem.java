package dev.cluttercraft.item;

import java.util.function.BiConsumer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Sketchbook: use it to open the pixel paint screen (client side, see the client entry point). */
public class SketchbookItem extends Item {
	/** Set by the client entry point; a no-op on dedicated servers. */
	public static BiConsumer<ItemStack, InteractionHand> openScreen = (stack, hand) -> {};

	public SketchbookItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide()) {
			openScreen.accept(player.getItemInHand(hand), hand);
		}
		return InteractionResult.SUCCESS;
	}
}
