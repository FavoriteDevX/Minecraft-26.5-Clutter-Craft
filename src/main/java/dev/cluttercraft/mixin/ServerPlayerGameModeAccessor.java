package dev.cluttercraft.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Which block a player is cracking right now (for co-op mining). */
@Mixin(ServerPlayerGameMode.class)
public interface ServerPlayerGameModeAccessor {
	@Accessor("isDestroyingBlock")
	boolean cluttercraft$isDestroyingBlock();

	@Accessor("destroyPos")
	BlockPos cluttercraft$destroyPos();
}
