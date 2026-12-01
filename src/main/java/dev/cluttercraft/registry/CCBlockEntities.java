package dev.cluttercraft.registry;

import dev.cluttercraft.ClutterCraft;
import dev.cluttercraft.block.SheetedBedBlockEntity;
import dev.cluttercraft.block.SifterBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class CCBlockEntities {
	public static final BlockEntityType<SheetedBedBlockEntity> SHEETED_BED = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
		ClutterCraft.id("sheeted_bed"), FabricBlockEntityTypeBuilder.create(SheetedBedBlockEntity::new, CCBlocks.SHEETED_BED).build());
	public static final BlockEntityType<SifterBlockEntity> SIFTER = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
		ClutterCraft.id("sifter"), FabricBlockEntityTypeBuilder.create(SifterBlockEntity::new, CCBlocks.SIFTER).build());

	public static final BlockEntityType<dev.cluttercraft.block.MixedSlabBlockEntity> MIXED_SLAB = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
		ClutterCraft.id("mixed_slab"), FabricBlockEntityTypeBuilder.create(dev.cluttercraft.block.MixedSlabBlockEntity::new, CCBlocks.MIXED_SLAB).build());

	private CCBlockEntities() {}

	public static void init() {}
}
