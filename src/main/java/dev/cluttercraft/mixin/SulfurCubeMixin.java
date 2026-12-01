package dev.cluttercraft.mixin;

import dev.cluttercraft.gameplay.DiscoCube;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A Sulfur Cube that swallowed a Beacon turns into a disco ball (see {@link DiscoCube}). */
@Mixin(SulfurCube.class)
public abstract class SulfurCubeMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void cluttercraft$disco(CallbackInfo ci) {
		DiscoCube.tick((SulfurCube) (Object) this);
	}
}
