package dev.cluttercraft.gameplay;

import dev.cluttercraft.mixin.CauldronDispatcherAccessor;
import dev.cluttercraft.registry.CCBlocks;
import java.util.Map;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Cheese making: empty a Milk Bucket into a cauldron, wait 10 seconds (as long as a furnace takes
 * to smelt one item) and it sets into a Cheese Block. A bucket takes the milk back before it sets.
 */
public final class CheeseMaking {
	public static final CauldronInteraction.Dispatcher MILK_CAULDRON_INTERACTIONS = new CauldronInteraction.Dispatcher();
	public static final CauldronInteraction.Dispatcher CHEESE_CAULDRON_INTERACTIONS = new CauldronInteraction.Dispatcher();

	private CheeseMaking() {}

	private static Map<Item, CauldronInteraction> items(CauldronInteraction.Dispatcher dispatcher) {
		return ((CauldronDispatcherAccessor) dispatcher).cluttercraft$items();
	}

	public static void init() {
		items(CauldronInteractions.EMPTY).put(Items.MILK_BUCKET, (state, level, pos, player, hand, stack) ->
			CauldronInteractions.emptyBucket(level, pos, player, hand, stack, CCBlocks.MILK_CAULDRON.defaultBlockState(), SoundEvents.BUCKET_EMPTY));
		items(MILK_CAULDRON_INTERACTIONS).put(Items.BUCKET, (state, level, pos, player, hand, stack) ->
			CauldronInteractions.fillBucket(state, level, pos, player, hand, stack, new ItemStack(Items.MILK_BUCKET), s -> true, SoundEvents.BUCKET_FILL));
	}
}
