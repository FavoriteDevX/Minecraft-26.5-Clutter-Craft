package dev.cluttercraft.client;

import dev.cluttercraft.gameplay.CoopMining;
import dev.cluttercraft.item.SketchbookItem;
import dev.cluttercraft.registry.CCBlockEntities;
import dev.cluttercraft.registry.CCEntities;
import java.util.SortedSet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.server.level.BlockDestructionProgress;

public final class ClutterCraftClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(CCEntities.THROWN_WEAPON, ThrownWeaponRenderer::new);
		EntityRendererRegistry.register(CCEntities.MILK_SPLASH, ThrownItemRenderer::new);
		EntityRendererRegistry.register(CCEntities.MILK_ARROW, MilkArrowRenderer::new);
		BlockEntityRendererRegistry.register(CCBlockEntities.SHEETED_BED, SheetedBedRenderer::new);
		BlockEntityRendererRegistry.register(CCBlockEntities.MIXED_SLAB, MixedSlabRenderer::new);

		// Co-op mining on the client: count the other crack overlays on the same block.
		CoopMining.clientCounter = (player, pos) -> {
			ClientLevel level = Minecraft.getInstance().level;
			if (level == null) {
				return 0;
			}
			SortedSet<BlockDestructionProgress> progress = level.destructionProgress().get(pos.asLong());
			if (progress == null) {
				return 0;
			}
			int others = 0;
			for (BlockDestructionProgress entry : progress) {
				if (entry.getId() != player.getId()) {
					others++;
				}
			}
			return others;
		};

		SketchbookItem.openScreen = (stack, hand) -> Minecraft.getInstance().gui.setScreen(new SketchbookScreen(stack, hand));
	}
}
