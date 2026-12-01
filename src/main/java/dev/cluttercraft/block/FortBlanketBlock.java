package dev.cluttercraft.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Fort Blanket: a thin sheet that stays up in the air as a roof for cushion forts. Like scaffolding,
 * it only needs support near one edge: a block or a cushion right under it (distance 0), or another
 * supported blanket next to it. More than {@link #MAX_SPAN} blankets away from any support, it falls.
 */
public class FortBlanketBlock extends Block {
	public static final int MAX_SPAN = 6;
	public static final IntegerProperty SPAN = IntegerProperty.create("span", 0, MAX_SPAN + 1);
	private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 1.0);
	private final DyeColor color;

	public FortBlanketBlock(DyeColor color, BlockBehaviour.Properties properties) {
		super(properties);
		this.color = color;
		this.registerDefaultState(this.stateDefinition.any().setValue(SPAN, 0));
	}

	public DyeColor color() {
		return this.color;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SPAN);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		int span = span(context.getLevel(), context.getClickedPos());
		return span > MAX_SPAN ? null : this.defaultBlockState().setValue(SPAN, span);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return span(level, pos) <= MAX_SPAN;
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		level.scheduleTick(pos, this, 1);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
		BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
		ticks.scheduleTick(pos, this, 1);
		return state;
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int span = span(level, pos);
		if (span > MAX_SPAN) {
			level.destroyBlock(pos, true);
			return;
		}
		if (span != state.getValue(SPAN)) {
			level.setBlock(pos, state.setValue(SPAN, span), Block.UPDATE_ALL);
		}
		if (span == 0 && !hasBlockBelow(level, pos)) {
			// held up by cushions only: cushions are entities, so check again now and then
			level.scheduleTick(pos, this, 40);
		}
	}

	/** 0 = held directly; n = n blankets away from something that holds it; MAX_SPAN + 1 = unsupported. */
	public static int span(LevelReader level, BlockPos pos) {
		if (hasBlockBelow(level, pos) || hasCushionBelow(level, pos)) {
			return 0;
		}
		int best = MAX_SPAN + 1;
		for (Direction direction : Direction.Plane.HORIZONTAL) {
			BlockState neighbour = level.getBlockState(pos.relative(direction));
			if (neighbour.getBlock() instanceof FortBlanketBlock) {
				best = Math.min(best, neighbour.getValue(SPAN) + 1);
			}
		}
		return best;
	}

	private static boolean hasBlockBelow(LevelReader level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		return !below.isAir() && !(below.getBlock() instanceof FortBlanketBlock) && !below.getCollisionShape(level, pos.below()).isEmpty();
	}

	private static boolean hasCushionBelow(LevelReader level, BlockPos pos) {
		if (!(level instanceof Level world)) {
			return false;
		}
		AABB under = new AABB(pos.getX() + 0.05, pos.getY() - 0.35, pos.getZ() + 0.05, pos.getX() + 0.95, pos.getY() + 0.05, pos.getZ() + 0.95);
		List<Cushion> cushions = world.getEntitiesOfClass(Cushion.class, under);
		return !cushions.isEmpty();
	}
}
