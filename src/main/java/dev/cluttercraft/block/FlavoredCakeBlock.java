package dev.cluttercraft.block;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A cake whose flavour depends on the extra ingredient in its recipe. Every slice feeds like a
 * vanilla cake slice and then applies the flavour's bonus (see {@link dev.cluttercraft.registry.CCBlocks#CAKES}).
 * Candles are not accepted: the candle cake belongs to the plain cake.
 */
public class FlavoredCakeBlock extends CakeBlock {
	private final int extraNutrition;
	private final float extraSaturation;
	private final Consumer<Player> bonus;

	public FlavoredCakeBlock(int extraNutrition, float extraSaturation, Consumer<Player> bonus, BlockBehaviour.Properties properties) {
		super(properties);
		this.extraNutrition = extraNutrition;
		this.extraSaturation = extraSaturation;
		this.bonus = bonus;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
		BlockHitResult hitResult) {
		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		boolean couldEat = player.canEat(false);
		InteractionResult result = super.useWithoutItem(state, level, pos, player, hitResult);
		if (couldEat && result.consumesAction() && !level.isClientSide()) {
			applyBonus(player);
		}
		return result;
	}

	public void applyBonus(Player player) {
		if (this.extraNutrition > 0 || this.extraSaturation > 0) {
			player.getFoodData().eat(this.extraNutrition, this.extraSaturation);
		}
		this.bonus.accept(player);
	}
}
