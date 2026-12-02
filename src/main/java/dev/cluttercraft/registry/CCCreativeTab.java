package dev.cluttercraft.registry;

import dev.cluttercraft.ClutterCraft;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class CCCreativeTab {
	public static final CreativeModeTab CLUTTER_CRAFT = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ClutterCraft.id("clutter_craft"),
		FabricCreativeModeTab.builder()
			.title(Component.translatable("itemGroup.cluttercraft"))
			.icon(() -> new ItemStack(CCItems.CHEESE_BLOCK))
			.displayItems((parameters, output) -> {
				for (Item item : CCItems.CREATIVE_ORDER) {
					output.accept(item);
				}
			})
			.build());

	private CCCreativeTab() {}

	public static void init() {}
}
