package dev.cluttercraft.block;

import dev.cluttercraft.gameplay.CheeseMaking;
import dev.cluttercraft.registry.CCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/** The milk has set: use the cauldron to take out a Cheese Block. */
public class CheeseCauldronBlock extends AbstractCauldronBlock {
	public CheeseCauldronBlock(BlockBehaviour.Properties properties) {
		super(properties, CheeseMaking.CHEESE_CAULDRON_INTERACTIONS);
	}

	@Override
	public boolean isFull(BlockState state) {
		return true;
	}

	@Override
	protected double getContentHeight(BlockState state) {
		return 0.9375;
	}

	@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
		return 3;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		return takeCheese(level, pos, player);
	}

	public static InteractionResult takeCheese(Level level, BlockPos pos, Player player) {
		if (!level.isClientSide()) {
			ItemStack cheese = new ItemStack(CCItems.CHEESE_BLOCK);
			dev.cluttercraft.gameplay.Gifts.give(player, cheese);
			level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
			level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 1.0F);
			level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		}
		return InteractionResult.SUCCESS;
	}
}
