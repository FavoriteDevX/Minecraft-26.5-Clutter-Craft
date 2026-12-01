package dev.cluttercraft.mixin;

import dev.cluttercraft.gameplay.MinecartTrains;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Chained minecarts get pulled by the cart in front before they move each tick. */
@Mixin(AbstractMinecart.class)
public abstract class AbstractMinecartMixin {
	@Inject(method = "tick", at = @At("HEAD"))
	private void cluttercraft$followTrain(CallbackInfo ci) {
		MinecartTrains.tick((AbstractMinecart) (Object) this);
	}
}
