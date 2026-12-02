package dev.cluttercraft.mixin;

import dev.cluttercraft.gameplay.SiftWater;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Items soaking in Sift Water are broken back down into their raw materials. */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void cluttercraft$siftWater(CallbackInfo ci) {
		SiftWater.tick((ItemEntity) (Object) this);
	}
}
