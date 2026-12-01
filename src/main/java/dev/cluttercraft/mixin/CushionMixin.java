package dev.cluttercraft.mixin;

import dev.cluttercraft.gameplay.CushionForts;
import dev.cluttercraft.registry.CCTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cushion forts: cushions stack, rest on each other and are solid (see {@link CushionForts}). */
@Mixin(Cushion.class)
public abstract class CushionMixin extends BlockAttachedEntity {
	protected CushionMixin(EntityType<? extends BlockAttachedEntity> type, Level level) {
		super(type, level);
	}

	@Override
	public boolean canBeCollidedWith(@Nullable Entity other) {
		return true;
	}

	@Inject(method = "interact", at = @At("HEAD"), cancellable = true)
	private void cluttercraft$stack(Player player, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
		if (player.getItemInHand(hand).is(CCTags.Items.CUSHIONS) && !player.isSecondaryUseActive()) {
			CushionForts.stack((Cushion) (Object) this, player, hand);
			cir.setReturnValue(InteractionResult.SUCCESS);
		}
	}

	/** A cushion right under this one counts as something to rest on. */
	@Inject(method = "hasAnchorBelow", at = @At("RETURN"), cancellable = true)
	private static void cluttercraft$restOnCushion(Level level, AABB box, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ()) {
			AABB below = new AABB(box.minX + 0.1, box.minY - 0.05, box.minZ + 0.1, box.maxX - 0.1, box.minY - 0.001, box.maxZ - 0.1);
			if (!level.getEntitiesOfClass(Cushion.class, below).isEmpty()) {
				cir.setReturnValue(true);
			}
		}
	}
}
