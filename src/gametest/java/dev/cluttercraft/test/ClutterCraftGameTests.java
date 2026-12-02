package dev.cluttercraft.test;

import dev.cluttercraft.block.FortBlanketBlock;
import dev.cluttercraft.block.MilkCauldronBlock;
import dev.cluttercraft.block.PlacedStewBlock;
import dev.cluttercraft.block.SheetedBedBlock;
import dev.cluttercraft.block.SifterBlockEntity;
import dev.cluttercraft.entity.MilkArrow;
import dev.cluttercraft.entity.ThrownMilkSplash;
import dev.cluttercraft.entity.ThrownWeapon;
import dev.cluttercraft.gameplay.AnvilRepair;
import dev.cluttercraft.gameplay.BedSheets;
import dev.cluttercraft.gameplay.CakeStacking;
import dev.cluttercraft.gameplay.CoopMining;
import dev.cluttercraft.gameplay.CryingObsidian;
import dev.cluttercraft.gameplay.CushionForts;
import dev.cluttercraft.gameplay.EasyRedstone;
import dev.cluttercraft.gameplay.HeldLights;
import dev.cluttercraft.gameplay.MinecartTrains;
import dev.cluttercraft.gameplay.MixedSlabs;
import dev.cluttercraft.gameplay.PumpkinCarving;
import dev.cluttercraft.item.FuseMaterial;
import dev.cluttercraft.item.Sketch;
import dev.cluttercraft.item.WeaponFusingRecipe;
import dev.cluttercraft.registry.CCBlockEntities;
import dev.cluttercraft.registry.CCBlocks;
import dev.cluttercraft.registry.CCComponents;
import dev.cluttercraft.registry.CCItems;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.Cushion;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Tests that run inside a real Minecraft server ({@code ./gradlew runGameTest}). Each one checks a
 * promise made in the README: if one fails, the build fails.
 */
public class ClutterCraftGameTests {
	private static ServerPlayer player(GameTestHelper helper, BlockPos relative) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		Vec3 pos = Vec3.atBottomCenterOf(helper.absolutePos(relative));
		player.snapTo(pos.x, pos.y, pos.z);
		player.setGameMode(GameType.SURVIVAL);
		return player;
	}

	private static void done(GameTestHelper helper, ServerPlayer... players) {
		for (ServerPlayer player : players) {
			helper.getLevel().getServer().getPlayerList().remove(player);
		}
		helper.succeed();
	}

	private static BlockHitResult hit(BlockPos pos) {
		return new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
	}

	// ------------------------------------------------------------------ food

	@GameTest(maxTicks = 300)
	public void milkInACauldronSetsIntoCheese(GameTestHelper helper) {
		BlockPos rel = new BlockPos(1, 1, 1);
		helper.setBlock(rel, Blocks.CAULDRON);
		BlockPos pos = helper.absolutePos(rel);
		ServerPlayer player = player(helper, new BlockPos(2, 1, 2));
		ItemStack milk = new ItemStack(Items.MILK_BUCKET);
		player.setItemInHand(InteractionHand.MAIN_HAND, milk);
		CauldronInteractions.EMPTY.get(milk).interact(helper.getLevel().getBlockState(pos), helper.getLevel(), pos, player, InteractionHand.MAIN_HAND, milk);
		helper.assertTrue(helper.getLevel().getBlockState(pos).is(CCBlocks.MILK_CAULDRON), "Milk should fill the cauldron");
		helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "The empty bucket comes back");
		helper.runAfterDelay(MilkCauldronBlock.TOTAL_TICKS + 5, () -> {
			helper.assertTrue(helper.getLevel().getBlockState(pos).is(CCBlocks.CHEESE_CAULDRON),
				"After " + MilkCauldronBlock.TOTAL_TICKS + " ticks (a furnace smelt) it should be cheese");
			helper.getLevel().getBlockState(pos).useWithoutItem(helper.getLevel(), player, hit(pos));
			helper.assertTrue(player.getInventory().contains(new ItemStack(CCItems.CHEESE_BLOCK)), "Using it gives a Cheese Block");
			helper.assertTrue(helper.getLevel().getBlockState(pos).is(Blocks.CAULDRON), "And empties the cauldron");
			done(helper, player);
		});
	}

	@GameTest
	public void placedStewIsEatenFromTheTable(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 1, 1), CCBlocks.PLACED_MUSHROOM_STEW);
		BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
		ServerPlayer player = player(helper, new BlockPos(2, 1, 2));
		player.getFoodData().setFoodLevel(6);
		helper.getLevel().getBlockState(pos).useWithoutItem(helper.getLevel(), player, hit(pos));
		helper.assertTrue(player.getFoodData().getFoodLevel() == 12, "Mushroom stew gives 6 food (got " + player.getFoodData().getFoodLevel() + ")");
		helper.assertTrue(!helper.getLevel().getBlockState(pos).getValue(PlacedStewBlock.FILLED), "The empty bowl stays on the table");
		done(helper, player);
	}

	@GameTest
	public void sneakUseSetsAStewDown(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.SPRUCE_PLANKS);
		BlockPos table = helper.absolutePos(new BlockPos(1, 1, 1));
		ServerPlayer player = player(helper, new BlockPos(1, 1, 3));
		player.setShiftKeyDown(true);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.MUSHROOM_STEW));
		InteractionResult result = player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
			new BlockHitResult(Vec3.atCenterOf(table).add(0, 0.5, 0), Direction.UP, table, false));
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 2, 1)).is(CCBlocks.PLACED_MUSHROOM_STEW),
			"Sneak + use on the table sets the stew down (result " + result + ", sneaking " + player.isSecondaryUseActive() + ")");
		helper.assertTrue(player.getMainHandItem().isEmpty(), "The stew leaves the hand");
		done(helper, player);
	}

	@GameTest
	public void flavouredCakesHaveTheirBonus(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 1, 1), CCBlocks.CHOCOLATE_CAKE);
		BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
		ServerPlayer player = player(helper, new BlockPos(2, 1, 2));
		player.getFoodData().setFoodLevel(10);
		helper.getLevel().getBlockState(pos).useWithoutItem(helper.getLevel(), player, hit(pos));
		helper.assertTrue(player.hasEffect(MobEffects.SPEED), "Chocolate cake gives a sugar rush (Speed)");
		helper.assertTrue(helper.getLevel().getBlockState(pos).getValue(CakeBlock.BITES) == 1, "One slice eaten");
		done(helper, player);
	}

	@GameTest
	public void cakesStackIntoTiers(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.CAKE);
		helper.setBlock(new BlockPos(1, 2, 1), CCBlocks.CHEESECAKE);
		helper.setBlock(new BlockPos(1, 3, 1), CCBlocks.HONEY_CAKE);
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).getValue(CakeStacking.TALL), "The plain cake under a cake becomes a tall tier");
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 2, 1)).getValue(CakeStacking.TALL), "The middle tier is tall too");
		helper.assertTrue(!helper.getBlockState(new BlockPos(1, 3, 1)).getValue(CakeStacking.TALL), "The top tier stays a normal cake");
		helper.setBlock(new BlockPos(1, 3, 1), Blocks.AIR);
		helper.assertTrue(!helper.getBlockState(new BlockPos(1, 2, 1)).getValue(CakeStacking.TALL), "Taking the top off shrinks the tier below");
		helper.succeed();
	}

	// ------------------------------------------------------------------ weapons and tools

	@GameTest
	public void emeraldToolsAreWorthIt(GameTestHelper helper) {
		ItemStack pickaxe = new ItemStack(CCItems.EMERALD_PICKAXE);
		helper.assertTrue(pickaxe.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()), "Emerald mines like diamond (obsidian)");
		helper.assertTrue(pickaxe.getMaxDamage() == 1200, "1200 durability");
		helper.assertTrue(pickaxe.getDestroySpeed(Blocks.STONE.defaultBlockState()) > new ItemStack(Items.DIAMOND_PICKAXE).getDestroySpeed(Blocks.STONE.defaultBlockState()),
			"Faster than diamond");
		helper.assertTrue(ThrownWeapon.weaponDamage(new ItemStack(CCItems.EMERALD_SWORD)) > ThrownWeapon.weaponDamage(new ItemStack(Items.IRON_SWORD)),
			"The sword hits harder than iron");
		helper.assertTrue(new ItemStack(CCItems.EMERALD_SWORD).is(net.minecraft.tags.ItemTags.SWORDS), "It is a real sword (enchantments)");
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void crossbowShootsTridentsAndSwords(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		ServerPlayer player = player(helper, new BlockPos(2, 1, 2));
		ItemStack crossbow = new ItemStack(Items.CROSSBOW);
		player.setItemInHand(InteractionHand.MAIN_HAND, crossbow);
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TRIDENT));
		helper.assertTrue(player.getProjectile(crossbow).is(Items.TRIDENT), "A trident in the off hand is the crossbow's ammo");

		crossbow.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.ofNonEmpty(List.of(new ItemStack(Items.TRIDENT))));
		((net.minecraft.world.item.CrossbowItem) Items.CROSSBOW).performShooting(level, player, InteractionHand.MAIN_HAND, crossbow, 3.15F, 0.0F, null);
		crossbow.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.ofNonEmpty(List.of(new ItemStack(Items.DIAMOND_SWORD))));
		((net.minecraft.world.item.CrossbowItem) Items.CROSSBOW).performShooting(level, player, InteractionHand.MAIN_HAND, crossbow, 3.15F, 0.0F, null);
		AABB around = player.getBoundingBox().inflate(8);
		helper.assertTrue(!level.getEntitiesOfClass(ThrownTrident.class, around).isEmpty(), "The crossbow fires a real trident");
		helper.assertTrue(!level.getEntitiesOfClass(ThrownWeapon.class, around, w -> w.weapon().is(Items.DIAMOND_SWORD)).isEmpty(),
			"...and a diamond sword");
		level.getEntitiesOfClass(ThrownTrident.class, around.inflate(64)).forEach(e -> e.discard());
		level.getEntitiesOfClass(ThrownWeapon.class, around.inflate(64)).forEach(e -> e.discard());
		done(helper, player);
	}

	@GameTest(maxTicks = 100)
	public void stuckTridentsAreSolid(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.STONE);
		ThrownTrident trident = new ThrownTrident(helper.getLevel(), helper.absolutePos(new BlockPos(1, 4, 1)).getX() + 0.5,
			helper.absolutePos(new BlockPos(1, 4, 1)).getY(), helper.absolutePos(new BlockPos(1, 4, 1)).getZ() + 0.5, new ItemStack(Items.TRIDENT));
		trident.setDeltaMovement(0, -1.5, 0);
		helper.getLevel().addFreshEntity(trident);
		helper.assertTrue(!trident.canBeCollidedWith(null), "A flying trident is not solid");
		helper.succeedWhen(() -> {
			helper.assertTrue(trident.canBeCollidedWith(null), "A trident stuck in a block has a collision box");
			trident.discard();
		});
	}

	@GameTest
	public void weaponFusingAddsTheMineralsPerk(GameTestHelper helper) {
		ItemStack sword = new ItemStack(Items.IRON_SWORD);
		CraftingInput grid = CraftingInput.of(3, 3, new ArrayList<>(List.of(sword, new ItemStack(Items.DIAMOND), ItemStack.EMPTY, ItemStack.EMPTY,
			ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY)));
		helper.assertTrue(WeaponFusingRecipe.INSTANCE.matches(grid, helper.getLevel()), "Iron sword + diamond is a fusing recipe");
		ItemStack fused = WeaponFusingRecipe.INSTANCE.assemble(grid);
		helper.assertTrue(fused.get(CCComponents.FUSED_MATERIAL) != null, "The result remembers the fused mineral");
		helper.assertTrue(ThrownWeapon.weaponDamage(fused) == ThrownWeapon.weaponDamage(sword) + 1.0F, "Diamond adds +1 attack damage");
		ItemStack refused = WeaponFusingRecipe.fuse(fused, FuseMaterial.GOLD);
		helper.assertTrue(ThrownWeapon.weaponDamage(refused) == ThrownWeapon.weaponDamage(sword), "Fusing again replaces the old perk");
		helper.succeed();
	}

	// ------------------------------------------------------------------ milk

	@GameTest
	public void splashMilkClearsEffects(GameTestHelper helper) {
		Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
		zombie.addEffect(new MobEffectInstance(MobEffects.SPEED, 600));
		zombie.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 600));
		ThrownMilkSplash milk = new ThrownMilkSplash(dev.cluttercraft.registry.CCEntities.MILK_SPLASH, helper.getLevel());
		milk.setPos(zombie.position());
		milk.splash(helper.getLevel());
		helper.assertTrue(zombie.getActiveEffects().isEmpty(), "Every effect is gone");
		zombie.discard();
		helper.succeed();
	}

	@GameTest(maxTicks = 60)
	public void milkArrowsClearEffects(GameTestHelper helper) {
		Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(1, 1, 3));
		zombie.setNoAi(true);
		zombie.addEffect(new MobEffectInstance(MobEffects.SPEED, 600));
		Vec3 from = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 2, 0)));
		MilkArrow arrow = new MilkArrow(helper.getLevel(), from.x, from.y, from.z, new ItemStack(CCItems.MILK_ARROW), null);
		arrow.setDeltaMovement(0, 0, 1.5);
		helper.getLevel().addFreshEntity(arrow);
		helper.succeedWhen(() -> {
			helper.assertTrue(zombie.getActiveEffects().isEmpty(), "The milk arrow should wash the effects away");
			zombie.discard();
			arrow.discard();
		});
	}

	// ------------------------------------------------------------------ beds

	@GameTest
	public void sleepingBagsNeverSetTheSpawnPoint(GameTestHelper helper) {
		Block bag = CCBlocks.SLEEPING_BAGS.get(net.minecraft.world.item.DyeColor.RED);
		var rule = ((dev.cluttercraft.block.SleepingBagBlock) bag).getBedRule(helper.getLevel(), helper.absolutePos(BlockPos.ZERO));
		helper.assertTrue(!rule.canSetSpawn(helper.getLevel()), "A sleeping bag never sets the respawn point");
		helper.assertTrue(!rule.destroyOnUse(), "And never explodes");
		helper.succeed();
	}

	@GameTest
	public void bannersBecomeBedSheets(GameTestHelper helper) {
		BlockState foot = Blocks.BED.pick(net.minecraft.world.item.DyeColor.BLUE).defaultBlockState()
			.setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, BedPart.FOOT);
		helper.setBlock(new BlockPos(1, 1, 1), foot);
		helper.setBlock(new BlockPos(1, 1, 2), foot.setValue(BedBlock.PART, BedPart.HEAD));
		ServerPlayer player = player(helper, new BlockPos(3, 1, 1));
		ItemStack banner = new ItemStack(Items.BANNER.pick(net.minecraft.world.item.DyeColor.YELLOW));
		BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
		helper.assertTrue(BedSheets.applySheet(helper.getLevel(), pos, banner, player), "The banner is spread over the bed");
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).is(CCBlocks.SHEETED_BED)
			&& helper.getBlockState(new BlockPos(1, 1, 2)).is(CCBlocks.SHEETED_BED), "Both halves wear the sheet");
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).getValue(SheetedBedBlock.COLOR) == net.minecraft.world.item.DyeColor.BLUE,
			"The bed keeps its colour");
		helper.assertTrue(!SheetedBedBlock.sheet(helper.getLevel(), pos).banner().isEmpty(), "The block entity holds the banner");
		BedSheets.removeSheet(helper.getLevel(), pos, player);
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).is(Blocks.BED.pick(net.minecraft.world.item.DyeColor.BLUE)), "Shears give back the plain bed");
		helper.assertTrue(player.getInventory().countItem(Items.BANNER.pick(net.minecraft.world.item.DyeColor.YELLOW)) == 1, "...and the banner");
		done(helper, player);
	}

	// ------------------------------------------------------------------ mechanics

	@GameTest
	public void twoMinersBreakBlocksTwiceAsFast(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.STONE);
		BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
		ServerPlayer player = player(helper, new BlockPos(2, 1, 2));
		float alone = helper.getLevel().getBlockState(pos).getDestroyProgress(player, helper.getLevel(), pos);
		Zombie helperMiner = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(0, 1, 1));
		CoopMining.onProgress(helper.getLevel(), helperMiner.getId(), pos, 2);
		float together = helper.getLevel().getBlockState(pos).getDestroyProgress(player, helper.getLevel(), pos);
		helper.assertTrue(Math.abs(together - alone * 2) < 1.0E-5F, "Two miners: twice as fast (" + alone + " -> " + together + ")");
		CoopMining.onProgress(helper.getLevel(), helperMiner.getId(), pos, -1);
		float after = helper.getLevel().getBlockState(pos).getDestroyProgress(player, helper.getLevel(), pos);
		helper.assertTrue(after == alone, "Back to normal when the other miner stops");
		helperMiner.discard();
		done(helper, player);
	}

	@GameTest(maxTicks = 120)
	public void chainedMinecartsPullEachOther(GameTestHelper helper) {
		for (int z = 0; z < 12; z++) {
			helper.setBlock(new BlockPos(1, 0, z), Blocks.STONE);
			helper.setBlock(new BlockPos(1, 1, z), Blocks.RAIL);
		}
		AbstractMinecart front = (AbstractMinecart) helper.spawn(EntityTypes.MINECART, new BlockPos(1, 1, 3));
		AbstractMinecart back = (AbstractMinecart) helper.spawn(EntityTypes.MINECART, new BlockPos(1, 1, 1));
		helper.assertTrue(MinecartTrains.chain(helper.getLevel(), front, back), "Chaining two carts works");
		helper.assertTrue(!MinecartTrains.chain(helper.getLevel(), back, front), "...but not into a loop");
		double startZ = back.getZ();
		helper.runAfterDelay(2, () -> front.setDeltaMovement(0, 0, 0.6));
		helper.succeedWhen(() -> {
			helper.assertTrue(back.getZ() > startZ + 2.0, "The back cart is pulled along (moved " + (back.getZ() - startZ) + ")");
			helper.assertTrue(back.distanceTo(front) < 4.0, "and stays close behind");
			front.discard();
			back.discard();
		});
	}

	@GameTest(maxTicks = 40)
	public void beaconMakesTheSulfurCubeADiscoBall(GameTestHelper helper) {
		SulfurCube cube = helper.spawn(EntityTypes.SULFUR_CUBE, new BlockPos(2, 1, 2));
		cube.setNoAi(true);
		cube.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.BEACON));
		helper.succeedWhen(() -> {
			BlockPos light = cube.getAttached(dev.cluttercraft.registry.CCAttachments.DISCO_LIGHT);
			helper.assertTrue(light != null && helper.getLevel().getBlockState(light).is(Blocks.LIGHT), "The disco cube lights the room");
			cube.discard();
		});
	}

	@GameTest
	public void cushionsStackIntoSolidWalls(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 0, 1), Blocks.STONE);
		ServerLevel level = helper.getLevel();
		Cushion base = EntityTypes.CUSHION.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
		base.snapTo(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 1, 1))), 0, 0);
		level.addFreshEntity(base);
		ServerPlayer player = player(helper, new BlockPos(3, 1, 1));
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CUSHION.pick(net.minecraft.world.item.DyeColor.RED), 4));
		CushionForts.stack(base, player, InteractionHand.MAIN_HAND);
		CushionForts.stack(base, player, InteractionHand.MAIN_HAND);
		List<Cushion> stack = level.getEntitiesOfClass(Cushion.class, base.getBoundingBox().expandTowards(0, 1, 0));
		helper.assertTrue(stack.size() == 3, "Two cushions stacked on the first (found " + stack.size() + ")");
		helper.assertTrue(stack.stream().allMatch(Cushion::survives), "Cushions rest on each other: "
			+ stack.stream().map(c -> String.format("y=%.3f box=%.3f..%.3f survives=%s", c.getY(), c.getBoundingBox().minY, c.getBoundingBox().maxY,
				c.survives())).toList());
		helper.assertTrue(base.canBeCollidedWith(player), "Cushions are solid");
		stack.forEach(Cushion::discard);
		done(helper, player);
	}

	@GameTest
	public void fortBlanketsHangFromSupports(GameTestHelper helper) {
		helper.setBlock(new BlockPos(0, 1, 1), Blocks.OAK_PLANKS);
		Block blanket = CCBlocks.FORT_BLANKETS.get(net.minecraft.world.item.DyeColor.BLUE);
		for (int x = 0; x <= FortBlanketBlock.MAX_SPAN; x++) {
			helper.setBlock(new BlockPos(x, 2, 1), blanket.defaultBlockState().setValue(FortBlanketBlock.SPAN, x));
		}
		BlockPos far = helper.absolutePos(new BlockPos(FortBlanketBlock.MAX_SPAN, 2, 1));
		helper.assertTrue(FortBlanketBlock.span(helper.getLevel(), far) == FortBlanketBlock.MAX_SPAN, "Six blankets away it still holds");
		BlockPos tooFar = helper.absolutePos(new BlockPos(FortBlanketBlock.MAX_SPAN + 1, 2, 1));
		helper.assertTrue(FortBlanketBlock.span(helper.getLevel(), tooFar) > FortBlanketBlock.MAX_SPAN, "Seven away would fall");
		helper.succeed();
	}

	@GameTest
	public void easyRedstoneExplainsParts(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 0, 1), Blocks.STONE);
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.REPEATER);
		String text = EasyRedstone.describe(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 1))).getString();
		helper.assertTrue(text.contains("Signal 0/15") && text.contains("delay"), "Repeater hint: " + text);
		helper.assertTrue(EasyRedstone.describe(helper.getLevel(), helper.absolutePos(new BlockPos(1, 0, 1))) == null, "Stone has no hint");
		ServerPlayer player = player(helper, new BlockPos(2, 1, 2));
		helper.assertTrue(!EasyRedstone.isOn(player), "Easy Redstone is optional (off by default)");
		EasyRedstone.set(player, true);
		helper.assertTrue(EasyRedstone.isOn(player), "...and can be switched on");
		done(helper, player);
	}

	@GameTest
	public void sifterFindsThingsInGravel(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 1, 1), CCBlocks.SIFTER);
		BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
		int found = 0;
		boolean flint = false;
		for (int i = 0; i < 60; i++) {
			List<ItemStack> finds = SifterBlockEntity.roll(helper.getLevel(), pos, Identifier.withDefaultNamespace("gravel"));
			found += finds.size();
			flint |= finds.stream().anyMatch(s -> s.is(Items.FLINT));
		}
		helper.assertTrue(found > 20 && flint, "Gravel should give flint and other finds (" + found + " in 60)");
		SifterBlockEntity sifter = helper.getLevel().getBlockEntity(pos, CCBlockEntities.SIFTER).orElseThrow();
		helper.assertTrue(sifter.insert(new ItemStack(Items.GRAVEL, 16), false) == 16, "It takes a stack of gravel");
		helper.assertTrue(!sifter.canPlaceItem(0, new ItemStack(Items.STONE)), "...but not stone");
		helper.succeed();
	}

	@GameTest
	public void ironIngotsRepairAnvils(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.DAMAGED_ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.EAST));
		ServerPlayer player = player(helper, new BlockPos(2, 1, 2));
		ItemStack iron = new ItemStack(Items.IRON_INGOT, 8);
		BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
		helper.assertTrue(AnvilRepair.repair(player, helper.getLevel(), pos, iron), "Damaged -> chipped");
		helper.assertTrue(AnvilRepair.repair(player, helper.getLevel(), pos, iron), "Chipped -> new");
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).is(Blocks.ANVIL), "The anvil is like new");
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).getValue(AnvilBlock.FACING) == Direction.EAST, "Facing kept");
		helper.assertTrue(iron.isEmpty(), "4 ingots per stage");
		done(helper, player);
	}

	@GameTest(maxTicks = 80)
	public void gunpowderTrailsLightTnt(GameTestHelper helper) {
		for (int x = 0; x < 5; x++) {
			helper.setBlock(new BlockPos(x, 0, 1), Blocks.STONE);
		}
		for (int x = 0; x < 4; x++) {
			helper.setBlock(new BlockPos(x, 1, 1), CCBlocks.GUNPOWDER_TRAIL);
		}
		helper.setBlock(new BlockPos(4, 1, 1), Blocks.TNT);
		BlockState first = helper.getBlockState(new BlockPos(0, 1, 1));
		helper.assertTrue(first.getValue(dev.cluttercraft.block.GunpowderTrailBlock.EAST), "Trails link up like redstone dust");
		dev.cluttercraft.block.GunpowderTrailBlock.ignite(helper.getLevel(), helper.absolutePos(new BlockPos(0, 1, 1)), first);
		helper.succeedWhen(() -> {
			List<PrimedTnt> tnt = helper.getLevel().getEntitiesOfClass(PrimedTnt.class, new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(8));
			helper.assertTrue(!tnt.isEmpty(), "The flame ran along the trail and lit the TNT");
			helper.assertTrue(helper.getBlockState(new BlockPos(2, 1, 1)).isAir(), "The trail burns away");
			tnt.forEach(PrimedTnt::discard);
		});
	}

	@GameTest
	public void shearsCarveNewPumpkinFaces(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.CARVED_PUMPKIN);
		BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
		int faces = PumpkinCarving.carvedCycle().size();
		helper.assertTrue(PumpkinCarving.carve(helper.getLevel(), pos), "Shears carve a new face");
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).is(CCBlocks.CARVED_FACES.get("grin")), "First new face: grin");
		for (int i = 1; i < faces; i++) {
			PumpkinCarving.carve(helper.getLevel(), pos);
		}
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).is(Blocks.CARVED_PUMPKIN), "And around to the classic face");
		helper.succeed();
	}

	@GameTest
	public void twoKindsOfSlabShareABlock(GameTestHelper helper) {
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.OAK_SLAB);
		BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
		MixedSlabs.merge(helper.getLevel(), pos, Blocks.OAK_SLAB.defaultBlockState(), Blocks.STONE_SLAB.defaultBlockState());
		var slabs = helper.getLevel().getBlockEntity(pos, CCBlockEntities.MIXED_SLAB).orElseThrow();
		helper.assertTrue(slabs.bottom().is(Blocks.OAK_SLAB) && slabs.top().is(Blocks.STONE_SLAB), "Oak below, stone on top");
		helper.assertTrue(slabs.top().getValue(SlabBlock.TYPE) == SlabType.TOP, "The top slab is a top half");
		ServerPlayer player = player(helper, new BlockPos(3, 1, 3));
		player.setGameMode(GameType.CREATIVE);
		MixedSlabs.breakHalf(helper.getLevel(), pos, player, true);
		helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).is(Blocks.OAK_SLAB), "Breaking the top half leaves the oak slab");
		done(helper, player);
	}

	@GameTest
	public void heldTorchesLightTheWay(GameTestHelper helper) {
		ServerPlayer player = player(helper, new BlockPos(2, 1, 2));
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH));
		HeldLights.update(player);
		BlockPos eye = BlockPos.containing(player.getEyePosition());
		helper.assertTrue(helper.getLevel().getBlockState(eye).is(Blocks.LIGHT), "A torch in the off hand lights up the player's spot");
		player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
		HeldLights.update(player);
		helper.assertTrue(helper.getLevel().getBlockState(eye).isAir(), "Putting it away takes the light away");
		done(helper, player);
	}

	@GameTest
	public void cryingObsidianSobsWhenHit(GameTestHelper helper) {
		helper.assertTrue(Blocks.CRYING_OBSIDIAN.defaultBlockState().getSoundType().getHitSound() == CryingObsidian.SOB, "Pickaxe hits sob");
		helper.assertTrue(Blocks.CRYING_OBSIDIAN.defaultBlockState().getSoundType().getBreakSound()
			== Blocks.OBSIDIAN.defaultBlockState().getSoundType().getBreakSound(), "Breaking still sounds like obsidian");
		helper.succeed();
	}

	@GameTest
	public void siftWaterKnowsWhatThingsAreMadeOf(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		List<ItemStack> chestplate = dev.cluttercraft.gameplay.SiftWater.breakDown(level, new ItemStack(Items.COPPER_CHESTPLATE));
		helper.assertTrue(chestplate != null && chestplate.size() == 1 && chestplate.getFirst().is(Items.COPPER_INGOT)
			&& chestplate.getFirst().getCount() == 8, "Copper Chestplate -> 8 Copper Ingots (got " + chestplate + ")");
		List<ItemStack> block = dev.cluttercraft.gameplay.SiftWater.breakDown(level, new ItemStack(Items.IRON_BLOCK));
		helper.assertTrue(block != null && block.getFirst().is(Items.IRON_INGOT) && block.getFirst().getCount() == 9, "Iron Block -> 9 Iron Ingots");
		ItemStack worn = new ItemStack(Items.COPPER_HELMET);
		worn.setDamageValue(worn.getMaxDamage() / 2);
		List<ItemStack> half = dev.cluttercraft.gameplay.SiftWater.breakDown(level, worn);
		helper.assertTrue(half != null && half.getFirst().getCount() == 2, "A half-worn Copper Helmet gives back 2 of its 5 ingots (got " + half + ")");
		helper.assertTrue(dev.cluttercraft.gameplay.SiftWater.breakDown(level, new ItemStack(Items.IRON_INGOT)) == null, "Raw materials stay as they are");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void armourThrownInSiftWaterTurnsBackIntoIngots(GameTestHelper helper) {
		for (int x = 0; x < 3; x++) {
			for (int z = 0; z < 3; z++) {
				helper.setBlock(new BlockPos(x, 1, z), dev.cluttercraft.registry.CCFluids.SIFT_WATER_BLOCK);
			}
		}
		Vec3 drop = Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 2, 1)));
		ItemEntity chestplate = new ItemEntity(helper.getLevel(), drop.x, drop.y, drop.z, new ItemStack(Items.COPPER_CHESTPLATE));
		helper.getLevel().addFreshEntity(chestplate);
		helper.succeedWhen(() -> {
			List<ItemEntity> items = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(6));
			int ingots = items.stream().filter(i -> i.getItem().is(Items.COPPER_INGOT)).mapToInt(i -> i.getItem().getCount()).sum();
			helper.assertTrue(chestplate.isRemoved() && ingots == 8, "The chestplate should dissolve into 8 copper ingots (" + ingots + ")");
			items.forEach(ItemEntity::discard);
		});
	}

	@GameTest
	public void sketchbooksKeepOnlyValidPages(GameTestHelper helper) {
		String drawn = "1".repeat(Sketch.PIXELS);
		Sketch sketch = Sketch.sanitize(List.of(drawn, "not a page", Sketch.blankPage()));
		helper.assertTrue(sketch.pages().size() == 3 && sketch.pages().get(1).equals(Sketch.blankPage()), "A broken page is blanked out");
		helper.assertTrue(sketch.drawnPages() == 1, "One drawn page");
		helper.succeed();
	}
}
