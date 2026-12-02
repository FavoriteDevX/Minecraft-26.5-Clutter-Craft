package dev.cluttercraft.block;

import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Sleeping Bag: a portable bed. Sleeping in it skips the night exactly like a bed, but it NEVER
 * sets the respawn point, it never explodes (in the Nether or the End it just says you can't sleep),
 * and sneak + use with an empty hand rolls it back up into your inventory.
 */
public class SleepingBagBlock extends AbstractBedBlock {
	private static final VoxelShape BAG = Block.column(16.0, 0.0, 3.0);
	private static final Map<Direction, VoxelShape> SHAPES = Util.make(() -> Shapes.rotateHorizontal(BAG));
	private final DyeColor color;

	public SleepingBagBlock(DyeColor color, BlockBehaviour.Properties properties) {
		super(properties);
		this.color = color;
	}

	public DyeColor color() {
		return this.color;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES.get(getConnectedDirection(state).getOpposite());
	}

	@Override
	protected EnvironmentAttribute<BedRule> getBedEnvironmentAttribute() {
		return EnvironmentAttributes.BED_RULE;
	}

	/** The world's bed rule, minus the respawn point and minus any explosion. */
	@Override
	public BedRule getBedRule(Level level, BlockPos pos) {
		BedRule world = super.getBedRule(level, pos);
		BedRule.Rule canSleep = world.destroyOnUse() ? BedRule.Rule.NEVER : world.canSleep();
		Optional<Component> message = world.errorMessage().isPresent() ? world.errorMessage()
			: Optional.of(Component.translatable("message.cluttercraft.sleeping_bag.cannot_sleep_here"));
		return new BedRule(canSleep, BedRule.Rule.NEVER, false, false, message);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (player.isSecondaryUseActive() && !state.getValue(OCCUPIED)) {
			if (!level.isClientSide()) {
				BlockPos other = pos.relative(getConnectedDirection(state));
				if (level.getBlockState(other).is(this)) {
					level.setBlock(other, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
				}
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
				ItemStack bag = new ItemStack(this.asItem());
				dev.cluttercraft.gameplay.Gifts.give(player, bag);
				level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1.0F, 1.2F);
				level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
			}
			return InteractionResult.SUCCESS;
		}
		if (!level.isClientSide() && getBedRule(level, pos).canSleep() == BedRule.Rule.NEVER) {
			player.sendOverlayMessage(Component.translatable("message.cluttercraft.sleeping_bag.cannot_sleep_here"));
			return InteractionResult.SUCCESS_SERVER;
		}
		return super.useWithoutItem(state, level, pos, player, hitResult);
	}

	@Override
	protected InteractionResult destroyOnUse(BlockState state, Level level, BlockPos pos, Player player) {
		return InteractionResult.SUCCESS_SERVER;
	}

	@Override
	protected void destroyOnLeave(Level level, BlockPos pos) {
	}

	public static boolean isHead(BlockState state) {
		return state.getValue(PART) == BedPart.HEAD;
	}
}
