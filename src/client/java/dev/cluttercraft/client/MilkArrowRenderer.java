package dev.cluttercraft.client;

import dev.cluttercraft.ClutterCraft;
import dev.cluttercraft.entity.MilkArrow;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;

public class MilkArrowRenderer extends ArrowRenderer<MilkArrow, ArrowRenderState> {
	private static final Identifier TEXTURE = ClutterCraft.id("textures/entity/projectiles/milk_arrow.png");

	public MilkArrowRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected Identifier getTextureLocation(ArrowRenderState state) {
		return TEXTURE;
	}

	@Override
	public ArrowRenderState createRenderState() {
		return new ArrowRenderState();
	}
}
