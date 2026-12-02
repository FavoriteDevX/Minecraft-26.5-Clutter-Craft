package dev.cluttercraft.gameplay;

import dev.cluttercraft.item.SaveSketchPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/** Server side of the Sketchbook: receives the pages drawn on the client. */
public final class Sketchbooks {
	private Sketchbooks() {}

	public static void init() {
		PayloadTypeRegistry.serverboundPlay().register(SaveSketchPayload.TYPE, SaveSketchPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(SaveSketchPayload.TYPE, (payload, context) -> payload.apply(context.player()));
	}
}
