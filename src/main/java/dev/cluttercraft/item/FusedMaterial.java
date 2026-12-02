package dev.cluttercraft.item;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

/** Which mineral was fused into this weapon (shown as "Fused with Diamond" in the tooltip). */
public record FusedMaterial(String material) implements TooltipProvider {
	public static final Codec<FusedMaterial> CODEC = Codec.STRING.xmap(FusedMaterial::new, FusedMaterial::material);
	public static final StreamCodec<ByteBuf, FusedMaterial> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(FusedMaterial::new, FusedMaterial::material);

	@Override
	public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
		FuseMaterial.byId(this.material).ifPresent(m -> consumer.accept(Component.translatable("tooltip.cluttercraft.fused_with",
			Component.translatable("fuse_material.cluttercraft." + m.id()).withColor(m.color())).withColor(0xA8A8A8)));
	}
}
