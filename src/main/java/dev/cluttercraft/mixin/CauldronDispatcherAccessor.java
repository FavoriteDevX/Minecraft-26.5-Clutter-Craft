package dev.cluttercraft.mixin;

import java.util.Map;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The cauldron interaction tables can only be filled from inside their package in vanilla. */
@Mixin(CauldronInteraction.Dispatcher.class)
public interface CauldronDispatcherAccessor {
	@Accessor("items")
	Map<Item, CauldronInteraction> cluttercraft$items();
}
