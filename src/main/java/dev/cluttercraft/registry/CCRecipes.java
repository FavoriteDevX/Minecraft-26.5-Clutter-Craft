package dev.cluttercraft.registry;

import dev.cluttercraft.ClutterCraft;
import dev.cluttercraft.item.WeaponFusingRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class CCRecipes {
	static {
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, ClutterCraft.id("weapon_fusing"), WeaponFusingRecipe.SERIALIZER);
	}

	private CCRecipes() {}

	public static void init() {}
}
