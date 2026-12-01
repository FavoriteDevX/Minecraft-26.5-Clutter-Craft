package dev.cluttercraft.registry;

import dev.cluttercraft.ClutterCraft;
import dev.cluttercraft.entity.ThrownMilkSplash;
import dev.cluttercraft.entity.ThrownWeapon;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class CCEntities {
	public static final EntityType<ThrownWeapon> THROWN_WEAPON = register("thrown_weapon",
		EntityType.Builder.<ThrownWeapon>of(ThrownWeapon::new, MobCategory.MISC).noLootTable().sized(0.5F, 0.5F).eyeHeight(0.13F)
			.clientTrackingRange(4).updateInterval(20));
	public static final EntityType<ThrownMilkSplash> MILK_SPLASH = register("splash_potion_of_milk",
		EntityType.Builder.<ThrownMilkSplash>of(ThrownMilkSplash::new, MobCategory.MISC).noLootTable().sized(0.25F, 0.25F)
			.clientTrackingRange(4).updateInterval(10));

	public static final EntityType<dev.cluttercraft.entity.MilkArrow> MILK_ARROW = register("milk_arrow",
		EntityType.Builder.<dev.cluttercraft.entity.MilkArrow>of(dev.cluttercraft.entity.MilkArrow::new, MobCategory.MISC).noLootTable()
			.sized(0.5F, 0.5F).eyeHeight(0.13F).clientTrackingRange(4).updateInterval(20));

	private CCEntities() {}

	private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, ClutterCraft.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {}
}
