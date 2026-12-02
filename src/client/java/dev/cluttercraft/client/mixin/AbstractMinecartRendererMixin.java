package dev.cluttercraft.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cluttercraft.gameplay.MinecartTrains;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.AbstractMinecartRenderer;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the iron chain between a chained minecart and the cart in front of it. */
@Mixin(AbstractMinecartRenderer.class)
public abstract class AbstractMinecartRendererMixin {
	@Unique
	private static final RenderStateDataKey<Vec3> CHAIN_TO = RenderStateDataKey.create(() -> "cluttercraft:chain_to");
	@Unique
	private static final RenderStateDataKey<BlockModelRenderState> CHAIN_MODEL = RenderStateDataKey.create(() -> "cluttercraft:chain_model");

	@Shadow
	@Final
	private BlockModelResolver blockModelResolver;


	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/vehicle/minecart/AbstractMinecart;Lnet/minecraft/client/renderer/entity/state/MinecartRenderState;F)V",
		at = @At("TAIL"))
	private void cluttercraft$extractChain(AbstractMinecart cart, MinecartRenderState state, float partialTicks, CallbackInfo ci) {
		AbstractMinecart leader = MinecartTrains.leader(cart);
		if (leader == null) {
			state.setData(CHAIN_TO, null);
			return;
		}
		Vec3 from = cart.getPosition(partialTicks);
		Vec3 to = leader.getPosition(partialTicks);
		state.setData(CHAIN_TO, to.subtract(from));
		BlockModelRenderState model = state.getData(CHAIN_MODEL);
		if (model == null) {
			model = new BlockModelRenderState();
			state.setData(CHAIN_MODEL, model);
		}
		this.blockModelResolver.update(model, Blocks.IRON_CHAIN.defaultBlockState(), AbstractMinecartRenderer.BLOCK_DISPLAY_CONTEXT);
	}

	@Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/MinecartRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
		at = @At("HEAD"))
	private void cluttercraft$submitChain(MinecartRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera,
		CallbackInfo ci) {
		Vec3 offset = state.getData(CHAIN_TO);
		BlockModelRenderState model = state.getData(CHAIN_MODEL);
		if (offset == null || model == null || model.isEmpty()) {
			return;
		}
		double length = offset.length();
		if (length < 0.1) {
			return;
		}
		int segments = Math.max(1, (int) Math.round(length / 0.8));
		float segment = (float) (length / segments);
		Vec3 dir = offset.scale(1.0 / length);
		poseStack.pushPose();
		poseStack.translate(0.0F, 0.32F, 0.0F);
		poseStack.rotate(new Quaternionf().rotationTo(0.0F, 1.0F, 0.0F, (float) dir.x, (float) dir.y, (float) dir.z));
		for (int i = 0; i < segments; i++) {
			poseStack.pushPose();
			poseStack.translate(0.0F, i * segment, 0.0F);
			poseStack.scale(1.6F, segment, 1.6F);
			poseStack.translate(-0.5F, 0.0F, -0.5F);
			model.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
		poseStack.popPose();
	}
}
