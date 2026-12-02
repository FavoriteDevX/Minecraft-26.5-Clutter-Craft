package dev.cluttercraft.mixin;

import dev.cluttercraft.gameplay.CakeStacking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tiered cakes: every cake gets a "tall" state, used when another cake sits on top of it. */
@Mixin(CakeBlock.class)
public abstract class CakeBlockMixin extends Block {
	@org.spongepowered.asm.mixin.Unique
	private static final VoxelShape[] TALL_SHAPES = new VoxelShape[7];

	static {
		for (int bites = 0; bites < 7; bites++) {
			TALL_SHAPES[bites] = Block.box(1 + bites * 2, 0, 1, 15, 16, 15);
		}
	}

	protected CakeBlockMixin(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void cluttercraft$notTall(BlockBehaviour.Properties properties, CallbackInfo ci) {
		this.registerDefaultState(this.defaultBlockState().setValue(CakeStacking.TALL, false));
	}

	@Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
	private void cluttercraft$addTall(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
		builder.add(CakeStacking.TALL);
	}

	@Inject(method = "updateShape", at = @At("RETURN"), cancellable = true)
	private void cluttercraft$tier(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
		BlockPos neighbourPos, BlockState neighbourState, RandomSource random, CallbackInfoReturnable<BlockState> cir) {
		BlockState result = cir.getReturnValue();
		if (direction == Direction.UP && result.hasProperty(CakeStacking.TALL)) {
			cir.setReturnValue(result.setValue(CakeStacking.TALL, CakeStacking.supportsTier(neighbourState)));
		}
	}

	@Inject(method = "getShape", at = @At("RETURN"), cancellable = true)
	private void cluttercraft$tallShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
		if (state.hasProperty(CakeStacking.TALL) && state.getValue(CakeStacking.TALL)) {
			cir.setReturnValue(TALL_SHAPES[state.getValue(CakeBlock.BITES)]);
		}
	}
}
