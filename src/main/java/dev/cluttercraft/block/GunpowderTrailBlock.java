package dev.cluttercraft.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Gunpowder Trail: gunpowder poured on the ground like redstone dust. It links up with neighbouring
 * trails (also one block up or down a step) and with TNT. Light it with flint and steel, a fire charge,
 * fire, lava, a burning arrow or a redstone signal and the flame runs along the trail, one block every
 * {@link #BURN_TICKS} ticks, priming every TNT it reaches.
 */
public class GunpowderTrailBlock extends Block {
	public static final int BURN_TICKS = 3;
	public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
	public static final BooleanProperty EAST = BlockStateProperties.EAST;
	public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
	public static final BooleanProperty WEST = BlockStateProperties.WEST;
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	public static final Map<Direction, BooleanProperty> SIDES = Map.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH,
		Direction.WEST, WEST);
	private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 1.0);

	public GunpowderTrailBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false)
			.setValue(WEST, false).setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST, LIT);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		return connect(context.getLevel(), context.getClickedPos(), this.defaultBlockState());
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockPos below = pos.below();
		return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
		BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
		if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		if (!state.getValue(LIT) && (neighbourState.is(BlockTags.FIRE) || neighbourState.is(Blocks.LAVA)
			|| neighbourState.getBlock() instanceof GunpowderTrailBlock && neighbourState.getValue(LIT))) {
			ticks.scheduleTick(pos, this, BURN_TICKS);
			return connect(level, pos, state).setValue(LIT, true);
		}
		return connect(level, pos, state);
	}

	/** Works out which sides link to another trail (same level or one step up/down) or to TNT. */
	public static BlockState connect(BlockGetter level, BlockPos pos, BlockState state) {
		for (Map.Entry<Direction, BooleanProperty> side : SIDES.entrySet()) {
			state = state.setValue(side.getValue(), !neighbours(level, pos, side.getKey()).isEmpty());
		}
		return state;
	}

	/** Trails and TNT reachable from {@code pos} through one side. */
	public static List<BlockPos> neighbours(BlockGetter level, BlockPos pos, Direction side) {
		List<BlockPos> found = new ArrayList<>(2);
		BlockPos next = pos.relative(side);
		BlockState nextState = level.getBlockState(next);
		if (nextState.getBlock() instanceof GunpowderTrailBlock || nextState.getBlock() instanceof TntBlock) {
			found.add(next);
		} else if (!nextState.isSolid() && level.getBlockState(next.below()).getBlock() instanceof GunpowderTrailBlock) {
			found.add(next.below());
		} else if (nextState.isSolid() && !level.getBlockState(pos.above()).isSolid()
			&& level.getBlockState(next.above()).getBlock() instanceof GunpowderTrailBlock) {
			found.add(next.above());
		}
		return found;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
		BlockHitResult hitResult) {
		if (!itemStack.is(Items.FLINT_AND_STEEL) && !itemStack.is(Items.FIRE_CHARGE)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!state.getValue(LIT)) {
			ignite(level, pos, state);
			if (itemStack.is(Items.FLINT_AND_STEEL)) {
				level.playSound(player, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
				itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			} else {
				level.playSound(player, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
				itemStack.consume(1, player);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
		if (!level.isClientSide() && !state.getValue(LIT) && level.hasNeighborSignal(pos)) {
			ignite(level, pos, state);
		}
	}

	@Override
	protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
		if (level instanceof ServerLevel && projectile.isOnFire() && !state.getValue(LIT)) {
			ignite(level, hit.getBlockPos(), state);
		}
	}

	public static void ignite(Level level, BlockPos pos, BlockState state) {
		if (level.isClientSide()) {
			return;
		}
		level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
		level.scheduleTick(pos, state.getBlock(), BURN_TICKS);
		level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) {
			return;
		}
		level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 6, 0.2, 0.02, 0.2, 0.01);
		level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, 4, 0.15, 0.05, 0.15, 0.02);
		level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25F, 1.6F + random.nextFloat() * 0.3F);

		List<BlockPos> next = new ArrayList<>();
		for (Direction side : Direction.Plane.HORIZONTAL) {
			next.addAll(neighbours(level, pos, side));
		}
		next.add(pos.below());
		next.add(pos.above());
		level.removeBlock(pos, false);
		for (BlockPos target : next) {
			BlockState targetState = level.getBlockState(target);
			if (targetState.getBlock() instanceof GunpowderTrailBlock && !targetState.getValue(LIT)) {
				ignite(level, target, targetState);
			} else if (targetState.getBlock() instanceof TntBlock) {
				if (TntBlock.prime(level, target)) {
					level.removeBlock(target, false);
				}
			}
		}
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (state.getValue(LIT)) {
			level.addParticle(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 0.0, 0.03, 0.0);
			level.addParticle(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
		}
	}
}
