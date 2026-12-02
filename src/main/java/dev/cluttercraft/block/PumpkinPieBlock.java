package dev.cluttercraft.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A whole Pumpkin Pie set down on a table: four slices of 2 food each (8 in total, same as the item). */
public class PumpkinPieBlock extends Block {
	public static final IntegerProperty SLICES_EATEN = IntegerProperty.create("slices_eaten", 0, 3);
	private static final VoxelShape[] SHAPES = new VoxelShape[4];

	static {
		VoxelShape nw = Block.box(1, 0, 1, 8, 3, 8);
		VoxelShape ne = Block.box(8, 0, 1, 15, 3, 8);
		VoxelShape se = Block.box(8, 0, 8, 15, 3, 15);
		VoxelShape sw = Block.box(1, 0, 8, 8, 3, 15);
		SHAPES[0] = Shapes.or(nw, ne, se, sw);
		SHAPES[1] = Shapes.or(ne, se, sw);
		SHAPES[2] = Shapes.or(se, sw);
		SHAPES[3] = sw;
	}

	public PumpkinPieBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(SLICES_EATEN, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SLICES_EATEN);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(SLICES_EATEN)];
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return !level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty();
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
		BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
		return direction == Direction.DOWN && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState()
			: super.updateShape(state, level, ticks, pos, direction, neighbourPos, neighbourState, random);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!player.canEat(false)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			player.getFoodData().eat(2, 0.3F);
			player.awardStat(Stats.ITEM_USED.get(Items.PUMPKIN_PIE));
			int eaten = state.getValue(SLICES_EATEN);
			if (eaten < 3) {
				level.setBlockAndUpdate(pos, state.setValue(SLICES_EATEN, eaten + 1));
			} else {
				level.removeBlock(pos, false);
				level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
			}
			level.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
			level.gameEvent(player, GameEvent.EAT, pos);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return new ItemStack(Items.PUMPKIN_PIE);
	}
}
