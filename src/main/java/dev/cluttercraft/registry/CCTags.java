package dev.cluttercraft.registry;

import dev.cluttercraft.ClutterCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class CCTags {
	public static final class Items {
		/** Weapons a crossbow can load from the off hand and shoot (tridents, spears, swords, axes, maces...). */
		public static final TagKey<Item> CROSSBOW_WEAPON_AMMO = TagKey.create(Registries.ITEM, ClutterCraft.id("crossbow_weapon_ammo"));
		/** Weapons that accept a fused mineral. */
		public static final TagKey<Item> FUSABLE_WEAPONS = TagKey.create(Registries.ITEM, ClutterCraft.id("fusable_weapons"));
		public static final TagKey<Item> EMERALD_TOOL_MATERIALS = TagKey.create(Registries.ITEM, ClutterCraft.id("emerald_tool_materials"));
		/** Blocks the Sifter accepts. */
		public static final TagKey<Item> SIFTABLE = TagKey.create(Registries.ITEM, ClutterCraft.id("siftable"));
		/** The vanilla cushions (all 16 colours). */
		public static final TagKey<Item> CUSHIONS = TagKey.create(Registries.ITEM, net.minecraft.resources.Identifier.withDefaultNamespace("cushions"));

		private Items() {}
	}

	public static final class Blocks {
		/** Everything the Easy Redstone helper knows how to explain. */
		public static final TagKey<Block> REDSTONE_COMPONENTS = TagKey.create(Registries.BLOCK, ClutterCraft.id("redstone_components"));

		private Blocks() {}
	}

	private CCTags() {}
}
