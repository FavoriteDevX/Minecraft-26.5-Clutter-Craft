package dev.cluttercraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cluttercraft.block.MixedSlabBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws both slabs of a mixed slab with their own vanilla models. */
public class MixedSlabRenderer implements BlockEntityRenderer<MixedSlabBlockEntity, MixedSlabRenderer.State> {
	private static final BlockDisplayContext CONTEXT = BlockDisplayContext.create();
	private final BlockModelResolver blockModelResolver;

	public MixedSlabRenderer(BlockEntityRendererProvider.Context context) {
		this.blockModelResolver = context.blockModelResolver();
	}

	public static class State extends BlockEntityRenderState {
		public final BlockModelRenderState bottom = new BlockModelRenderState();
		public final BlockModelRenderState top = new BlockModelRenderState();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(MixedSlabBlockEntity slabs, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(slabs, state, partialTicks, cameraPosition, breakProgress);
		this.blockModelResolver.update(state.bottom, slabs.bottom(), CONTEXT);
		this.blockModelResolver.update(state.top, slabs.top(), CONTEXT);
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (!state.bottom.isEmpty()) {
			state.bottom.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		}
		if (!state.top.isEmpty()) {
			state.top.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		}
	}
}
