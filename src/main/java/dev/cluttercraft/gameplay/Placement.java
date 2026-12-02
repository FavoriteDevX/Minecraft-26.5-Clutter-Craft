package dev.cluttercraft.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/** Places a block from an item that is not a block item (stews, pies, gunpowder...), like a block item would. */
final class Placement {
	private Placement() {}

	static InteractionResult place(Player player, Level level, InteractionHand hand, BlockHitResult hit, BlockState wanted) {
		ItemStack stack = player.getItemInHand(hand);
		BlockPlaceContext context = new BlockPlaceContext(player, hand, stack, hit);
		if (!context.canPlace()) {
			return InteractionResult.PASS;
		}
		BlockPos pos = context.getClickedPos();
		BlockState state = wanted.getBlock().getStateForPlacement(context);
		if (state == null) {
			return InteractionResult.PASS;
		}
		state = copyProperties(wanted, state);
		if (!state.canSurvive(level, pos) || !level.isUnobstructed(state, pos, net.minecraft.world.phys.shapes.CollisionContext.of(player))) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			level.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE);
			SoundType sound = state.getSoundType();
			level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
			level.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
			stack.consume(1, player);
		}
		return InteractionResult.SUCCESS;
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static BlockState copyProperties(BlockState from, BlockState to) {
		for (var property : from.getProperties()) {
			if (to.hasProperty(property) && !from.getValue(property).equals(from.getBlock().defaultBlockState().getValue(property))) {
				to = to.setValue((net.minecraft.world.level.block.state.properties.Property) property, (Comparable) from.getValue(property));
			}
		}
		return to;
	}
}
