package dev.cluttercraft.mixin;

import dev.cluttercraft.entity.ThrownWeapon;
import dev.cluttercraft.registry.CCTags;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The crossbow can load any weapon held in the off hand (tridents, spears, swords, axes, maces...)
 * and shoots it: tridents fly as real tridents, everything else as a {@link ThrownWeapon}.
 */
@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin {
	@Inject(method = "getSupportedHeldProjectiles", at = @At("RETURN"), cancellable = true)
	private void cluttercraft$weaponsInOffhand(CallbackInfoReturnable<Predicate<ItemStack>> cir) {
		Predicate<ItemStack> vanilla = cir.getReturnValue();
		cir.setReturnValue(vanilla.or(stack -> stack.is(CCTags.Items.CROSSBOW_WEAPON_AMMO)));
	}

	@Inject(method = "createProjectile", at = @At("HEAD"), cancellable = true)
	private void cluttercraft$shootWeapon(Level level, LivingEntity shooter, ItemStack heldItem, ItemStack projectile, boolean isCrit,
		CallbackInfoReturnable<Projectile> cir) {
		if (!projectile.is(CCTags.Items.CROSSBOW_WEAPON_AMMO)) {
			return;
		}
		if (projectile.is(Items.TRIDENT)) {
			cir.setReturnValue(new ThrownTrident(level, shooter, projectile));
		} else {
			cir.setReturnValue(new ThrownWeapon(level, shooter, projectile));
		}
	}
}
