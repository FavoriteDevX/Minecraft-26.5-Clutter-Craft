package dev.cluttercraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.cluttercraft.block.SheetedBedBlockEntity;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Draws the banner of a sheeted bed over the mattress: the banner's own base colour and pattern
 * layers (the same textures a placed banner uses), from the foot of the bed up to the pillow.
 */
public class SheetedBedRenderer implements BlockEntityRenderer<SheetedBedBlockEntity, SheetedBedRenderer.State> {
	/** The sheet covers the whole foot half and the head half up to the pillow (26 of 32 pixels). */
	private static final float PILLOW = 6.0F / 16.0F;
	private static final float SHEET_LENGTH = 26.0F;
	private static final float HEIGHT = 9.0F / 16.0F + 0.004F;
	/** The flag area inside a 64x64 banner texture. */
	private static final float U0 = 1.0F / 64.0F;
	private static final float U1 = 21.0F / 64.0F;
	private static final float V0 = 1.0F / 64.0F;
	private static final float V1 = 41.0F / 64.0F;
	private final SpriteGetter sprites;

	public SheetedBedRenderer(BlockEntityRendererProvider.Context context) {
		this.sprites = context.sprites();
	}

	public static class State extends BlockEntityRenderState {
		public Direction facing = Direction.NORTH;
		public boolean head;
		public @Nullable DyeColor base;
		public BannerPatternLayers patterns = BannerPatternLayers.EMPTY;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(SheetedBedBlockEntity bed, State state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(bed, state, partialTicks, cameraPosition, breakProgress);
		var blockState = bed.getBlockState();
		state.facing = blockState.hasProperty(BedBlock.FACING) ? blockState.getValue(BedBlock.FACING) : Direction.NORTH;
		state.head = blockState.hasProperty(BedBlock.PART) && blockState.getValue(BedBlock.PART) == BedPart.HEAD;
		state.base = bed.banner().isEmpty() ? null : bed.baseColor();
		state.patterns = bed.patterns();
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.base == null) {
			return;
		}
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.0F, 0.5F);
		poseStack.rotateDegrees(Axis.YP, 180.0F - state.facing.toYRot());
		poseStack.translate(-0.5F, 0.0F, -0.5F);
		// head half: from the pillow to the foot edge; foot half: all of it
		float z0 = state.head ? PILLOW : 0.0F;
		float vFrom = state.head ? 0.0F : 10.0F / SHEET_LENGTH;
		float vTo = state.head ? 10.0F / SHEET_LENGTH : 1.0F;
		layer(state, poseStack, collector, 1, Sheets.BANNER_PATTERN_BASE, state.base, z0, vFrom, vTo, 0);
		for (int i = 0; i < 16 && i < state.patterns.layers().size(); i++) {
			BannerPatternLayers.Layer layer = state.patterns.layers().get(i);
			layer(state, poseStack, collector, i + 2, Sheets.getBannerSprite(layer.pattern()), layer.color(), z0, vFrom, vTo, i + 1);
		}
		poseStack.popPose();
	}

	private void layer(State state, PoseStack poseStack, SubmitNodeCollector collector, int order, SpriteId spriteId, DyeColor color,
		float z0, float vFrom, float vTo, int index) {
		TextureAtlasSprite sprite = this.sprites.get(spriteId);
		int argb = color.getTextureDiffuseColor();
		float y = HEIGHT + index * 0.0005F;
		float va = V0 + (V1 - V0) * vFrom;
		float vb = V0 + (V1 - V0) * vTo;
		int light = state.lightCoords;
		collector.order(order).submitCustomGeometry(poseStack, spriteId.renderType(RenderTypes::bannerPattern), (pose, buffer) -> {
			// the banner's top edge lies at the pillow end (-Z), its bottom edge at the foot (+Z)
			vertex(buffer, pose, 0.0F, y, z0, sprite.getU(U0), sprite.getV(va), argb, light);
			vertex(buffer, pose, 0.0F, y, 1.0F, sprite.getU(U0), sprite.getV(vb), argb, light);
			vertex(buffer, pose, 1.0F, y, 1.0F, sprite.getU(U1), sprite.getV(vb), argb, light);
			vertex(buffer, pose, 1.0F, y, z0, sprite.getU(U1), sprite.getV(va), argb, light);
			// same quad wound the other way, so it shows whatever the face culling
			vertex(buffer, pose, 1.0F, y, z0, sprite.getU(U1), sprite.getV(va), argb, light);
			vertex(buffer, pose, 1.0F, y, 1.0F, sprite.getU(U1), sprite.getV(vb), argb, light);
			vertex(buffer, pose, 0.0F, y, 1.0F, sprite.getU(U0), sprite.getV(vb), argb, light);
			vertex(buffer, pose, 0.0F, y, z0, sprite.getU(U0), sprite.getV(va), argb, light);
		});
	}

	private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float u, float v, int argb, int light) {
		buffer.addVertex(pose, x, y, z).setColor(argb).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
	}
}
