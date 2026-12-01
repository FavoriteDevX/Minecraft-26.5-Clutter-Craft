package dev.cluttercraft.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A trident stuck in a block has a real collision box: you can stand on it and climb a wall of
 * tridents. To pull it out, sneak into it (walking over it no longer picks it up).
 */
@Mixin(ThrownTrident.class)
public abstract class ThrownTridentMixin extends AbstractArrow {
	protected ThrownTridentMixin(EntityType<? extends AbstractArrow> type, Level level) {
		super(type, level);
	}

	@Override
	public boolean canBeCollidedWith(@Nullable Entity other) {
		return this.isInGround() || super.canBeCollidedWith(other);
	}

	@Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
	private void cluttercraft$sneakToPickUp(Player player, CallbackInfo ci) {
		if (this.isInGround() && !player.isShiftKeyDown()) {
			ci.cancel();
		}
	}
}
