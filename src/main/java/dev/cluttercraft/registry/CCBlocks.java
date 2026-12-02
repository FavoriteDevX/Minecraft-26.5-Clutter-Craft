package dev.cluttercraft.registry;

import dev.cluttercraft.ClutterCraft;
import dev.cluttercraft.block.CheeseCauldronBlock;
import dev.cluttercraft.block.FlavoredCakeBlock;
import dev.cluttercraft.block.FortBlanketBlock;
import dev.cluttercraft.block.GunpowderTrailBlock;
import dev.cluttercraft.block.MilkCauldronBlock;
import dev.cluttercraft.block.PlacedStewBlock;
import dev.cluttercraft.block.PumpkinPieBlock;
import dev.cluttercraft.block.SheetedBedBlock;
import dev.cluttercraft.block.SifterBlock;
import dev.cluttercraft.block.SleepingBagBlock;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Every new block. */
public final class CCBlocks {
	// ---------------------------------------------------------------- cheese
	public static final Block CHEESE_BLOCK = register("cheese_block", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.6F).sound(SoundType.MOSS));
	public static final Block MILK_CAULDRON = register("milk_cauldron", MilkCauldronBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CAULDRON));
	public static final Block CHEESE_CAULDRON = register("cheese_cauldron", CheeseCauldronBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.CAULDRON));

	// ---------------------------------------------------------------- food set down on a table
	public static final Block PLACED_MUSHROOM_STEW = stew("mushroom_stew", net.minecraft.world.item.Items.MUSHROOM_STEW);
	public static final Block PLACED_BEETROOT_SOUP = stew("beetroot_soup", net.minecraft.world.item.Items.BEETROOT_SOUP);
	public static final Block PLACED_RABBIT_STEW = stew("rabbit_stew", net.minecraft.world.item.Items.RABBIT_STEW);
	public static final Block PLACED_PUMPKIN_PIE = register("placed_pumpkin_pie", PumpkinPieBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).forceSolidOn().strength(0.5F).sound(SoundType.WOOL)
			.pushReaction(PushReaction.POPPED).noOcclusion());

	// ---------------------------------------------------------------- flavoured cakes (order = creative tab order)
	public static final Map<String, Block> CAKES = new LinkedHashMap<>();
	public static final Block CHOCOLATE_CAKE = cake("chocolate", 0, 0.0F, p -> effect(p, MobEffects.SPEED, 20 * 15, 0));
	public static final Block CARROT_CAKE = cake("carrot", 0, 0.0F, p -> effect(p, MobEffects.NIGHT_VISION, 20 * 20, 0));
	public static final Block SWEET_BERRY_CAKE = cake("sweet_berry", 0, 0.0F, p -> effect(p, MobEffects.REGENERATION, 20 * 5, 0));
	public static final Block GLOW_BERRY_CAKE = cake("glow_berry", 0, 0.0F, p -> effect(p, MobEffects.GLOWING, 20 * 15, 0));
	public static final Block HONEY_CAKE = cake("honey", 0, 0.0F, p -> {
		p.removeEffect(MobEffects.POISON);
		effect(p, MobEffects.ABSORPTION, 20 * 20, 0);
	});
	public static final Block CHEESECAKE = cake("cheese", 2, 0.4F, p -> {});

	// ---------------------------------------------------------------- sleeping bags, bed sheets, fort blankets
	public static final Map<DyeColor, Block> SLEEPING_BAGS = new EnumMap<>(DyeColor.class);
	public static final Map<DyeColor, Block> FORT_BLANKETS = new EnumMap<>(DyeColor.class);

	static {
		for (DyeColor color : DyeColor.values()) {
			SLEEPING_BAGS.put(color, register(color.getSerializedName() + "_sleeping_bag", p -> new SleepingBagBlock(color, p),
				BlockBehaviour.Properties.of().mapColor(color.getMapColor()).sound(SoundType.WOOL).strength(0.2F).noOcclusion()
					.ignitedByLava().pushReaction(PushReaction.POPPED)));
		}
		for (DyeColor color : DyeColor.values()) {
			FORT_BLANKETS.put(color, register(color.getSerializedName() + "_fort_blanket", p -> new FortBlanketBlock(color, p),
				BlockBehaviour.Properties.of().mapColor(color.getMapColor()).sound(SoundType.WOOL).strength(0.1F).noOcclusion()
					.ignitedByLava().pushReaction(PushReaction.POPPED)));
		}
	}

	public static final Block SHEETED_BED = register("sheeted_bed", SheetedBedBlock::new, BlockBehaviour.Properties.ofLegacyCopy(Blocks.BED.pick(DyeColor.WHITE))
		.sound(SoundType.WOOD).strength(0.2F).noOcclusion().ignitedByLava().pushReaction(PushReaction.POPPED));

	// ---------------------------------------------------------------- redstone-ish and tools
	public static final Block GUNPOWDER_TRAIL = register("gunpowder_trail", GunpowderTrailBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).noCollision().instabreak().sound(SoundType.SAND)
			.pushReaction(PushReaction.POPPED).lightLevel(s -> s.getValue(GunpowderTrailBlock.LIT) ? 12 : 0));
	public static final Block SIFTER = register("sifter", SifterBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
			.strength(3.0F, 6.0F).sound(SoundType.COPPER));

	public static final Block MIXED_SLAB = register("mixed_slab", dev.cluttercraft.block.MixedSlabBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F)
			.sound(SoundType.STONE).noOcclusion().noLootTable());

	// ---------------------------------------------------------------- carved pumpkin faces (cycled with shears)
	public static final List<String> PUMPKIN_FACES = List.of("grin", "creeper", "spooky", "happy", "fangs", "surprised", "sleepy");
	public static final Map<String, Block> CARVED_FACES = new LinkedHashMap<>();
	public static final Map<String, Block> LANTERN_FACES = new LinkedHashMap<>();

	static {
		for (String face : PUMPKIN_FACES) {
			CARVED_FACES.put(face, register(face + "_carved_pumpkin", CarvedPumpkinBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.CARVED_PUMPKIN)));
		}
		for (String face : PUMPKIN_FACES) {
			LANTERN_FACES.put(face, register(face + "_jack_o_lantern", CarvedPumpkinBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.JACK_O_LANTERN)));
		}
	}

	private CCBlocks() {}

	private static Block stew(String food, net.minecraft.world.item.Item item) {
		return register("placed_" + food, p -> new PlacedStewBlock(item, p),
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.3F).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.POPPED));
	}

	private static Block cake(String flavor, int extraNutrition, float extraSaturation, Consumer<Player> bonus) {
		BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofLegacyCopy(Blocks.CAKE);
		if (flavor.equals("glow_berry")) {
			properties = properties.lightLevel(s -> 10);
		}
		Block block = register(flavor.equals("cheese") ? "cheesecake" : flavor + "_cake",
			p -> new FlavoredCakeBlock(extraNutrition, extraSaturation, bonus, p), properties);
		CAKES.put(flavor, block);
		return block;
	}

	private static void effect(Player player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int ticks, int amplifier) {
		player.addEffect(new MobEffectInstance(effect, ticks, amplifier));
	}

	public static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, ClutterCraft.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	/** The vanilla item a placed food block comes from (and gives back). */
	public static net.minecraft.world.item.Item foodOf(Block block) {
		return block == PLACED_PUMPKIN_PIE ? Items.PUMPKIN_PIE : block instanceof PlacedStewBlock stew ? stew.food() : Items.AIR;
	}

	public static void init() {}
}
