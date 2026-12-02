package dev.cluttercraft.mixin;

import dev.cluttercraft.gameplay.CoopMining;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the server's own list of who is cracking which block (the same list the clients get). */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
	@Inject(method = "destroyBlockProgress", at = @At("HEAD"))
	private void cluttercraft$trackMiners(int id, BlockPos pos, int progress, CallbackInfo ci) {
		CoopMining.onProgress((ServerLevel) (Object) this, id, pos, progress);
	}
}
