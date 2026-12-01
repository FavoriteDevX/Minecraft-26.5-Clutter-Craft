package dev.cluttercraft.block;

import dev.cluttercraft.gameplay.CheeseMaking;
import dev.cluttercraft.registry.CCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * A cauldron full of milk. It curdles on its own: four stages of {@link #STAGE_TICKS} ticks,
 * 200 ticks in total (exactly the time a furnace takes to smelt one item), and then it becomes a
 * {@link CheeseCauldronBlock}.
 */
public class MilkCauldronBlock extends AbstractCauldronBlock {
	public static final int STAGE_TICKS = 50;
	public static final int TOTAL_TICKS = STAGE_TICKS * 4;
	public static final IntegerProperty CURDLE = IntegerProperty.create("curdle", 0, 3);

	public MilkCauldronBlock(BlockBehaviour.Properties properties) {
		super(properties, CheeseMaking.MILK_CAULDRON_INTERACTIONS);
		this.registerDefaultState(this.stateDefinition.any().setValue(CURDLE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CURDLE);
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
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, net.minecraft.core.Direction direction) {
		return 3;
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		if (!oldState.is(this)) {
			level.scheduleTick(pos, this, STAGE_TICKS);
		}
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int curdle = state.getValue(CURDLE);
		if (curdle < 3) {
			level.setBlockAndUpdate(pos, state.setValue(CURDLE, curdle + 1));
			level.scheduleTick(pos, this, STAGE_TICKS);
		} else {
			level.setBlockAndUpdate(pos, CCBlocks.CHEESE_CAULDRON.defaultBlockState());
			level.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
			level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 6, 0.3, 0.1, 0.3, 0.0);
			level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
		}
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(4) == 0) {
			level.addParticle(ParticleTypes.WHITE_SMOKE, pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY() + 0.95,
				pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0.0, 0.01, 0.0);
		}
	}
}
