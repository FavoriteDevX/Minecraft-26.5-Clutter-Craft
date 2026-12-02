package dev.cluttercraft.block;

import dev.cluttercraft.registry.CCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Two different slabs sharing one block space (for example oak below and stone above). The two
 * slab states live in a {@link MixedSlabBlockEntity} and are drawn by its renderer; breaking the
 * block removes only the half you are looking at (see {@link dev.cluttercraft.gameplay.MixedSlabs}).
 */
public class MixedSlabBlock extends Block implements EntityBlock {
	public MixedSlabBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MixedSlabBlockEntity(pos, state);
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return level.getBlockEntity(pos, CCBlockEntities.MIXED_SLAB).map(slab -> new ItemStack(slab.top().getBlock())).orElse(ItemStack.EMPTY);
	}
}
