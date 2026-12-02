package dev.cluttercraft.test;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cluttercraft.ClutterCraft;
import dev.cluttercraft.block.GunpowderTrailBlock;
import dev.cluttercraft.block.MilkCauldronBlock;
import dev.cluttercraft.block.SifterBlockEntity;
import dev.cluttercraft.entity.MilkArrow;
import dev.cluttercraft.entity.ThrownMilkSplash;
import dev.cluttercraft.entity.ThrownWeapon;
import dev.cluttercraft.gameplay.BedSheets;
import dev.cluttercraft.gameplay.MinecartTrains;
import dev.cluttercraft.gameplay.MixedSlabs;
import dev.cluttercraft.item.FuseMaterial;
import dev.cluttercraft.item.Sketch;
import dev.cluttercraft.item.WeaponFusingRecipe;
import dev.cluttercraft.registry.CCBlockEntities;
import dev.cluttercraft.registry.CCBlocks;
import dev.cluttercraft.registry.CCComponents;
import dev.cluttercraft.registry.CCCreativeTab;
import dev.cluttercraft.registry.CCEntities;
import dev.cluttercraft.registry.CCItems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.creativetab.v1.FabricCreativeModeInventoryScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Plays Clutter Craft in the REAL client (window, rendering, keyboard and mouse) and saves one
 * screenshot per feature to {@code build/clutter-craft-screenshots/}, with the game in English.
 * Run with {@code ./gradlew runClientGameTest} (headless: {@code xvfb-run ./gradlew runClientGameTest}).
 *
 * <p>Each scene is built on a superflat world, 48 blocks apart, and most of them also check that
 * the feature really worked (not only that it looks right).
 */
public class ClutterCraftClientGameTest implements FabricClientGameTest {
	private static final int MOUSE_LEFT = InputConstants.MOUSE_BUTTON_LEFT;
	private static final int MOUSE_RIGHT = InputConstants.MOUSE_BUTTON_RIGHT;
	private static final int CHUNK_TIMEOUT = 12_000;
	/** Superflat: grass at y = -61, so -60 is the first air block. */
	private static final int Y = -60;
	private static final int SPACING = 48;

	private final List<String> failures = new ArrayList<>();
	private ClientGameTestContext context;
	private TestSingleplayerContext world;
	private TestServerContext server;
	private int sceneIndex;

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		context.getInput().resizeWindow(1280, 720);
		context.waitTicks(20);
		context.runOnClient(minecraft -> {
			minecraft.options.renderDistance().set(6);
			minecraft.options.gamma().set(1.0);
			minecraft.options.languageCode = "en_us";
			minecraft.getLanguageManager().setSelected("en_us");
			minecraft.reloadResourcePacks();
		});
		context.waitTicks(5);
		context.waitFor(minecraft -> minecraft.gui.overlay() == null, 6000);
		context.waitTicks(20);
		scene("00_title_screen", () -> save("00_title_screen"));

		try (TestSingleplayerContext world = context.worldBuilder().adjustSettings(this::superflat).create()) {
			this.world = world;
			this.server = world.getServer();
			world.getConnection().waitForChunksRender(CHUNK_TIMEOUT);
			for (String rule : List.of("advance_time false", "advance_weather false", "spawn_mobs false", "spawn_monsters false",
				"show_advancement_messages false", "fall_damage false", "mob_griefing false")) {
				run("gamerule " + rule);
			}
			run("difficulty easy");
			run("weather clear");
			run("time set 6000");
			context.runOnClient(minecraft -> minecraft.options.chatVisibility().set(ChatVisiblity.HIDDEN));

			scene("01_creative_tab", this::creativeTab);
			scene("02_inventory", this::inventory);
			scene("03_placed_food", this::placedFood);
			scene("04_cheese_cauldron", this::cheese);
			scene("05_cakes", this::cakes);
			scene("06_emerald_gear", this::emeraldGear);
			scene("07_crossbow_weapons", this::crossbow);
			scene("08_trident_parkour", this::tridentParkour);
			scene("09_minecart_train", this::minecartTrain);
			scene("10_splash_potion_of_milk", this::splashMilk);
			scene("11_milk_arrow", this::milkArrow);
			scene("12_sleeping_bags", this::sleepingBags);
			scene("13_bed_sheets", this::bedSheets);
			scene("14_coop_mining", this::coopMining);
			scene("15_disco_cube", this::discoCube);
			scene("16_cushion_fort", this::cushionFort);
			scene("17_easy_redstone", this::easyRedstone);
			scene("18_sifter", this::sifter);
			scene("19_anvil_repair", this::anvilRepair);
			scene("20_gunpowder_trail", this::gunpowderTrail);
			scene("21_weapon_fusing", this::weaponFusing);
			scene("22_pumpkin_faces", this::pumpkinFaces);
			scene("23_mixed_slabs", this::mixedSlabs);
			scene("24_held_torch", this::heldTorch);
			scene("25_sketchbook", this::sketchbook);
			scene("26_crying_obsidian", this::cryingObsidian);
		}

		if (!this.failures.isEmpty()) {
			throw new AssertionError("Scenes that failed: " + this.failures);
		}
	}

	private void superflat(WorldCreationUiState settings) {
		settings.setSeed("26052026");
		settings.setGenerateStructures(false);
		settings.getNormalPresetList().stream()
			.filter(entry -> entry.preset() != null && entry.preset().is(WorldPresets.FLAT))
			.findFirst()
			.ifPresent(settings::setWorldType);
	}

	// ------------------------------------------------------------------ scenes

	private void creativeTab() {
		run("gamemode creative @a");
		tp(0, Y, 0, 0, 0);
		this.context.runOnClient(minecraft -> minecraft.gui.setScreen(
			new CreativeModeInventoryScreen(minecraft.player, minecraft.player.connection.enabledFeatures(), false)));
		this.context.waitTicks(5);
		this.context.runOnClient(minecraft -> {
			if (minecraft.gui.screen() instanceof FabricCreativeModeInventoryScreen screen) {
				screen.setSelectedTab(CCCreativeTab.CLUTTER_CRAFT);
			}
		});
		this.context.getInput().setCursorPos(8, 8);
		this.context.waitTicks(10);
		save("01_creative_tab");
		closeScreen();
	}

	private void inventory() {
		run("gamemode survival @a");
		run("clear @a");
		for (Item item : List.of(CCItems.CHEESE_BLOCK, CCItems.CHEESE_SLICE, CCItems.CHOCOLATE_CAKE, CCItems.CARROT_CAKE, CCItems.SWEET_BERRY_CAKE,
			CCItems.GLOW_BERRY_CAKE, CCItems.HONEY_CAKE, CCItems.CHEESECAKE, CCItems.SPLASH_POTION_OF_MILK, CCItems.MILK_ARROW, CCItems.EMERALD_SWORD,
			CCItems.EMERALD_PICKAXE, CCItems.EMERALD_AXE, CCItems.EMERALD_SHOVEL, CCItems.EMERALD_HOE, CCItems.EMERALD_SPEAR, CCItems.SIFTER,
			CCItems.REDSTONE_GUIDE, CCItems.SKETCHBOOK, CCItems.SLEEPING_BAGS.get(14), CCItems.SLEEPING_BAGS.get(11), CCItems.FORT_BLANKETS.get(3),
			CCItems.FORT_BLANKETS.get(4), CCItems.PUMPKIN_FACES.get(0), CCItems.PUMPKIN_FACES.get(1), CCItems.PUMPKIN_FACES.get(9))) {
			give(new ItemStack(item, item.getDefaultMaxStackSize() > 1 ? 8 : 1));
		}
		this.context.waitTicks(10);
		this.context.getInput().pressKey(options -> options.keyInventory);
		this.context.waitTicks(10);
		this.context.getInput().setCursorPos(8, 8);
		this.context.waitTicks(2);
		save("02_inventory");
		closeScreen();
		run("clear @a");
	}

	private void placedFood() {
		int ox = origin();
		build(level -> {
			for (int x = -2; x <= 2; x++) {
				level.setBlock(new BlockPos(ox + x, Y, 0), Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
				level.setBlock(new BlockPos(ox + x, Y, 1), Blocks.SPRUCE_PLANKS.defaultBlockState(), 3);
			}
			level.setBlock(new BlockPos(ox - 2, Y + 1, 0), CCBlocks.PLACED_MUSHROOM_STEW.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox - 1, Y + 1, 1), CCBlocks.PLACED_BEETROOT_SOUP.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox, Y + 1, 0), CCBlocks.PLACED_PUMPKIN_PIE.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox + 1, Y + 1, 1), CCBlocks.PLACED_RABBIT_STEW.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox + 2, Y + 1, 0), CCBlocks.PLACED_PUMPKIN_PIE.defaultBlockState()
				.setValue(dev.cluttercraft.block.PumpkinPieBlock.SLICES_EATEN, 1), 3);
			level.setBlock(new BlockPos(ox + 1, Y + 1, 0), CCBlocks.PLACED_MUSHROOM_STEW.defaultBlockState()
				.setValue(dev.cluttercraft.block.PlacedStewBlock.FILLED, false), 3);
		});
		// a real player sets a stew down too: sneak + use on the table
		run("gamemode survival @a");
		run("clear @a");
		run("item replace entity @a weapon.mainhand with minecraft:mushroom_stew");
		tp(ox, Y, 2, 180, 50);
		this.context.getInput().holdShift();
		this.context.waitTicks(3);
		// aim at the table top while sneaking (the eyes are lower, the block centre would hit its side)
		this.context.getInput().lookAt(180.0F, 14.0F);
		this.context.waitTicks(4);
		String sneakAim = this.context.computeOnClient(minecraft ->
			minecraft.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit ? hit.getBlockPos().toShortString() + " " + hit.getDirection() : "-");
		ClutterCraft.LOGGER.info("[client-gametest] sneaking, aiming at {}", (Object) sneakAim);
		this.context.getInput().pressMouse(MOUSE_RIGHT);
		this.context.waitTicks(4);
		boolean placed = awaitServer(s -> s.overworld().getBlockState(new BlockPos(ox, Y + 1, 1)).is(CCBlocks.PLACED_MUSHROOM_STEW), 80);
		this.context.getInput().releaseShift();
		check(placed, "sneak + use should set the stew down on the table");
		shot("03_placed_food", new Vec3(ox + 0.5, Y + 3.1, 3.7), new Vec3(ox + 0.5, Y + 1, 0.6));
	}

	private void cheese() {
		int ox = origin();
		build(level -> {
			level.setBlock(new BlockPos(ox - 2, Y, 0), Blocks.CAULDRON.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox, Y, 0), CCBlocks.MILK_CAULDRON.defaultBlockState().setValue(MilkCauldronBlock.CURDLE, 2), 3);
			level.setBlock(new BlockPos(ox + 2, Y, 0), CCBlocks.CHEESE_CAULDRON.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox + 3, Y, -1), CCBlocks.CHEESE_BLOCK.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox + 4, Y, -1), CCBlocks.CHEESE_BLOCK.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox + 3, Y + 1, -1), CCBlocks.CHEESE_BLOCK.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox + 4, Y, 0), CCBlocks.CHEESECAKE.defaultBlockState(), 3);
		});
		// pour a real milk bucket into the empty cauldron
		run("gamemode survival @a");
		run("clear @a");
		run("item replace entity @a weapon.mainhand with minecraft:milk_bucket");
		tp(ox - 2, Y, 1, 180, 45);
		aimAt(new BlockPos(ox - 2, Y, 0));
		this.context.getInput().pressMouse(MOUSE_RIGHT);
		this.context.waitTicks(5);
		boolean milk = awaitServer(s -> s.overworld().getBlockState(new BlockPos(ox - 2, Y, 0)).is(CCBlocks.MILK_CAULDRON), 80);
		check(milk, "the milk bucket should fill the cauldron");
		shot("04_cheese_cauldron", new Vec3(ox + 0.6, Y + 3.2, 4.4), new Vec3(ox + 0.6, Y + 0.6, 0.0));
	}

	private void cakes() {
		int ox = origin();
		build(level -> {
			Block[] cakes = {Blocks.CAKE, CCBlocks.CHOCOLATE_CAKE, CCBlocks.CARROT_CAKE, CCBlocks.SWEET_BERRY_CAKE, CCBlocks.GLOW_BERRY_CAKE,
				CCBlocks.HONEY_CAKE, CCBlocks.CHEESECAKE};
			for (int i = 0; i < cakes.length; i++) {
				level.setBlock(new BlockPos(ox - 3 + i, Y, 0), cakes[i].defaultBlockState(), 3);
			}
			// a three-tier cake
			level.setBlock(new BlockPos(ox, Y, -2), CCBlocks.CHOCOLATE_CAKE.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox, Y + 1, -2), CCBlocks.CHEESECAKE.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox, Y + 2, -2), CCBlocks.SWEET_BERRY_CAKE.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox + 2, Y, -2), CCBlocks.HONEY_CAKE.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox + 2, Y + 1, -2), Blocks.CAKE.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox - 2, Y, -2), CCBlocks.CARROT_CAKE.defaultBlockState()
				.setValue(net.minecraft.world.level.block.CakeBlock.BITES, 2), 3);
		});
		boolean tiered = this.server.computeOnServer(s -> s.overworld().getBlockState(new BlockPos(ox, Y, -2))
			.getValue(dev.cluttercraft.gameplay.CakeStacking.TALL));
		check(tiered, "a cake with a cake on top should grow into a tier");
		shot("05_cakes", new Vec3(ox + 0.5, Y + 3.0, 4.0), new Vec3(ox + 0.5, Y + 0.6, -0.8));
	}

	private void emeraldGear() {
		int ox = origin();
		build(level -> {
			for (int x = -4; x <= 4; x++) {
				for (int y = 0; y < 4; y++) {
					level.setBlock(new BlockPos(ox + x, Y + y, -1), Blocks.DARK_OAK_PLANKS.defaultBlockState(), 3);
				}
			}
		});
		String[] tools = {"emerald_sword", "emerald_pickaxe", "emerald_axe", "emerald_shovel", "emerald_hoe", "emerald_spear"};
		for (int i = 0; i < tools.length; i++) {
			int x = ox - 3 + i + (i >= 3 ? 1 : 0);
			run("summon minecraft:item_frame " + x + " " + (Y + 2) + " 0 {Facing:3b,Fixed:1b,Item:{id:\"" + ClutterCraft.MOD_ID + ":" + tools[i] + "\",count:1}}");
		}
		build(level -> {
			ItemStack enchanted = new ItemStack(CCItems.EMERALD_PICKAXE);
			var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
			enchanted.enchant(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY), 5);
			enchanted.enchant(enchantments.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.FORTUNE), 3);
			var frame = new net.minecraft.world.entity.decoration.ItemFrame(level, new BlockPos(ox, Y + 1, 0), Direction.SOUTH);
			frame.setItem(enchanted, false);
			level.addFreshEntity(frame);
		});
		shot("06_emerald_gear", new Vec3(ox + 0.5, Y + 2.0, 3.4), new Vec3(ox + 0.5, Y + 1.8, 0.0));
	}

	private void crossbow() {
		int ox = origin();
		build(level -> {
			for (int x = -4; x <= 4; x++) {
				for (int y = 0; y < 5; y++) {
					level.setBlock(new BlockPos(ox + x, Y + y, -2), Blocks.HAY_BLOCK.defaultBlockState(), 3);
				}
			}
		});
		run("gamemode survival @a");
		run("clear @a");
		tp(ox, Y, 6, 180, 0);
		ItemStack[] ammo = {new ItemStack(Items.TRIDENT), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(CCItems.EMERALD_SPEAR),
			new ItemStack(Items.IRON_AXE)};
		float[] yaws = {180, 172, 188, 180};
		float[] pitches = {-4, -8, -8, -14};
		for (int i = 0; i < ammo.length; i++) {
			ItemStack shot = ammo[i];
			this.server.runOnServer(s -> {
				ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
				ItemStack crossbow = new ItemStack(Items.CROSSBOW);
				crossbow.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.ofNonEmpty(List.of(shot)));
				player.setItemInHand(InteractionHand.MAIN_HAND, crossbow);
			});
			this.context.getInput().lookAt(yaws[i], pitches[i]);
			this.context.waitTicks(3);
			this.context.getInput().pressMouse(MOUSE_RIGHT);
			this.context.waitTicks(12);
		}
		long weapons = this.server.computeOnServer(s -> (long) s.overworld().getEntitiesOfClass(ThrownWeapon.class,
			new AABB(ox - 8, Y - 2, -8, ox + 8, Y + 8, 8)).size());
		long tridents = this.server.computeOnServer(s -> (long) s.overworld().getEntitiesOfClass(ThrownTrident.class,
			new AABB(ox - 8, Y - 2, -8, ox + 8, Y + 8, 8)).size());
		check(tridents >= 1 && weapons >= 2, "the crossbow should have fired a trident and other weapons (" + tridents + ", " + weapons + ")");
		// load one more to show the loaded crossbow in hand
		this.server.runOnServer(s -> {
			ItemStack crossbow = new ItemStack(Items.CROSSBOW);
			crossbow.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.ofNonEmpty(List.of(new ItemStack(Items.TRIDENT))));
			s.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND, crossbow);
			s.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TRIDENT));
		});
		tp(ox, Y, 3, 180, -10);
		this.context.waitTicks(10);
		save("07_crossbow_loaded");
		shot("07_crossbow_weapons", new Vec3(ox + 4.2, Y + 2.6, 2.2), new Vec3(ox + 0.2, Y + 2.0, -1.4));
		run("clear @a");
	}

	private void tridentParkour() {
		int ox = origin();
		build(level -> {
			for (int x = -4; x <= 4; x++) {
				for (int y = 0; y < 8; y++) {
					level.setBlock(new BlockPos(ox + x, Y + y, 0), Blocks.STONE_BRICKS.defaultBlockState(), 3);
				}
			}
			int[][] steps = {{-3, 1}, {-2, 2}, {-1, 3}, {0, 4}, {1, 5}, {2, 6}};
			for (int[] step : steps) {
				ThrownTrident trident = new ThrownTrident(level, ox + step[0] + 0.5, Y + step[1] + 0.3, 2.2, new ItemStack(Items.TRIDENT));
				trident.setDeltaMovement(0, 0, -1.2);
				trident.setYRot(180);
				level.addFreshEntity(trident);
			}
		});
		this.context.waitTicks(30);
		run("gamemode survival @a");
		run("clear @a");
		// stand on the fourth trident
		Vec3 top = this.server.computeOnServer(s -> {
			List<ThrownTrident> tridents = s.overworld().getEntitiesOfClass(ThrownTrident.class, new AABB(ox - 6, Y - 2, -3, ox + 6, Y + 10, 4));
			ThrownTrident step = tridents.stream().filter(t -> Math.abs(t.getX() - (ox + 0.5)) < 0.3).findFirst().orElse(null);
			return step == null ? null : new Vec3(step.getX(), step.getBoundingBox().maxY, step.getZ() + 0.05);
		});
		check(top != null, "the tridents should be stuck in the wall");
		if (top == null) {
			return;
		}
		run("tp @a " + top.x + " " + (top.y + 0.02) + " " + top.z + " 0 25");
		this.world.getConnection().waitForChunksRender(CHUNK_TIMEOUT);
		this.context.waitTicks(25);
		double y = this.context.computeOnClient(minecraft -> minecraft.player.getY());
		check(y > top.y - 0.1, "the player should stand on the stuck trident (y=" + y + ", top=" + top.y + ")");
		hud(false);
		camera(CameraType.THIRD_PERSON_FRONT);
		this.context.waitTicks(5);
		save("08_trident_parkour");
		camera(CameraType.FIRST_PERSON);
		hud(true);
	}

	private void minecartTrain() {
		int ox = origin();
		List<AbstractMinecart> carts = new ArrayList<>();
		build(level -> {
			for (int x = -16; x <= 24; x++) {
				level.setBlock(new BlockPos(ox + x, Y, 0), Blocks.RAIL.defaultBlockState(), 3);
			}
			for (int i = 0; i < 3; i++) {
				AbstractMinecart cart = EntityTypes.MINECART.create(level, EntitySpawnReason.COMMAND);
				cart.snapTo(ox - 6 - i * MinecartTrains.LINK_LENGTH, Y, 0.5, 0, 0);
				level.addFreshEntity(cart);
				carts.add(cart);
			}
			MinecartTrains.chain(level, carts.get(0), carts.get(1));
			MinecartTrains.chain(level, carts.get(1), carts.get(2));
		});
		shot("09_minecart_train", new Vec3(ox - 5.0, Y + 1.9, 3.2), new Vec3(ox - 7.4, Y + 0.3, 0.5));
		int chainedOnClient = this.context.computeOnClient(minecraft -> (int) minecraft.level.getEntitiesOfClass(AbstractMinecart.class,
			new AABB(ox - 12, Y - 2, -3, ox + 2, Y + 3, 4)).stream().filter(c -> MinecartTrains.leader(c) != null).count());
		int attachedOnClient = this.context.computeOnClient(minecraft -> (int) minecraft.level.getEntitiesOfClass(AbstractMinecart.class,
			new AABB(ox - 12, Y - 2, -3, ox + 2, Y + 3, 4)).stream().filter(c -> c.hasAttached(dev.cluttercraft.registry.CCAttachments.TRAIN_LEADER)).count());
		check(chainedOnClient == 2, "the client should know which carts are chained (" + chainedOnClient + "/2, attachments " + attachedOnClient + ")");
		double lastStart = this.server.computeOnServer(s -> carts.get(2).getX());
		this.server.runOnServer(s -> carts.getFirst().setDeltaMovement(0.6, 0, 0));
		this.context.waitTicks(12);
		double lastNow = this.server.computeOnServer(s -> carts.get(2).getX());
		check(lastNow - lastStart > 1.0, "the last cart should be pulled along (moved " + (lastNow - lastStart) + ")");
		this.server.runOnServer(s -> carts.forEach(Entity::discard));
	}

	private void splashMilk() {
		int ox = origin();
		List<Villager> villagers = new ArrayList<>();
		build(level -> {
			for (int i = 0; i < 3; i++) {
				Villager villager = EntityTypes.VILLAGER.create(level, EntitySpawnReason.COMMAND);
				villager.snapTo(ox - 1.5 + i * 1.5, Y, 0.5, 0, 0);
				villager.setNoAi(true);
				villager.addEffect(new MobEffectInstance(MobEffects.GLOWING, 2400));
				villager.addEffect(new MobEffectInstance(MobEffects.SPEED, 2400));
				villager.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 2400));
				level.addFreshEntity(villager);
				villagers.add(villager);
			}
		});
		run("gamemode creative @a");
		run("clear @a");
		run("item replace entity @a weapon.mainhand with cluttercraft:splash_potion_of_milk 3");
		tp(ox, Y, 5, 180, 15);
		this.context.waitTicks(20);
		this.context.getInput().pressMouse(MOUSE_RIGHT);
		int effects = 0;
		for (int i = 0; i < 40 && (effects = this.server.computeOnServer(s -> villagers.stream().mapToInt(v -> v.getActiveEffects().size()).sum())) > 0; i++) {
			this.context.waitTicks(1);
		}
		this.context.waitTicks(2);
		save("10_splash_potion_of_milk");
		check(effects == 0, "the splash should clear every effect (" + effects + " left)");
		this.server.runOnServer(s -> villagers.forEach(Entity::discard));
	}

	private void milkArrow() {
		int ox = origin();
		Villager[] target = new Villager[1];
		build(level -> {
			Villager villager = EntityTypes.VILLAGER.create(level, EntitySpawnReason.COMMAND);
			villager.snapTo(ox + 0.5, Y, -4.5, 0, 0);
			villager.setNoAi(true);
			villager.addEffect(new MobEffectInstance(MobEffects.GLOWING, 2400));
			villager.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 2400));
			level.addFreshEntity(villager);
			target[0] = villager;
		});
		run("gamemode survival @a");
		run("clear @a");
		run("item replace entity @a weapon.mainhand with minecraft:bow");
		run("give @a cluttercraft:milk_arrow 16");
		tp(ox, Y, 4, 180, 0);
		this.context.getInput().lookAt(new BlockPos(ox, Y + 1, -5));
		this.context.waitTicks(10);
		this.context.getInput().holdMouse(MOUSE_RIGHT);
		this.context.waitTicks(22);
		save("11_milk_arrow");
		this.context.getInput().releaseMouse(MOUSE_RIGHT);
		int effects = 99;
		for (int i = 0; i < 40 && (effects = this.server.computeOnServer(s -> target[0].getActiveEffects().size())) > 0; i++) {
			this.context.waitTicks(1);
		}
		check(effects == 0, "the milk arrow should clear the villager's effects (" + effects + " left)");
		this.server.runOnServer(s -> {
			target[0].discard();
			s.overworld().getEntitiesOfClass(MilkArrow.class, new AABB(ox - 10, Y - 5, -12, ox + 10, Y + 10, 10)).forEach(Entity::discard);
		});
		run("clear @a");
	}

	private void sleepingBags() {
		int ox = origin();
		run("time set 12600");
		build(level -> {
			level.setBlock(new BlockPos(ox, Y, 0), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true), 3);
			placeBag(level, DyeColor.RED, new BlockPos(ox - 2, Y, 0), Direction.WEST);
			placeBag(level, DyeColor.BLUE, new BlockPos(ox + 2, Y, 0), Direction.EAST);
			placeBag(level, DyeColor.GREEN, new BlockPos(ox, Y, -2), Direction.NORTH);
			placeBag(level, DyeColor.YELLOW, new BlockPos(ox, Y, 2), Direction.SOUTH);
			level.setBlock(new BlockPos(ox + 3, Y, -3), Blocks.SPRUCE_LOG.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox - 3, Y, 3), Blocks.HAY_BLOCK.defaultBlockState(), 3);
		});
		shot("12_sleeping_bags", new Vec3(ox + 3.6, Y + 2.8, 4.2), new Vec3(ox + 0.5, Y, 0.5));
		run("time set 6000");
	}

	private void bedSheets() {
		int ox = origin();
		build(level -> {
			HolderGetter<BannerPattern> patterns = level.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN);
			ServerPlayer player = level.getServer().getPlayerList().getPlayers().getFirst();
			Object[][] beds = {
				{DyeColor.RED, DyeColor.WHITE, new BannerPatternLayers.Builder().add(patterns.getOrThrow(BannerPatterns.STRIPE_BOTTOM), DyeColor.RED)
					.add(patterns.getOrThrow(BannerPatterns.FLOWER), DyeColor.PINK).add(patterns.getOrThrow(BannerPatterns.BORDER), DyeColor.RED).build()},
				{DyeColor.BLUE, DyeColor.LIGHT_BLUE, new BannerPatternLayers.Builder().add(patterns.getOrThrow(BannerPatterns.CREEPER), DyeColor.BLUE)
					.add(patterns.getOrThrow(BannerPatterns.CURLY_BORDER), DyeColor.WHITE).build()},
				{DyeColor.GREEN, DyeColor.YELLOW, new BannerPatternLayers.Builder().add(patterns.getOrThrow(BannerPatterns.RHOMBUS_MIDDLE), DyeColor.ORANGE)
					.add(patterns.getOrThrow(BannerPatterns.GLOBE), DyeColor.GREEN).build()},
			};
			for (int i = 0; i < beds.length; i++) {
				BlockPos foot = new BlockPos(ox - 2 + i * 2, Y, 1);
				BlockState state = Blocks.BED.pick((DyeColor) beds[i][0]).defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
				level.setBlock(foot, state.setValue(BedBlock.PART, BedPart.FOOT), 3);
				level.setBlock(foot.north(), state.setValue(BedBlock.PART, BedPart.HEAD), 3);
				ItemStack banner = new ItemStack(Items.BANNER.pick((DyeColor) beds[i][1]));
				banner.set(DataComponents.BANNER_PATTERNS, (BannerPatternLayers) beds[i][2]);
				BedSheets.applySheet(level, foot, banner, player);
			}
			BlockPos plain = new BlockPos(ox + 4, Y, 1);
			BlockState state = Blocks.BED.pick(DyeColor.PURPLE).defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
			level.setBlock(plain, state.setValue(BedBlock.PART, BedPart.FOOT), 3);
			level.setBlock(plain.north(), state.setValue(BedBlock.PART, BedPart.HEAD), 3);
		});
		boolean sheeted = this.server.computeOnServer(s -> s.overworld().getBlockState(new BlockPos(ox - 2, Y, 1)).is(CCBlocks.SHEETED_BED));
		check(sheeted, "using a banner should turn the bed into a sheeted bed");
		shot("13_bed_sheets", new Vec3(ox + 1.0, Y + 4.4, 4.6), new Vec3(ox + 1.0, Y + 0.5, 0.2));
	}

	private void coopMining() {
		int ox = origin();
		BlockPos block = new BlockPos(ox, Y, -2);
		Mannequin[] friend = new Mannequin[1];
		build(level -> {
			level.setBlock(block, Blocks.STONE.defaultBlockState(), 3);
			Mannequin mannequin = EntityTypes.MANNEQUIN.create(level, EntitySpawnReason.COMMAND);
			mannequin.snapTo(ox + 1.6, Y, -1.2, 135, 30);
			mannequin.setYHeadRot(135);
			mannequin.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.WOODEN_PICKAXE));
			level.addFreshEntity(mannequin);
			friend[0] = mannequin;
		});
		run("gamemode survival @a");
		run("clear @a");
		run("item replace entity @a weapon.mainhand with minecraft:wooden_pickaxe");
		tp(ox - 0.6, Y, 0.6, 200, 35);
		this.context.getInput().lookAt(block);
		this.context.waitTicks(10);
		// wooden pickaxe on stone alone: 23 ticks. With a friend cracking the same block: half that.
		this.context.getInput().holdMouse(MOUSE_LEFT);
		int ticks = 0;
		boolean shotTaken = false;
		while (ticks < 60) {
			int stage = Math.min(9, ticks / 2);
			this.server.runOnServer(s -> {
				s.overworld().destroyBlockProgress(friend[0].getId(), block, stage);
				if (stage % 2 == 0) {
					friend[0].swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
				}
			});
			this.context.waitTicks(1);
			ticks++;
			if (ticks == 6 && !shotTaken) {
				hud(false);
				save("14_coop_mining");
				hud(true);
				shotTaken = true;
			}
			boolean broken = this.server.computeOnServer(s -> s.overworld().getBlockState(block).isAir());
			if (broken) {
				break;
			}
		}
		this.context.getInput().releaseMouse(MOUSE_LEFT);
		this.server.runOnServer(s -> {
			s.overworld().destroyBlockProgress(friend[0].getId(), block, -1);
			friend[0].discard();
		});
		ClutterCraft.LOGGER.info("[client-gametest] co-op mining broke stone in {} ticks (alone: 23)", ticks);
		check(ticks < 19, "two miners should break the stone faster than one (took " + ticks + " ticks, alone 23)");
	}

	private void discoCube() {
		int ox = origin();
		run("time set 18000");
		build(level -> {
			for (int x = -5; x <= 5; x++) {
				for (int z = -5; z <= 5; z++) {
					for (int y = -1; y <= 5; y++) {
						boolean shell = Math.abs(x) == 5 || Math.abs(z) == 5 || y == -1 || y == 5;
						level.setBlock(new BlockPos(ox + x, Y + y, z), shell ? Blocks.CONCRETE.pick(DyeColor.BLACK).defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
					}
				}
			}
			SulfurCube cube = EntityTypes.SULFUR_CUBE.create(level, EntitySpawnReason.COMMAND);
			cube.setSize(3, true);
			cube.snapTo(ox + 0.5, Y, 0.5, 0, 0);
			cube.setNoAi(true);
			cube.setPersistenceRequired();
			cube.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.BEACON));
			level.addFreshEntity(cube);
		});
		run("gamemode spectator @a");
		run("tp @a " + (ox + 3.6) + " " + (Y + 3.2) + " 3.6 facing " + (ox + 0.5) + " " + (Y + 0.8) + " 0.5");
		this.world.getConnection().waitForChunksRender(CHUNK_TIMEOUT);
		this.context.waitTicks(50);
		boolean lit = this.server.computeOnServer(s -> {
			for (BlockPos p : BlockPos.betweenClosed(new BlockPos(ox - 2, Y, -2), new BlockPos(ox + 2, Y + 3, 2))) {
				if (s.overworld().getBlockState(p).is(Blocks.LIGHT)) {
					return true;
				}
			}
			return false;
		});
		check(lit, "the disco cube should light up the room");
		hud(false);
		save("15_disco_cube");
		hud(true);
		run("time set 6000");
	}

	private void cushionFort() {
		int ox = origin();
		build(level -> {
			DyeColor[] colors = {DyeColor.RED, DyeColor.YELLOW, DyeColor.LIGHT_BLUE, DyeColor.PINK, DyeColor.LIME, DyeColor.ORANGE, DyeColor.PURPLE};
			int c = 0;
			for (int x = -2; x <= 2; x++) {
				for (int z = -2; z <= 1; z++) {
					boolean wall = Math.abs(x) == 2 || z == -2 || z == 1;
					boolean door = z == 1 && x == 0;
					if (!wall || door) {
						continue;
					}
					for (int h = 0; h < 4; h++) {
						Cushion cushion = EntityTypes.CUSHION.create(level, EntitySpawnReason.COMMAND);
						cushion.setColor(colors[(c + h) % colors.length]);
						cushion.snapTo(ox + x + 0.5, Y + h * 0.25, z + 0.5, (x + z) * 90, 0);
						level.addFreshEntity(cushion);
					}
					c++;
				}
			}
			Block blanket = CCBlocks.FORT_BLANKETS.get(DyeColor.BLUE);
			Block stripe = CCBlocks.FORT_BLANKETS.get(DyeColor.WHITE);
			for (int x = -2; x <= 2; x++) {
				for (int z = -2; z <= 1; z++) {
					level.setBlock(new BlockPos(ox + x, Y + 1, z), ((x + z) % 2 == 0 ? blanket : stripe).defaultBlockState(), 3);
				}
			}
			level.setBlock(new BlockPos(ox, Y, -1), Blocks.LANTERN.defaultBlockState(), 3);
		});
		this.context.waitTicks(10);
		int blankets = this.server.computeOnServer(s -> {
			int count = 0;
			for (BlockPos p : BlockPos.betweenClosed(new BlockPos(ox - 2, Y + 1, -2), new BlockPos(ox + 2, Y + 1, 1))) {
				if (s.overworld().getBlockState(p).getBlock() instanceof dev.cluttercraft.block.FortBlanketBlock) {
					count++;
				}
			}
			return count;
		});
		check(blankets == 20, "the blanket roof should stay up on the cushion walls (" + blankets + "/20)");
		shot("16_cushion_fort", new Vec3(ox + 2.2, Y + 1.9, 4.6), new Vec3(ox + 0.5, Y + 0.6, 0.0));
	}

	private void easyRedstone() {
		int ox = origin();
		build(level -> {
			for (int x = -3; x <= 3; x++) {
				level.setBlock(new BlockPos(ox + x, Y - 1, 0), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
			}
			level.setBlock(new BlockPos(ox - 3, Y, 0), Blocks.LEVER.defaultBlockState()
				.setValue(net.minecraft.world.level.block.LeverBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR)
				.setValue(net.minecraft.world.level.block.LeverBlock.POWERED, true), 3);
			level.setBlock(new BlockPos(ox - 2, Y, 0), Blocks.REDSTONE_WIRE.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox - 1, Y, 0), Blocks.REDSTONE_WIRE.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox, Y, 0), Blocks.REPEATER.defaultBlockState().setValue(RepeaterBlock.FACING, Direction.WEST)
				.setValue(RepeaterBlock.DELAY, 2), 3);
			level.setBlock(new BlockPos(ox + 1, Y, 0), Blocks.REDSTONE_WIRE.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox + 2, Y, 0), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
		});
		run("gamemode creative @a");
		run("clear @a");
		run("item replace entity @a weapon.mainhand with cluttercraft:redstone_guide");
		run("execute as @a run easyredstone on");
		tp(ox, Y, 2, 180, 45);
		aimAt(new BlockPos(ox, Y, 0));
		this.context.waitTicks(16);
		save("17_easy_redstone");
		boolean on = awaitServer(s -> dev.cluttercraft.gameplay.EasyRedstone.isOn(s.getPlayerList().getPlayers().getFirst()), 40);
		check(on, "/easyredstone on should switch the hints on");
		run("execute as @a run easyredstone off");
	}

	private void sifter() {
		int ox = origin();
		build(level -> {
			level.setBlock(new BlockPos(ox, Y, 0), CCBlocks.SIFTER.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH), 3);
			level.setBlock(new BlockPos(ox, Y + 1, 0), Blocks.HOPPER.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox - 1, Y, -1), Blocks.GRAVEL.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox + 1, Y, -1), Blocks.SAND.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox + 1, Y + 1, -1), Blocks.SAND.defaultBlockState(), 3);
			level.getBlockEntity(new BlockPos(ox, Y, 0), CCBlockEntities.SIFTER).ifPresent(s -> s.insert(new ItemStack(Items.GRAVEL, 32), false));
		});
		for (int i = 0; i < 4; i++) {
			this.server.runOnServer(s -> s.overworld().getBlockEntity(new BlockPos(ox, Y, 0), CCBlockEntities.SIFTER).ifPresent(SifterBlockEntity::shake));
			this.context.waitTicks(3);
		}
		int left = this.server.computeOnServer(s -> s.overworld().getBlockEntity(new BlockPos(ox, Y, 0), CCBlockEntities.SIFTER)
			.map(b -> b.getItem(0).getCount()).orElse(-1));
		check(left < 32, "the sifter should have used up some gravel (" + left + " left)");
		shot("18_sifter", new Vec3(ox + 1.6, Y + 2.0, 3.6), new Vec3(ox + 0.5, Y + 0.5, 0.5));
	}

	private void anvilRepair() {
		int ox = origin();
		build(level -> {
			level.setBlock(new BlockPos(ox - 2, Y, 0), Blocks.DAMAGED_ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.EAST), 3);
			level.setBlock(new BlockPos(ox, Y, 0), Blocks.DAMAGED_ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.EAST), 3);
			level.setBlock(new BlockPos(ox + 2, Y, 0), Blocks.ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.EAST), 3);
		});
		run("gamemode survival @a");
		run("clear @a");
		run("item replace entity @a weapon.mainhand with minecraft:iron_ingot 12");
		tp(ox, Y, 1, 180, 45);
		this.context.getInput().holdShift();
		this.context.waitTicks(3);
		aimAt(new BlockPos(ox, Y, 0));
		this.context.getInput().pressMouse(MOUSE_RIGHT);
		boolean repaired = awaitServer(s -> s.overworld().getBlockState(new BlockPos(ox, Y, 0)).is(Blocks.CHIPPED_ANVIL), 80);
		this.context.getInput().releaseShift();
		check(repaired, "sneak + use with iron ingots should repair the damaged anvil one stage");
		tp(ox, Y + 0.5, 3.2, 180, 30);
		this.context.waitTicks(4);
		save("19_anvil_repair");
	}

	private void gunpowderTrail() {
		int ox = origin();
		BlockPos tnt = new BlockPos(ox + 3, Y, -3);
		build(level -> {
			int[][] path = {{-4, 2}, {-3, 2}, {-2, 2}, {-1, 2}, {0, 2}, {0, 1}, {0, 0}, {0, -1}, {1, -1}, {2, -1}, {3, -1}, {3, -2}};
			for (int[] p : path) {
				level.setBlock(new BlockPos(ox + p[0], Y, p[1]), CCBlocks.GUNPOWDER_TRAIL.defaultBlockState(), 3);
			}
			level.setBlock(tnt, Blocks.TNT.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox - 4, Y, 2), GunpowderTrailBlock.connect(level, new BlockPos(ox - 4, Y, 2), level.getBlockState(new BlockPos(ox - 4, Y, 2))), 3);
		});
		run("gamemode spectator @a");
		run("tp @a " + (ox + 0.5) + " " + (Y + 2.4) + " 4.6 facing " + (ox - 0.5) + " " + Y + " 0");
		this.context.waitTicks(4);
		this.world.getConnection().waitForChunksRender(CHUNK_TIMEOUT);
		this.context.waitTicks(10);
		this.server.runOnServer(s -> GunpowderTrailBlock.ignite(s.overworld(), new BlockPos(ox - 4, Y, 2), s.overworld().getBlockState(new BlockPos(ox - 4, Y, 2))));
		this.context.waitTicks(GunpowderTrailBlock.BURN_TICKS * 2);
		hud(false);
		save("20_gunpowder_trail");
		hud(true);
		boolean primed = false;
		for (int i = 0; i < 60 && !primed; i++) {
			this.context.waitTicks(1);
			primed = this.server.computeOnServer(s -> !s.overworld().getEntitiesOfClass(PrimedTnt.class, new AABB(tnt).inflate(3)).isEmpty());
		}
		check(primed, "the flame should run along the trail and light the TNT");
		this.server.runOnServer(s -> s.overworld().getEntitiesOfClass(PrimedTnt.class, new AABB(tnt).inflate(3)).forEach(Entity::discard));
	}

	private void weaponFusing() {
		run("gamemode survival @a");
		run("clear @a");
		tp(origin(), Y, 0, 0, 0);
		this.server.runOnServer(s -> {
			ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
			player.getInventory().setItem(0, WeaponFusingRecipe.fuse(new ItemStack(Items.DIAMOND_SWORD), FuseMaterial.NETHERITE));
			player.getInventory().setItem(1, WeaponFusingRecipe.fuse(new ItemStack(CCItems.EMERALD_SWORD), FuseMaterial.GOLD));
			player.getInventory().setItem(2, WeaponFusingRecipe.fuse(new ItemStack(Items.IRON_AXE), FuseMaterial.AMETHYST));
			player.getInventory().setItem(3, WeaponFusingRecipe.fuse(new ItemStack(Items.TRIDENT), FuseMaterial.REDSTONE));
			player.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 3));
			player.getInventory().setItem(10, new ItemStack(Items.NETHERITE_INGOT, 2));
			player.getInventory().setItem(11, new ItemStack(Items.AMETHYST_SHARD, 5));
			player.getInventory().setItem(12, new ItemStack(Items.GOLD_INGOT, 4));
		});
		this.context.waitTicks(5);
		this.context.getInput().pressKey(options -> options.keyInventory);
		this.context.waitTicks(8);
		// hover the first hotbar slot to show the tooltip
		this.context.runOnClient(minecraft -> {
			double scale = minecraft.getWindow().getGuiScale();
			int left = (minecraft.getWindow().getGuiScaledWidth() - 176) / 2;
			int top = (minecraft.getWindow().getGuiScaledHeight() - 166) / 2;
			GLFW_POS[0] = (left + 8 + 8) * scale;
			GLFW_POS[1] = (top + 142 + 8) * scale;
		});
		this.context.getInput().setCursorPos(GLFW_POS[0], GLFW_POS[1]);
		this.context.waitTicks(6);
		save("21_weapon_fusing");
		closeScreen();
		boolean fused = this.server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getInventory().getItem(0).has(CCComponents.FUSED_MATERIAL));
		check(fused, "the fused sword should carry its mineral");
		run("clear @a");
	}

	private static final double[] GLFW_POS = new double[2];

	private void pumpkinFaces() {
		int ox = origin();
		run("time set 12800");
		build(level -> {
			List<Block> carved = new ArrayList<>(CCBlocks.CARVED_FACES.values());
			List<Block> lanterns = new ArrayList<>(CCBlocks.LANTERN_FACES.values());
			carved.addFirst(Blocks.CARVED_PUMPKIN);
			lanterns.addFirst(Blocks.JACK_O_LANTERN);
			for (int i = 0; i < carved.size(); i++) {
				int x = ox - 4 + i;
				level.setBlock(new BlockPos(x, Y, 0), carved.get(i).defaultBlockState().setValue(CarvedPumpkinBlock.FACING, Direction.SOUTH), 3);
				level.setBlock(new BlockPos(x, Y, -1), Blocks.HAY_BLOCK.defaultBlockState(), 3);
				level.setBlock(new BlockPos(x, Y + 1, -1), lanterns.get(i).defaultBlockState().setValue(CarvedPumpkinBlock.FACING, Direction.SOUTH), 3);
			}
		});
		// carve one more face for real: shears on a plain carved pumpkin
		build(level -> level.setBlock(new BlockPos(ox + 5, Y, 1), Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, Direction.SOUTH), 3));
		run("gamemode survival @a");
		run("clear @a");
		run("item replace entity @a weapon.mainhand with minecraft:shears");
		tp(ox + 5, Y, 2.6, 180, 30);
		aimAt(new BlockPos(ox + 5, Y, 1));
		this.context.getInput().pressMouse(MOUSE_RIGHT);
		this.context.waitTicks(4);
		boolean carvedNew = awaitServer(s -> s.overworld().getBlockState(new BlockPos(ox + 5, Y, 1)).is(CCBlocks.CARVED_FACES.get("grin")), 80);
		check(carvedNew, "shears should carve a new face");
		shot("22_pumpkin_faces", new Vec3(ox + 0.5, Y + 2.4, 5.8), new Vec3(ox + 0.5, Y + 0.8, -0.5));
		run("time set 6000");
	}

	private void mixedSlabs() {
		int ox = origin();
		BlockState[][] pairs = {
			{Blocks.OAK_SLAB.defaultBlockState(), Blocks.STONE_SLAB.defaultBlockState()},
			{Blocks.BRICK_SLAB.defaultBlockState(), Blocks.BIRCH_SLAB.defaultBlockState()},
			{Blocks.CHERRY_SLAB.defaultBlockState(), Blocks.QUARTZ_SLAB.defaultBlockState()},
			{Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState(), Blocks.SPRUCE_SLAB.defaultBlockState()},
			{Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState(), Blocks.PRISMARINE_BRICK_SLAB.defaultBlockState()},
			{Blocks.SANDSTONE_SLAB.defaultBlockState(), Blocks.DARK_OAK_SLAB.defaultBlockState()},
			{Blocks.BLACKSTONE_SLAB.defaultBlockState(), Blocks.MANGROVE_SLAB.defaultBlockState()},
		};
		build(level -> {
			for (int i = 0; i < pairs.length; i++) {
				for (int h = 0; h < 2; h++) {
					BlockPos pos = new BlockPos(ox - 3 + i, Y + h, 0);
					BlockState[] pair = pairs[(i + h * 3) % pairs.length];
					level.setBlock(pos, pair[0].setValue(SlabBlock.TYPE, SlabType.BOTTOM), 3);
					MixedSlabs.merge(level, pos, pair[0], pair[1]);
				}
			}
			level.setBlock(new BlockPos(ox, Y, 2), Blocks.ACACIA_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM), 3);
		});
		// place one for real: a stone brick slab on top of an acacia slab
		run("gamemode survival @a");
		run("clear @a");
		run("item replace entity @a weapon.mainhand with minecraft:stone_brick_slab 4");
		tp(ox, Y, 3, 180, 60);
		aimAt(new BlockPos(ox, Y, 2));
		this.context.getInput().pressMouse(MOUSE_RIGHT);
		this.context.waitTicks(4);
		boolean mixed = awaitServer(s -> s.overworld().getBlockState(new BlockPos(ox, Y, 2)).is(CCBlocks.MIXED_SLAB), 80);
		check(mixed, "a different slab placed on a slab should share the block");
		shot("23_mixed_slabs", new Vec3(ox + 0.5, Y + 2.6, 6.2), new Vec3(ox + 0.5, Y + 0.9, 0.5));
	}

	private void heldTorch() {
		int ox = origin();
		run("time set 18000");
		build(level -> {
			for (int x = -4; x <= 4; x++) {
				for (int z = -4; z <= 4; z++) {
					for (int y = -1; y <= 4; y++) {
						boolean shell = Math.abs(x) == 4 || Math.abs(z) == 4 || y == -1 || y == 4;
						level.setBlock(new BlockPos(ox + x, Y + y, z), shell ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
					}
				}
			}
			level.setBlock(new BlockPos(ox - 2, Y, -3), Blocks.CHEST.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox + 2, Y, -3), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
			level.setBlock(new BlockPos(ox + 3, Y, -1), Blocks.IRON_ORE.defaultBlockState(), 3);
		});
		run("gamemode survival @a");
		run("clear @a");
		run("item replace entity @a weapon.mainhand with minecraft:iron_pickaxe");
		run("item replace entity @a weapon.offhand with minecraft:torch");
		tp(ox, Y, 2, 180, 10);
		this.context.waitTicks(30);
		boolean light = this.server.computeOnServer(s -> dev.cluttercraft.gameplay.HeldLights.hasLight(s.getPlayerList().getPlayers().getFirst()));
		check(light, "a torch in the off hand should light the area");
		save("24_held_torch");
		run("clear @a");
		this.context.waitTicks(4);
		run("time set 6000");
	}

	private void sketchbook() {
		run("gamemode creative @a");
		run("clear @a");
		tp(origin(), Y, 0, 0, 0);
		this.server.runOnServer(s -> {
			ItemStack book = new ItemStack(CCItems.SKETCHBOOK);
			book.set(CCComponents.SKETCH, new Sketch(List.of(drawing())));
			s.getPlayerList().getPlayers().getFirst().setItemInHand(InteractionHand.MAIN_HAND, book);
		});
		this.context.waitTicks(5);
		this.context.getInput().pressMouse(MOUSE_RIGHT);
		this.context.waitTicks(10);
		boolean open = this.context.computeOnClient(minecraft -> minecraft.gui.screen() instanceof dev.cluttercraft.client.SketchbookScreen);
		check(open, "using the sketchbook should open the paint screen");
		this.context.runOnClient(minecraft -> {
			if (minecraft.gui.screen() instanceof dev.cluttercraft.client.SketchbookScreen screen) {
				screen.setColor(24);
				screen.setTool(dev.cluttercraft.client.SketchbookScreen.Tool.PENCIL);
				screen.paintPixel(3, 3, dev.cluttercraft.client.SketchbookScreen.Tool.PENCIL);
			}
		});
		this.context.getInput().setCursorPos(8, 8);
		this.context.waitTicks(4);
		save("25_sketchbook");
		closeScreen();
		this.context.waitTicks(4);
		boolean saved = awaitServer(s -> {
			var pages = s.getPlayerList().getPlayers().getFirst().getMainHandItem().getOrDefault(CCComponents.SKETCH, Sketch.EMPTY).pages();
			return !pages.isEmpty() && pages.getFirst().charAt(3 * Sketch.SIZE + 3) == Sketch.ALPHABET.charAt(24);
		}, 80);
		check(saved, "the drawing should be saved into the item when the screen closes");
		run("clear @a");
	}

	private void cryingObsidian() {
		int ox = origin();
		build(level -> {
			for (int x = -1; x <= 1; x++) {
				for (int y = 0; y < 3; y++) {
					level.setBlock(new BlockPos(ox + x, Y + y, -2), (x == 0 && y == 1) ? Blocks.CRYING_OBSIDIAN.defaultBlockState()
						: Blocks.OBSIDIAN.defaultBlockState(), 3);
				}
			}
		});
		this.context.runOnClient(minecraft -> minecraft.options.showSubtitles().set(true));
		run("gamemode survival @a");
		run("clear @a");
		run("item replace entity @a weapon.mainhand with minecraft:diamond_pickaxe");
		tp(ox, Y, 0, 180, 0);
		this.context.getInput().lookAt(new BlockPos(ox, Y + 1, -2));
		this.context.waitTicks(5);
		this.context.getInput().holdMouse(MOUSE_LEFT);
		this.context.waitTicks(40);
		save("26_crying_obsidian");
		this.context.getInput().releaseMouse(MOUSE_LEFT);
		this.context.runOnClient(minecraft -> minecraft.options.showSubtitles().set(false));
	}

	// ------------------------------------------------------------------ helpers

	private static String drawing() {
		char[] px = new char[Sketch.PIXELS];
		for (int y = 0; y < Sketch.SIZE; y++) {
			for (int x = 0; x < Sketch.SIZE; x++) {
				int c = y < 10 ? 17 : 18;
				if (Math.hypot(x - 24.5, y - 6.5) <= 3.6) {
					c = Math.hypot(x - 24.5, y - 6.5) <= 2 ? 25 : 24;
				}
				double hill = 21 + 3 * Math.sin(x / 5.0);
				if (y >= hill) {
					c = y < hill + 1 ? 14 : (y < hill + 4 ? 13 : 12);
				}
				if (x >= 5 && x <= 14 && y >= 15 && y <= 24) {
					c = 9;
				}
				if (y >= 10 && y <= 14 && Math.abs(x - 9.5) <= (y - 9.5)) {
					c = 20;
				}
				if (x >= 8 && x <= 10 && y >= 20 && y <= 24) {
					c = 7;
				}
				if (x >= 12 && x <= 13 && y >= 17 && y <= 18) {
					c = 17;
				}
				if (x >= 22 && x <= 23 && y >= 17 && y <= 24) {
					c = 8;
				}
				if (Math.hypot(x - 22.5, y - 14.5) <= 3.8) {
					c = (x + y) % 3 == 0 ? 11 : 28;
				}
				px[y * Sketch.SIZE + x] = Sketch.ALPHABET.charAt(c);
			}
		}
		return new String(px);
	}

	private static void placeBag(ServerLevel level, DyeColor color, BlockPos foot, Direction facing) {
		BlockState state = CCBlocks.SLEEPING_BAGS.get(color).defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
		level.setBlock(foot, state.setValue(BedBlock.PART, BedPart.FOOT), 3);
		level.setBlock(foot.relative(facing), state.setValue(BedBlock.PART, BedPart.HEAD), 3);
	}

	/** Polls the server (it can run behind the client under software rendering) until the condition holds. */
	private boolean awaitServer(java.util.function.Predicate<net.minecraft.server.MinecraftServer> condition, int maxTicks) {
		for (int i = 0; i < maxTicks; i++) {
			if (this.server.computeOnServer(condition::test)) {
				return true;
			}
			this.context.waitTicks(1);
		}
		return this.server.computeOnServer(condition::test);
	}

	/** Points the crosshair at a block and logs what the client actually targets. */
	private void aimAt(BlockPos pos) {
		this.context.getInput().lookAt(pos);
		this.context.waitTicks(4);
		String target = this.context.computeOnClient(minecraft -> minecraft.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit
			? hit.getBlockPos().toShortString() + " " + hit.getDirection() : String.valueOf(minecraft.hitResult));
		ClutterCraft.LOGGER.info("[client-gametest] aiming at {} -> {}", pos.toShortString(), target);
	}

	private void give(ItemStack stack) {
		this.server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().getInventory().add(stack.copy()));
	}

	private interface Scene {
		void run() throws Exception;
	}

	private int origin() {
		return this.sceneIndex * SPACING;
	}

	private void scene(String name, Scene scene) {
		this.sceneIndex++;
		closeScreen();
		try {
			scene.run();
		} catch (Throwable t) {
			ClutterCraft.LOGGER.error("[client-gametest] scene {} failed", name, t);
			this.failures.add(name + ": " + t.getMessage());
			this.context.runOnClient(minecraft -> {
				if (minecraft.gui.screen() != null) {
					minecraft.gui.setScreen(null);
				}
			});
		}
		if (this.server != null) {
			this.context.getInput().releaseShift();
			camera(CameraType.FIRST_PERSON);
			hud(true);
		}
	}

	private void check(boolean condition, String message) {
		if (!condition) {
			ClutterCraft.LOGGER.error("[client-gametest] check failed: {}", message);
			this.failures.add(message);
		} else {
			ClutterCraft.LOGGER.info("[client-gametest] ok: {}", message);
		}
	}

	private void build(Consumer<ServerLevel> action) {
		this.server.runOnServer(s -> action.accept(s.overworld()));
	}

	/** A staged shot: spectator camera at {@code eye} looking at {@code target}, HUD hidden. */
	private void shot(String name, Vec3 eye, Vec3 target) {
		run("gamemode spectator @a");
		run(String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f facing %.2f %.2f %.2f", eye.x, eye.y - 1.62, eye.z, target.x, target.y, target.z));
		this.context.waitTicks(4);
		this.world.getConnection().waitForChunksRender(CHUNK_TIMEOUT);
		this.context.waitTicks(20);
		hud(false);
		this.context.waitTicks(2);
		save(name);
		hud(true);
	}

	private void closeScreen() {
		this.context.runOnClient(minecraft -> {
			if (minecraft.gui.screen() != null) {
				minecraft.gui.setScreen(null);
			}
		});
		this.context.waitTicks(3);
	}

	private void run(String command) {
		this.server.runCommand(command);
	}

	private void hud(boolean visible) {
		this.context.runOnClient(minecraft -> {
			if (minecraft.gui.hud.isHidden() == visible) {
				minecraft.gui.hud.toggle();
			}
		});
	}

	private void camera(CameraType type) {
		this.context.runOnClient(minecraft -> minecraft.options.setCameraType(type));
	}

	private void tp(double x, double y, double z, float yaw, float pitch) {
		run(String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f %.1f %.1f", x + 0.5, y, z + 0.5, yaw, pitch));
		this.context.waitTicks(4); // let the client apply the teleport before waiting for its chunks
		this.world.getConnection().waitForChunksRender(CHUNK_TIMEOUT);
		this.context.waitTicks(2);
	}

	private void save(String name) {
		this.context.runOnClient(minecraft -> minecraft.gui.toastManager().clear());
		this.context.waitTicks(1);
		Path shot = this.context.takeScreenshot(name);
		try {
			Path out = Path.of("build/clutter-craft-screenshots").toAbsolutePath();
			Files.createDirectories(out);
			Files.copy(shot, out.resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
			ClutterCraft.LOGGER.info("[client-gametest] screenshot {} -> {}", name, out.resolve(name + ".png"));
		} catch (Exception e) {
			ClutterCraft.LOGGER.warn("[client-gametest] could not copy {}: {}", shot, e.toString());
		}
	}
}
