package dev.cluttercraft.block;

import dev.cluttercraft.registry.CCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.Nullable;

/**
 * A normal bed (same colour, same sleeping rules, same respawn point) with a banner spread over it
 * as a bed sheet. The sheet lives in a {@link SheetedBedBlockEntity} on both halves; shears take it
 * back off and the bed turns into the plain vanilla bed again.
 */
public class SheetedBedBlock extends BedBlock implements EntityBlock {
	public static final EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class);

	public SheetedBedBlock(BlockBehaviour.Properties properties) {
		super(DyeColor.WHITE, properties);
		this.registerDefaultState(this.defaultBlockState().setValue(COLOR, DyeColor.WHITE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(COLOR);
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new SheetedBedBlockEntity(pos, state);
	}

	/** The vanilla bed of the given colour (what this sheeted bed turns back into). */
	public static Block plainBed(DyeColor color) {
		return net.minecraft.world.level.block.Blocks.BED.pick(color);
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return new ItemStack(plainBed(state.getValue(COLOR)));
	}

	public static @Nullable SheetedBedBlockEntity sheet(BlockGetter level, BlockPos pos) {
		return level.getBlockEntity(pos, CCBlockEntities.SHEETED_BED).orElse(null);
	}
}
