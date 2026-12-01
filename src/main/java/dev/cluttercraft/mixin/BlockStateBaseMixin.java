package dev.cluttercraft.mixin;

import dev.cluttercraft.gameplay.CoopMining;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Co-op mining: the mining speed is multiplied by the number of players cracking the same block. */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
	@Inject(method = "getDestroyProgress", at = @At("RETURN"), cancellable = true)
	private void cluttercraft$coopMining(Player player, BlockGetter level, BlockPos pos, CallbackInfoReturnable<Float> cir) {
		float progress = cir.getReturnValueF();
		if (progress > 0.0F && progress < 1.0F) {
			float multiplier = CoopMining.speedMultiplier(player, pos);
			if (multiplier != 1.0F) {
				cir.setReturnValue(progress * multiplier);
			}
		}
	}
}
