package dev.cluttercraft.item;

import dev.cluttercraft.ClutterCraft;
import dev.cluttercraft.registry.CCComponents;
import dev.cluttercraft.registry.CCItems;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** Client to server: "save these pages into the Sketchbook in my hand". */
public record SaveSketchPayload(boolean offhand, List<String> pages) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<SaveSketchPayload> TYPE = new CustomPacketPayload.Type<>(ClutterCraft.id("save_sketch"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SaveSketchPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.BOOL, SaveSketchPayload::offhand,
		ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(Sketch.MAX_PAGES)), SaveSketchPayload::pages,
		SaveSketchPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public void apply(ServerPlayer player) {
		ItemStack stack = player.getItemInHand(this.offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
		if (stack.is(CCItems.SKETCHBOOK)) {
			stack.set(CCComponents.SKETCH, Sketch.sanitize(this.pages));
		}
	}
}
