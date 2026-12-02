package dev.cluttercraft;

import dev.cluttercraft.gameplay.AnvilRepair;
import dev.cluttercraft.gameplay.BedSheets;
import dev.cluttercraft.gameplay.CakeStacking;
import dev.cluttercraft.gameplay.CheeseMaking;
import dev.cluttercraft.gameplay.CryingObsidian;
import dev.cluttercraft.gameplay.DiscoCube;
import dev.cluttercraft.gameplay.CushionForts;
import dev.cluttercraft.gameplay.EasyRedstone;
import dev.cluttercraft.gameplay.GunpowderTrails;
import dev.cluttercraft.gameplay.HeldLights;
import dev.cluttercraft.gameplay.MinecartTrains;
import dev.cluttercraft.gameplay.MixedSlabs;
import dev.cluttercraft.gameplay.PlaceableFood;
import dev.cluttercraft.gameplay.PumpkinCarving;
import dev.cluttercraft.gameplay.Sketchbooks;
import dev.cluttercraft.registry.CCAttachments;
import dev.cluttercraft.registry.CCBlockEntities;
import dev.cluttercraft.registry.CCBlocks;
import dev.cluttercraft.registry.CCComponents;
import dev.cluttercraft.registry.CCCreativeTab;
import dev.cluttercraft.registry.CCEntities;
import dev.cluttercraft.registry.CCFluids;
import dev.cluttercraft.registry.CCItems;
import dev.cluttercraft.registry.CCRecipes;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Clutter Craft: new recipes, new items and new uses for the things already lying around the world.
 *
 * <p>Common entry point (server and client). Order matters: components and blocks before items,
 * items before the creative tab, and the gameplay hooks last because they use all of the above.
 */
public final class ClutterCraft implements ModInitializer {
	public static final String MOD_ID = "cluttercraft";
	public static final Logger LOGGER = LoggerFactory.getLogger("Clutter Craft");

	@Override
	public void onInitialize() {
		CCAttachments.init();
		CCComponents.init();
		CCFluids.init();
		CCBlocks.init();
		CCBlockEntities.init();
		CCItems.init();
		CCEntities.init();
		CCRecipes.init();
		CCCreativeTab.init();
		ItemComponentTooltipProviderRegistry.addFirst(CCComponents.FUSED_MATERIAL);
		ItemComponentTooltipProviderRegistry.addLast(CCComponents.SKETCH);

		// Order of the use-block hooks: the most specific first.
		BedSheets.init();
		PumpkinCarving.init();
		AnvilRepair.init();
		CakeStacking.init();
		MixedSlabs.init();
		PlaceableFood.init();
		GunpowderTrails.init();
		CheeseMaking.init();
		MinecartTrains.init();
		CushionForts.init();
		EasyRedstone.init();
		Sketchbooks.init();
		DiscoCube.init();
		CryingObsidian.init();
		HeldLights.init();
		dev.cluttercraft.gameplay.SiftWater.init();
		LOGGER.info("Clutter Craft loaded: time to put things on the table.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
