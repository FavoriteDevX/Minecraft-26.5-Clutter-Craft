package dev.cluttercraft.gameplay;

import com.mojang.brigadier.context.CommandContext;
import dev.cluttercraft.block.GunpowderTrailBlock;
import dev.cluttercraft.registry.CCAttachments;
import dev.cluttercraft.registry.CCTags;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ComparatorMode;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Easy Redstone (optional, per player): turned on with {@code /easyredstone} or the "Redstone for
 * Beginners" book. While it is on, looking at any redstone part shows, above the hotbar, what it
 * is, how strong its signal is, which way it sends it and a one-line tip for using it.
 * Nothing about how redstone works changes: it only explains it.
 */
public final class EasyRedstone {
	public static final double REACH = 6.0;
	private static final int BAR = 15;
	private static final int BAR_CELLS = 5;

	private EasyRedstone() {}

	public static boolean isOn(ServerPlayer player) {
		return player.getAttachedOrElse(CCAttachments.EASY_REDSTONE, false);
	}

	public static void set(ServerPlayer player, boolean on) {
		player.setAttached(CCAttachments.EASY_REDSTONE, on);
		player.sendSystemMessage(Component.translatable(on ? "message.cluttercraft.easy_redstone.on" : "message.cluttercraft.easy_redstone.off")
			.withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GRAY));
	}

	public static void init() {
		CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> dispatcher.register(Commands.literal("easyredstone")
			.executes(c -> toggle(c, null))
			.then(Commands.literal("on").executes(c -> toggle(c, true)))
			.then(Commands.literal("off").executes(c -> toggle(c, false)))));

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 4 != 0) {
				return;
			}
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				if (!isOn(player)) {
					continue;
				}
				HitResult hit = player.pick(REACH, 0.0F, false);
				if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
					Component text = describe(player.level(), blockHit.getBlockPos());
					if (text != null) {
						player.sendOverlayMessage(text);
					}
				}
			}
		});
	}

	private static int toggle(CommandContext<CommandSourceStack> context, Boolean value) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = context.getSource().getPlayerOrException();
		set(player, value == null ? !isOn(player) : value);
		return 1;
	}

	/** The hint for the block at {@code pos}, or null if it has nothing to do with redstone. */
	public static MutableComponent describe(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!state.is(CCTags.Blocks.REDSTONE_COMPONENTS) && !state.isSignalSource() && !(state.getBlock() instanceof GunpowderTrailBlock)) {
			return null;
		}
		MutableComponent line = state.getBlock().getName().copy().withStyle(ChatFormatting.RED);
		int signal;
		Component tip;
		if (state.getBlock() instanceof RedstoneWireBlock) {
			signal = state.getValue(RedstoneWireBlock.POWER);
			tip = Component.translatable("hint.cluttercraft.wire");
		} else if (state.getBlock() instanceof RepeaterBlock) {
			signal = state.getValue(DiodeBlock.POWERED) ? 15 : 0;
			tip = Component.translatable("hint.cluttercraft.repeater", state.getValue(RepeaterBlock.DELAY),
				dir(state.getValue(HorizontalDirectionalBlock.FACING).getOpposite()));
		} else if (state.getBlock() instanceof ComparatorBlock) {
			signal = level.getBlockEntity(pos) instanceof ComparatorBlockEntity comparator ? comparator.getOutputSignal() : 0;
			tip = Component.translatable(state.getValue(ComparatorBlock.MODE) == ComparatorMode.SUBTRACT ? "hint.cluttercraft.comparator.subtract"
				: "hint.cluttercraft.comparator.compare", dir(state.getValue(HorizontalDirectionalBlock.FACING).getOpposite()));
		} else if (state.getBlock() instanceof LeverBlock) {
			signal = state.getValue(LeverBlock.POWERED) ? 15 : 0;
			tip = Component.translatable("hint.cluttercraft.lever");
		} else if (state.getBlock() instanceof ButtonBlock) {
			signal = state.getValue(ButtonBlock.POWERED) ? 15 : 0;
			tip = Component.translatable("hint.cluttercraft.button");
		} else if (state.getBlock() instanceof BasePressurePlateBlock) {
			signal = output(level, pos, state);
			tip = Component.translatable("hint.cluttercraft.pressure_plate");
		} else if (state.getBlock() instanceof RedstoneTorchBlock) {
			signal = state.getValue(RedstoneTorchBlock.LIT) ? 15 : 0;
			tip = Component.translatable("hint.cluttercraft.torch");
		} else if (state.getBlock() instanceof ObserverBlock) {
			Direction facing = state.getValue(ObserverBlock.FACING);
			signal = state.getValue(ObserverBlock.POWERED) ? 15 : 0;
			tip = Component.translatable("hint.cluttercraft.observer", dir(facing), dir(facing.getOpposite()));
		} else if (state.getBlock() instanceof PistonBaseBlock) {
			signal = level.getBestNeighborSignal(pos);
			tip = Component.translatable(state.getValue(PistonBaseBlock.EXTENDED) ? "hint.cluttercraft.piston.extended" : "hint.cluttercraft.piston",
				dir(state.getValue(PistonBaseBlock.FACING)));
		} else if (state.getBlock() instanceof GunpowderTrailBlock) {
			signal = level.getBestNeighborSignal(pos);
			tip = Component.translatable("hint.cluttercraft.gunpowder_trail");
		} else if (state.isSignalSource()) {
			signal = output(level, pos, state);
			tip = Component.translatable("hint.cluttercraft.source");
		} else {
			signal = level.getBestNeighborSignal(pos);
			tip = Component.translatable(signal > 0 ? "hint.cluttercraft.receiver.on" : "hint.cluttercraft.receiver.off");
			if (state.hasProperty(BlockStateProperties.FACING)) {
				tip = Component.translatable("hint.cluttercraft.receiver.facing", tip, dir(state.getValue(BlockStateProperties.FACING)));
			}
		}
		return line.append(Component.literal(" · ")).append(bar(signal)).append(Component.literal(" · ")).append(tip.copy().withStyle(ChatFormatting.GRAY));
	}

	public static int output(Level level, BlockPos pos, BlockState state) {
		int best = 0;
		for (Direction direction : Direction.values()) {
			best = Math.max(best, state.getSignal(level, pos, direction));
		}
		return best;
	}

	private static Component dir(Direction direction) {
		return Component.translatable("direction.cluttercraft." + direction.getName());
	}

	/** "Signal 9/15 |||||||||------" with the lit part in red. */
	public static MutableComponent bar(int signal) {
		MutableComponent bar = Component.translatable("hint.cluttercraft.signal", signal).withStyle(ChatFormatting.WHITE).append(" ");
		int lit = (signal * BAR_CELLS + BAR - 1) / BAR;
		bar.append(Component.literal("\u25a0".repeat(lit)).withStyle(ChatFormatting.RED));
		bar.append(Component.literal("\u25a0".repeat(BAR_CELLS - lit)).withStyle(ChatFormatting.DARK_GRAY));
		return bar;
	}

}
