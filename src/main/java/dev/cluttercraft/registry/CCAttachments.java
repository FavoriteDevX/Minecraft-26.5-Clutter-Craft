package dev.cluttercraft.registry;

import com.mojang.serialization.Codec;
import dev.cluttercraft.ClutterCraft;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;

/** Data stored on entities (survives relogs and server restarts). */
public final class CCAttachments {
	/** Easy Redstone helper switched on for this player. */
	public static final AttachmentType<Boolean> EASY_REDSTONE = AttachmentRegistry.create(
		ClutterCraft.id("easy_redstone"),
		builder -> builder.persistent(Codec.BOOL).copyOnDeath().syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.targetOnly()));

	/** The minecart this minecart is chained to (the one in front of it in the train). */
	public static final AttachmentType<UUID> TRAIN_LEADER = AttachmentRegistry.create(
		ClutterCraft.id("train_leader"),
		builder -> builder.persistent(UUIDUtil.CODEC).syncWith(UUIDUtil.STREAM_CODEC, AttachmentSyncPredicate.all()));

	/** Where a Disco Cube's light block is (saved, so a reloaded cube can clean up after itself). */
	public static final AttachmentType<net.minecraft.core.BlockPos> DISCO_LIGHT = AttachmentRegistry.create(
		ClutterCraft.id("disco_light"),
		builder -> builder.persistent(net.minecraft.core.BlockPos.CODEC));

	private CCAttachments() {}

	public static void init() {}
}
