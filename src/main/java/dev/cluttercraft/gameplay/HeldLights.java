package dev.cluttercraft.gameplay;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Held lights: a torch (or a lantern) held in either hand, the off hand included, lights up the
 * area around you without being placed. An invisible light block follows your head and is taken
 * away as soon as you put the torch away, move on, change dimension or log out.
 */
public final class HeldLights {
	private static final Map<Item, Integer> LIGHT = new HashMap<>();
	private static final Map<UUID, GlobalPos> PLACED = new HashMap<>();
	private static final Map<UUID, Integer> LEVELS = new HashMap<>();

	private HeldLights() {}

	public static int lightOf(ItemStack stack) {
		if (LIGHT.isEmpty()) {
			LIGHT.put(Items.TORCH, 14);
			LIGHT.put(Items.SOUL_TORCH, 10);
			LIGHT.put(Items.REDSTONE_TORCH, 7);
			LIGHT.put(Items.LANTERN, 15);
			LIGHT.put(Items.SOUL_LANTERN, 10);
			LIGHT.put(Items.COPPER_TORCH, 14);
		}
		return LIGHT.getOrDefault(stack.getItem(), 0);
	}

	public static int heldLight(ServerPlayer player) {
		return Math.max(lightOf(player.getItemInHand(InteractionHand.OFF_HAND)), lightOf(player.getItemInHand(InteractionHand.MAIN_HAND)));
	}

	public static void init() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 2 == 0) {
				for (ServerPlayer player : server.getPlayerList().getPlayers()) {
					update(player);
				}
			}
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> clear(server, handler.getPlayer().getUUID()));
	}

	public static void update(ServerPlayer player) {
		int light = player.isAlive() && !player.isSpectator() ? heldLight(player) : 0;
		ServerLevel level = player.level();
		BlockPos wanted = light > 0 ? BlockPos.containing(player.getEyePosition()) : null;
		GlobalPos old = PLACED.get(player.getUUID());
		if (old != null && wanted != null && old.dimension() == level.dimension() && old.pos().equals(wanted)
			&& LEVELS.getOrDefault(player.getUUID(), 0) == light) {
			return;
		}
		clear(level.getServer(), player.getUUID());
		if (wanted != null && level.getBlockState(wanted).isAir()) {
			level.setBlock(wanted, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, light), 3);
			PLACED.put(player.getUUID(), GlobalPos.of(level.dimension(), wanted));
			LEVELS.put(player.getUUID(), light);
		}
	}

	public static void clear(MinecraftServer server, UUID player) {
		GlobalPos old = PLACED.remove(player);
		Integer light = LEVELS.remove(player);
		if (old == null || server == null) {
			return;
		}
		ServerLevel level = server.getLevel(old.dimension());
		if (level != null && level.isLoaded(old.pos())) {
			BlockState state = level.getBlockState(old.pos());
			if (state.is(Blocks.LIGHT) && light != null && state.getValue(LightBlock.LEVEL) == light.intValue()) {
				level.setBlock(old.pos(), Blocks.AIR.defaultBlockState(), 3);
			}
		}
	}

	public static boolean hasLight(ServerPlayer player) {
		return PLACED.containsKey(player.getUUID());
	}
}
