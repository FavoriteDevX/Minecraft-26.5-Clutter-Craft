package dev.cluttercraft.block;

import dev.cluttercraft.registry.CCBlockEntities;
import dev.cluttercraft.registry.CCTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * Sifter: pour gravel, sand, dirt, mud or soul sand through the grate on top and it shakes out
 * small finds (flint, nuggets, seeds, quartz, sherds...) through the fan on the front. One block every
 * {@link SifterBlockEntity#SIFT_TICKS} ticks; hoppers can feed it from above and collect from below.
 */
public class SifterBlock extends HorizontalDirectionalBlock implements EntityBlock {
	public SifterBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new SifterBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide() || type != CCBlockEntities.SIFTER ? null
			: (lvl, pos, st, be) -> SifterBlockEntity.serverTick(lvl, pos, st, (SifterBlockEntity) be);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
		BlockHitResult hitResult) {
		if (!itemStack.is(CCTags.Items.SIFTABLE)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (level.getBlockEntity(pos) instanceof SifterBlockEntity sifter) {
			if (!level.isClientSide()) {
				int moved = sifter.insert(itemStack, player.hasInfiniteMaterials());
				if (moved == 0) {
					player.sendOverlayMessage(Component.translatable("message.cluttercraft.sifter.full"));
					return InteractionResult.FAIL;
				}
				level.playSound(null, pos, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.8F, 1.1F);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	/** Empty hand: give it a shake (sifts right away). Sneak + empty hand: take the input back. */
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (level.getBlockEntity(pos) instanceof SifterBlockEntity sifter) {
			if (!level.isClientSide()) {
				if (player.isSecondaryUseActive()) {
					ItemStack back = sifter.removeItemNoUpdate(0);
					dev.cluttercraft.gameplay.Gifts.give(player, back);
				} else if (!sifter.getItem(0).isEmpty()) {
					sifter.shake();
				}
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
		return level.getBlockEntity(pos) instanceof SifterBlockEntity sifter
			? Math.round(15.0F * sifter.getItem(0).getCount() / Math.max(1, sifter.getItem(0).getMaxStackSize())) : 0;
	}
}
