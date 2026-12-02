package dev.cluttercraft.registry;

import dev.cluttercraft.ClutterCraft;
import dev.cluttercraft.fluid.SiftWaterFluid;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.MapColor;

/** Sift Water: the fluid, its flowing form and its block. The bucket is in {@link CCItems}. */
public final class CCFluids {
	public static final FlowingFluid SIFT_WATER = Registry.register(BuiltInRegistries.FLUID, ClutterCraft.id("sift_water"), new SiftWaterFluid.Source());
	public static final FlowingFluid FLOWING_SIFT_WATER = Registry.register(BuiltInRegistries.FLUID, ClutterCraft.id("flowing_sift_water"),
		new SiftWaterFluid.Flowing());
	public static final Block SIFT_WATER_BLOCK = CCBlocks.register("sift_water", p -> new LiquidBlock(SIFT_WATER, p),
		BlockBehaviour.Properties.ofLegacyCopy(Blocks.WATER).mapColor(MapColor.COLOR_CYAN));

	private CCFluids() {}

	public static void init() {}
}
