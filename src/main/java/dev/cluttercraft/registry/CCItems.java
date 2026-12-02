package dev.cluttercraft.registry;

import dev.cluttercraft.ClutterCraft;
import dev.cluttercraft.item.RedstoneGuideItem;
import dev.cluttercraft.item.SketchbookItem;
import dev.cluttercraft.item.SplashMilkItem;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;

/** Every new item (block items included), in creative tab order. */
public final class CCItems {
	public static final List<Item> CREATIVE_ORDER = new ArrayList<>();

	/**
	 * Emerald: diamond-level mining, a bit less durable than diamond, very fast, and the highest
	 * enchantability of any tool material, so emeralds finally have a use outside trading.
	 */
	public static final ToolMaterial EMERALD = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1200, 8.5F, 3.0F, 24,
		CCTags.Items.EMERALD_TOOL_MATERIALS);

	// ---------------------------------------------------------------- food and cheese
	public static final Item CHEESE_BLOCK = block(CCBlocks.CHEESE_BLOCK);
	public static final Item CHEESE_SLICE = register("cheese_slice", Item::new,
		new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.6F).build()));
	public static final Item CHOCOLATE_CAKE = cake(CCBlocks.CHOCOLATE_CAKE);
	public static final Item CARROT_CAKE = cake(CCBlocks.CARROT_CAKE);
	public static final Item SWEET_BERRY_CAKE = cake(CCBlocks.SWEET_BERRY_CAKE);
	public static final Item GLOW_BERRY_CAKE = cake(CCBlocks.GLOW_BERRY_CAKE);
	public static final Item HONEY_CAKE = cake(CCBlocks.HONEY_CAKE);
	public static final Item CHEESECAKE = cake(CCBlocks.CHEESECAKE);
	public static final Item SPLASH_POTION_OF_MILK = register("splash_potion_of_milk", SplashMilkItem::new, new Item.Properties().stacksTo(16));
	public static final Item MILK_ARROW = register("milk_arrow", dev.cluttercraft.item.MilkArrowItem::new, new Item.Properties());

	// ---------------------------------------------------------------- emerald gear
	public static final Item EMERALD_SWORD = register("emerald_sword", Item::new, new Item.Properties().sword(EMERALD, 3.0F, -2.4F));
	public static final Item EMERALD_SHOVEL = register("emerald_shovel", Item::new, new Item.Properties().shovel(EMERALD, 1.5F, -3.0F));
	public static final Item EMERALD_PICKAXE = register("emerald_pickaxe", Item::new, new Item.Properties().pickaxe(EMERALD, 1.0F, -2.8F));
	public static final Item EMERALD_AXE = register("emerald_axe", Item::new, new Item.Properties().axe(EMERALD, 5.0F, -3.0F));
	public static final Item EMERALD_HOE = register("emerald_hoe", Item::new, new Item.Properties().hoe(EMERALD, -3.0F, 0.0F));
	public static final Item EMERALD_SPEAR = register("emerald_spear", Item::new,
		new Item.Properties().spear(EMERALD, 1.0F, 1.0F, 0.55F, 2.75F, 10.5F, 6.6F, 5.1F, 10.6F, 4.6F));

	// ---------------------------------------------------------------- comfort
	public static final List<Item> SLEEPING_BAGS = new ArrayList<>();
	public static final List<Item> FORT_BLANKETS = new ArrayList<>();

	static {
		CCBlocks.SLEEPING_BAGS.values().forEach(b -> SLEEPING_BAGS.add(block(b, (block, p) -> new BlockItem(block, p.stacksTo(1)))));
		CCBlocks.FORT_BLANKETS.values().forEach(b -> FORT_BLANKETS.add(block(b)));
	}

	// ---------------------------------------------------------------- tools and gadgets
	public static final Item SIFTER = block(CCBlocks.SIFTER);
	public static final Item SIFT_WATER_BUCKET = register("sift_water_bucket", p -> new net.minecraft.world.item.BucketItem(CCFluids.SIFT_WATER, p),
		new Item.Properties().craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1));
	public static final Item REDSTONE_GUIDE = register("redstone_guide", RedstoneGuideItem::new, new Item.Properties().stacksTo(1));
	public static final Item SKETCHBOOK = register("sketchbook", SketchbookItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));

	// ---------------------------------------------------------------- carved pumpkin faces
	public static final List<Item> PUMPKIN_FACES = new ArrayList<>();

	static {
		CCBlocks.CARVED_FACES.values().forEach(b -> PUMPKIN_FACES.add(block(b)));
		CCBlocks.LANTERN_FACES.values().forEach(b -> PUMPKIN_FACES.add(block(b)));
	}

	private CCItems() {}

	private static Item cake(Block block) {
		return block(block, (b, p) -> new BlockItem(b, p.stacksTo(1)));
	}

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ClutterCraft.id(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
		CREATIVE_ORDER.add(item);
		return item;
	}

	private static Item block(Block block) {
		return block(block, BlockItem::new);
	}

	private static Item block(Block block, BiFunction<Block, Item.Properties, Item> factory) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BuiltInRegistries.BLOCK.getKey(block));
		Item item = factory.apply(block, new Item.Properties().useBlockDescriptionPrefix().setId(key));
		if (item instanceof BlockItem blockItem) {
			blockItem.registerBlocks(Item.BY_BLOCK, item);
		}
		Registry.register(BuiltInRegistries.ITEM, key, item);
		CREATIVE_ORDER.add(item);
		return item;
	}

	public static void init() {}
}
