package dev.cluttercraft.gameplay;

import dev.cluttercraft.mixin.ServerPlayerGameModeAccessor;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.ToIntBiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Co-op mining: when two or more players (or anything else that cracks blocks) mine the same block
 * at the same time, every extra miner adds 100% speed, up to {@link #MAX_MINERS} miners.
 *
 * <p>The server already tells every client who is cracking which block (the crack overlay you see on
 * other players' blocks). The server keeps the same list here, and each client reads its own copy,
 * so both sides agree on the speed and the block breaks for everyone at the right moment.
 */
public final class CoopMining {
	public static final int MAX_MINERS = 4;
	private static final long STALE_TICKS = 600;
	private static final Map<ResourceKey<Level>, Map<Integer, Entry>> ACTIVE = new HashMap<>();
	/** Counts other miners on the client (set by the client entry point). */
	public static ToIntBiFunction<Player, BlockPos> clientCounter = (player, pos) -> 0;

	private record Entry(BlockPos pos, long since) {}

	private CoopMining() {}

	/** Mirror of {@link ServerLevel#destroyBlockProgress}: called for every crack update the server sends. */
	public static void onProgress(ServerLevel level, int breakerId, BlockPos pos, int progress) {
		Map<Integer, Entry> map = ACTIVE.computeIfAbsent(level.dimension(), k -> new HashMap<>());
		if (progress >= 0 && progress < 10) {
			Entry old = map.get(breakerId);
			map.put(breakerId, old != null && old.pos.equals(pos) ? old : new Entry(pos.immutable(), level.getGameTime()));
		} else {
			map.remove(breakerId);
		}
	}

	public static float speedMultiplier(Player player, BlockPos pos) {
		int others = otherMiners(player, pos);
		return others <= 0 ? 1.0F : Math.min(1 + others, MAX_MINERS);
	}

	public static int otherMiners(Player player, BlockPos pos) {
		if (player.level().isClientSide()) {
			return clientCounter.applyAsInt(player, pos);
		}
		if (!(player.level() instanceof ServerLevel level)) {
			return 0;
		}
		Map<Integer, Entry> map = ACTIVE.get(level.dimension());
		if (map == null) {
			return 0;
		}
		int count = 0;
		for (Iterator<Map.Entry<Integer, Entry>> it = map.entrySet().iterator(); it.hasNext(); ) {
			Map.Entry<Integer, Entry> e = it.next();
			if (e.getKey() == player.getId() || !e.getValue().pos.equals(pos)) {
				continue;
			}
			Entity miner = level.getEntity(e.getKey());
			boolean alive = miner != null && !miner.isRemoved();
			if (alive && miner instanceof ServerPlayer other) {
				ServerPlayerGameModeAccessor mode = (ServerPlayerGameModeAccessor) other.gameMode;
				alive = mode.cluttercraft$isDestroyingBlock() && mode.cluttercraft$destroyPos().equals(pos);
			} else if (alive) {
				alive = level.getGameTime() - e.getValue().since < STALE_TICKS;
			}
			if (alive) {
				count++;
			} else {
				it.remove();
			}
		}
		return count;
	}
}
