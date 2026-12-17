# Minecraft 26.5: Clutter Craft

<div align="center">
<img src="docs/cover.png" alt="Clutter Craft: placed food, cheese, tiered cakes, cushion forts, bed sheets and more, in the real game">

### Update 26.5: the crafting update that uses what is already lying around

**New recipes, new items and new uses for the things every world is full of.**
</div>

> Fan project made by the community. It is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft. All art and code in this repository are original.

Clutter Craft is an add-on for **Minecraft Java Edition 26.3** (Fabric) shaped like a full update. It does not invent a new dimension or a new boss: it takes the stews, cakes, cauldrons, beds, banners, cushions, tridents, minecarts, emeralds and redstone that every survival world already has, and gives them the uses players have been asking for. A bowl of soup you can put on a table. Milk that turns into cheese. A crossbow that fires your spear. A pillow fort.

It runs. This repository compiles, produces a playable `.jar`, and every promise below is checked by tests inside a real Minecraft server and a real Minecraft client.

## What's new in 26.5

| # | Inclusion | What it does |
|---|---|---|
| 1 | **Placeable food** | Sneak + use a Mushroom Stew, Beetroot Soup, Rabbit Stew, Pumpkin Pie or an empty Bowl to set it down like a block. Use it to eat it at the table; the pie goes four slices at a time and empty bowls stay behind. |
| 2 | **Cheese** | Empty a Milk Bucket into a cauldron and wait 10 seconds (exactly one furnace smelt): the milk curdles in four stages and sets into a **Cheese Block**. Cut it into **Cheese Slices**. |
| 3 | **Flavoured cakes** | Chocolate, Carrot, Sweet Berry, Glow Berry, Honey and **Cheesecake**: the extra ingredient in the recipe decides the cake, and every slice has a bonus (Speed, Night Vision, Regeneration, Glowing, Absorption + cures Poison, extra food). |
| 4 | **Tiered cakes** | Place a cake on top of a cake (any flavour, the plain cake too): the one below grows into a full tier, so stacks read as one tall layered cake. |
| 5 | **Emerald gear** | Sword, Pickaxe, Axe, Shovel, Hoe and **Spear** made of emeralds: diamond-level mining, faster than diamond, 1,200 durability and the best enchantability of any material. |
| 6 | **Crossbow loads any weapon** | Hold a trident, a spear, a sword, an axe or a mace in your off hand and the crossbow loads and fires it. Tridents fly as real tridents; everything else hits for the weapon's own damage + 2. |
| 7 | **Climbable tridents** | A trident (or any fired weapon) stuck in a block has a real collision box: stand on it, build trident ladders. Sneak into it to pull it out. |
| 8 | **Minecart trains** | Use an Iron Chain on a minecart, then on the one behind it: they are chained. Push, power or ride the first cart and the whole train follows. Shears unchain. |
| 9 | **Splash Potion of Milk** | Throw it: everyone in the splash loses all potion effects, like drinking milk. |
| 10 | **Milk Arrow** | Whoever it hits loses all potion effects. Fired from bows, crossbows and dispensers. |
| 11 | **Sleeping Bags** | 16 colours. Skip the night like a bed, but they **never set your spawn point** and never explode. Sneak + use with an empty hand rolls the bag back up. |
| 12 | **Bed sheets** | Use a banner on a bed: its pattern is spread over the mattress as a sheet. The bed keeps its colour, rules and spawn point. Shears give the banner back. |
| 13 | **Co-op mining** | Two players mining the same block break it twice as fast (each extra miner adds +100%, up to 4). |
| 14 | **Disco Cube** | Feed a **Beacon** to a Sulfur Cube: it lights up the room, sweeps coloured light beams around and plays a tune. |
| 15 | **Cushion forts** | The game's own cushions now stack (up to 8 high), are solid, and make every landing soft. **Fort Blankets** (16 colours) hang between the stacks as a roof, like scaffolding. And a cushion in hand starts a pillow fight: big knockback, no damage. |
| 16 | **Easy Redstone** *(optional)* | `/easyredstone` or the *Redstone for Beginners* book: look at any redstone part to see what it is, its signal strength, which way it sends power and a tip. Nothing about redstone itself changes. |
| 17 | **Sifter** | Pour gravel, sand, dirt, mud or soul sand through its grate: it shakes out flint, nuggets, seeds, quartz, sherds and more through the fan. Hopper friendly, and its finds are data-driven per dimension. |
| 18 | **Anvil repair** | Sneak + use 4 Iron Ingots on a Damaged or Chipped Anvil to hammer it back one stage (there is a crafting recipe too). |
| 19 | **Gunpowder trails** | Gunpowder can be poured on the ground like redstone dust. Light it (flint and steel, fire charge, fire, lava, a burning arrow or redstone) and the flame runs along the trail to the TNT. |
| 20 | **Weapon fusing** | Craft any weapon with a second mineral to fuse it in: +damage (diamond, netherite, iron), +attack speed (copper, redstone), +luck (gold, emerald, lapis), +knockback (amethyst) or +sweep (quartz). Enchantments are kept. |
| 21 | **Custom pumpkin faces** | Use shears on a Carved Pumpkin or a Jack o'Lantern to carve a new face: grin, creeper, spooky, happy, fangs, surprised, sleepy. |
| 22 | **Sketchbook** | A book you can draw in: a 32×32 pixel canvas with a palette taken from the game's own materials, pencil, eraser, fill and colour picker, 8 pages. |
| 23 | **Mixed slabs** | Place a slab of one kind on a slab of another kind and they share the block (oak below, stone on top...). Mining takes off only the half you look at. |
| 24 | **Sobbing Crying Obsidian** | Every pickaxe hit on Crying Obsidian makes a short, quiet sob. |
| 25 | **Hand-held light** | A torch or lantern in either hand, the off hand included, lights the area around you without being placed. |

## Every feature, in the real game

> Every image below comes from the real **Minecraft Java Edition 26.3** client running Clutter Craft, with the game in English. They are captured automatically by the in-game client test (`./gradlew runClientGameTest`), which plays each scene with real keyboard and mouse input and checks that the feature really worked. Nothing is edited or mocked up.

<table>
<tr>
<td width="50%"><img src="docs/screenshots/00_title_screen.jpg" alt="Title screen"><br><b>Title screen</b>: Minecraft Java 26.3 <i>(Modded)</i> with Fabric and Clutter Craft loaded.</td>
<td width="50%"><img src="docs/screenshots/01_creative_tab.jpg" alt="Creative tab"><br><b>Creative tab</b>: every new item and block in the <i>Clutter Craft</i> tab.</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/02_inventory.jpg" alt="Survival inventory"><br><b>Survival inventory</b>: the new items, rendered by the game.</td>
<td width="50%"><img src="docs/screenshots/03_placed_food.jpg" alt="Placeable food"><br><b>Placeable food</b>: stews, soups and pies on a table; the one in the front-middle was set down by the test with sneak + use.</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/04_cheese_cauldron.jpg" alt="Cheese"><br><b>Cheese</b>: a cauldron the test just filled with a real Milk Bucket, milk curdling, a cauldron of cheese and Cheese Blocks.</td>
<td width="50%"><img src="docs/screenshots/05_cakes.jpg" alt="Flavoured and tiered cakes"><br><b>Flavoured and tiered cakes</b>: plain, chocolate, carrot, sweet berry, glow berry, honey and cheesecake, plus two tiered cakes.</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/06_emerald_gear.jpg" alt="Emerald gear"><br><b>Emerald gear</b>: sword, pickaxe, axe, shovel, hoe and spear, and an enchanted pickaxe.</td>
<td width="50%"><img src="docs/screenshots/07_crossbow_weapons.jpg" alt="Crossbow loads any weapon"><br><b>Crossbow loads any weapon</b>: a diamond sword, an emerald spear and an iron axe fired from a crossbow, stuck in the wall next to a trident.</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/07_crossbow_loaded.jpg" alt="Loaded with a trident"><br><b>Loaded with a trident</b>: the trident in the off hand is the crossbow's ammo.</td>
<td width="50%"><img src="docs/screenshots/08_trident_parkour.jpg" alt="Climbable tridents"><br><b>Climbable tridents</b>: the player is standing on a trident stuck in the wall (the test checks the height).</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/09_minecart_train.jpg" alt="Minecart train"><br><b>Minecart train</b>: three minecarts linked by iron chains; pushing the first pulls the others (checked).</td>
<td width="50%"><img src="docs/screenshots/10_splash_potion_of_milk.jpg" alt="Splash Potion of Milk"><br><b>Splash Potion of Milk</b>: thrown at three villagers: every effect is gone (checked).</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/11_milk_arrow.jpg" alt="Milk Arrow"><br><b>Milk Arrow</b>: drawn and fired at a villager with effects; they are washed away (checked).</td>
<td width="50%"><img src="docs/screenshots/12_sleeping_bags.jpg" alt="Sleeping Bags"><br><b>Sleeping Bags</b>: a campsite at sunset. They never set the spawn point.</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/13_bed_sheets.jpg" alt="Bed sheets"><br><b>Bed sheets</b>: three banners spread over beds as sheets, next to a plain bed.</td>
<td width="50%"><img src="docs/screenshots/14_coop_mining.jpg" alt="Co-op mining"><br><b>Co-op mining</b>: a friend cracks the same block: the stone broke in about half the time (10–11 ticks instead of 23) (checked).</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/15_disco_cube.jpg" alt="Disco Cube"><br><b>Disco Cube</b>: a Sulfur Cube that swallowed a Beacon lights up a dark room with coloured beams.</td>
<td width="50%"><img src="docs/screenshots/16_cushion_fort.jpg" alt="Cushion fort"><br><b>Cushion fort</b>: walls of stacked cushions with a Fort Blanket roof (all 20 blankets stay up, checked).</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/17_easy_redstone.jpg" alt="Easy Redstone"><br><b>Easy Redstone</b>: looking at a repeater: name, signal, delay, output side and a tip.</td>
<td width="50%"><img src="docs/screenshots/18_sifter.jpg" alt="Sifter"><br><b>Sifter</b>: gravel goes in through the hopper on top, finds come out of the fan.</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/19_anvil_repair.jpg" alt="Anvil repair"><br><b>Anvil repair</b>: sneak + use with iron ingots: the middle anvil went from damaged to chipped (checked).</td>
<td width="50%"><img src="docs/screenshots/20_gunpowder_trail.jpg" alt="Gunpowder trail"><br><b>Gunpowder trail</b>: the flame runs along the trail and primes the TNT (checked).</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/21_weapon_fusing.jpg" alt="Weapon fusing"><br><b>Weapon fusing</b>: a diamond sword fused with netherite: +1.5 attack damage and +0.3 knockback.</td>
<td width="50%"><img src="docs/screenshots/22_pumpkin_faces.jpg" alt="Pumpkin faces"><br><b>Pumpkin faces</b>: the classic face and the seven new ones, carved and lit; the test carved the one on the right with shears.</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/23_mixed_slabs.jpg" alt="Mixed slabs"><br><b>Mixed slabs</b>: two different slabs per block; the front one was placed by the test by hand.</td>
<td width="50%"><img src="docs/screenshots/24_held_torch.jpg" alt="Hand-held light"><br><b>Hand-held light</b>: a dark cobblestone room lit only by the torch in the off hand.</td>
</tr>
<tr>
<td width="50%"><img src="docs/screenshots/25_sketchbook.jpg" alt="Sketchbook"><br><b>Sketchbook</b>: the paint screen with a drawing in the game's palette.</td>
<td width="50%"><img src="docs/screenshots/26_crying_obsidian.jpg" alt="Sobbing Crying Obsidian"><br><b>Sobbing Crying Obsidian</b>: mining it, with subtitles on: <i>Crying Obsidian sobs</i>.</td>
</tr>
</table>

## New: Sift Water

The water for the lakes of the future **Sift dimension**. Throw something into it and it is washed back into the raw materials it was crafted from: a Copper Chestplate comes back out as its Copper Ingots.

<table>
<tr>
<td width="50%"><img src="docs/gallery/27_sift_water_lake.jpg" alt="Items thrown into Sift Water"><br><b>1.</b> Copper armour, an iron block and a golden sword go into a Sift Water pool.</td>
<td width="50%"><img src="docs/gallery/27b_sift_water_after.jpg" alt="Raw materials in Sift Water"><br><b>2.</b> Two seconds later, only raw materials are left in the water.</td>
</tr>
<tr>
<td width="50%"><img src="docs/gallery/27c_sift_water_throw.jpg" alt="Throwing a copper chestplate into Sift Water"><br><b>3.</b> A player throws a Copper Chestplate in by hand...</td>
<td width="50%"><img src="docs/gallery/27d_sift_water_ingots.jpg" alt="Eight copper ingots in the hotbar"><br><b>4.</b> ...and picks it back up as 8 Copper Ingots.</td>
</tr>
</table>

### How it works

An item that stays in Sift Water for **2 seconds** breaks down into the ingredients of its crafting table recipe.

| Thrown in | Comes back out |
|---|---|
| Copper Chestplate | 8 Copper Ingots |
| Full copper armour (helmet, chestplate, leggings, boots) | 24 Copper Ingots |
| Iron Block | 9 Iron Ingots |
| Golden Sword | 2 Gold Ingots + 1 Stick |
| Copper Helmet worn down to half durability | 2 Copper Ingots (half of 5, rounded down) |

- **Worn tools and armour** give back a share that matches their remaining durability, rounded down.
- **Things crafted in batches** break down one full batch at a time: 16 Iron Bars give back 6 Iron Ingots, while a stack of 15 stays as bars.
- **Raw materials are left alone:** ingots, gems, nuggets, dusts, raw ores, logs, planks, wool, sticks, string, leather and similar. The list is the item tag `cluttercraft:sift_raw_materials`, so a data pack can add to it.
- **Only crafting table recipes count.** Smelted or smithed items (such as netherite gear) and mob drops are left alone.
- **What comes out is never broken down again**, so nothing can loop.
- **One limit:** when a recipe accepts any variant (such as any planks), the water gives back the first one. A Wooden Sword made of birch comes back as oak planks.

### Getting Sift Water today

Minecraft 26.3 has no Sift dimension yet. Until it does, craft a **Bucket of Sift Water** (shapeless): **Water Bucket + Flint + Quartz + Iron Nugget**. Pour it like water. It flows, makes new sources the same way water does, puts out fire and you can swim in it. When the Sift dimension arrives, its lakes only need to be made of `cluttercraft:sift_water`.

**More gameplay:** 30 more screenshots, two or three for each feature, are in [`docs/gallery/`](docs/gallery/).

## Recipes

In the grid, each line is a crafting table row and a space is an empty slot.

| Result | Grid | Key |
|---|---|---|
| Flavoured cake | `MXM` / `SES` / `WWW` | M Milk Bucket · X Cocoa Beans, Carrot, Sweet Berries, Glow Berries, Honey Bottle or Cheese Slice · S Sugar · E Egg · W Wheat |
| Cheese Slice ×4 | shapeless | Cheese Block |
| Cheese Block | `SS` / `SS` | S Cheese Slice |
| Splash Potion of Milk ×3 | shapeless | Milk Bucket + 3 Glass Bottles + Gunpowder |
| Milk Arrow ×8 | `AAA` / `AMA` / `AAA` | A Arrow · M Milk Bucket |
| Emerald tools | same shapes as iron tools | Emerald + Stick (the spear: `  X` / ` # ` / `#  `) |
| Sleeping Bag | `WWW` / `LLL` | W Wool of the colour · L Leather |
| Fort Blanket ×2 | `SCS` | S String · C Carpet of the colour |
| Sifter | `I#I` / `IFI` / `ICI` | I Iron Ingot · # Iron Bars · F String · C Copper Ingot |
| Redstone for Beginners | shapeless | Book + Redstone Dust |
| Sketchbook | shapeless | Book + Feather + any Dye |
| Chipped Anvil / Anvil | shapeless | Damaged / Chipped Anvil + 4 Iron Ingots |
| Fused weapon | shapeless | any sword, axe, spear, trident or mace + one Copper, Iron, Gold, Netherite Ingot, Diamond, Emerald, Redstone, Lapis, Quartz or Amethyst |

## Installation

Clutter Craft is a **Fabric** mod for **Minecraft Java Edition**. It does not run on Bedrock Edition (consoles, phones, Windows "Bedrock"), and it does not run with Forge or NeoForge.

### What you need

| Piece | Version | Where to get it |
|---|---|---|
| Minecraft Java Edition | **26.3** | the official Minecraft Launcher |
| Fabric Loader | **0.20.1** or newer | [fabricmc.net/use/installer](https://fabricmc.net/use/installer/) |
| Fabric API | **0.167.0+26.3** (or a newer build for 26.3) | [Modrinth](https://modrinth.com/mod/fabric-api) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| Clutter Craft | **0.1.0** | [`dist/clutter-craft-0.1.0.jar`](dist/clutter-craft-0.1.0.jar) in this repository |
| Java | **25** | already bundled with the official launcher; only needed separately for a dedicated server |

### Single player, step by step

1. **Install Fabric Loader.** Download the Fabric installer, run it, choose the **Client** tab, pick Minecraft **26.3** and Loader **0.20.1** (or newer), and click **Install**. This adds a profile called `fabric-loader-26.3` to the launcher.
2. **Download Fabric API.** On Modrinth or CurseForge, pick the file made for **26.3**. You get a `.jar` file; do not unzip it.
3. **Download Clutter Craft.** Open [`dist/clutter-craft-0.1.0.jar`](dist/clutter-craft-0.1.0.jar) and press **Download raw file**. Do not unzip this one either.
4. **Open the `mods` folder.** In the launcher, go to **Installations**, hover over `fabric-loader-26.3` and click the folder icon; it opens `.minecraft`. Open (or create) the `mods` folder inside it. You can also type the path directly:

   | System | `mods` folder |
   |---|---|
   | Windows | `%appdata%\.minecraft\mods` (paste it in the File Explorer address bar) |
   | macOS | `~/Library/Application Support/minecraft/mods` (Finder: **Go** › **Go to Folder…**) |
   | Linux | `~/.minecraft/mods` |

5. **Copy both `.jar` files** (Fabric API and Clutter Craft) into `mods`. The folder should now hold exactly these two files (plus any other Fabric mods for 26.3 you already use).
6. **Play.** Select the `fabric-loader-26.3` profile in the launcher and press **Play**.
7. **Check that it worked.** Create a world in Creative mode and open the inventory: there is a **Clutter Craft** tab with every new item and block. The recipes are listed in [Recipes](#recipes) above.

### Multiplayer server

1. Download the **Fabric server launcher** for 26.3 from [fabricmc.net/use/server](https://fabricmc.net/use/server/), put it in an empty folder and run it once with Java 25 (`java -Xmx2G -jar <downloaded file>.jar nogui`). Accept the EULA in `eula.txt` and run it again.
2. Put **Fabric API** and **`clutter-craft-0.1.0.jar`** in the server's `mods` folder and restart the server.
3. **Every player needs the same two files** in their own `mods` folder, installed as in *Single player*. The update adds blocks, items and entities, so a client without it cannot join.

### Optional settings

- **Easy Redstone** is off by default. Any player can switch it on for themselves with `/easyredstone on` (and off with `/easyredstone off`), with no cheats needed, or by using the **Redstone for Beginners** book.
- **Language:** everything is translated into English and Brazilian Portuguese; it follows the game's language setting.

### Troubleshooting

| What you see | What to do |
|---|---|
| "Incompatible mods found", mentions **fabric-api** | Fabric API is missing from `mods`, or it is a build for another Minecraft version. Download the one for 26.3. |
| "Incompatible mods found", mentions **minecraft ~26.3** | The profile is not 26.3. Reinstall Fabric Loader for 26.3 and play that profile. |
| The game starts but there is no Clutter Craft tab | You started the plain `Latest release` profile instead of `fabric-loader-26.3`, or the jar was saved as a `.zip` or unzipped. |
| A Java version error | Use the launcher's bundled Java (do not set a custom one in the profile). A server needs Java 25. |
| Two versions of Clutter Craft in `mods` | Keep only one jar. |
| Anything else | Open an [issue](https://github.com/FavoriteDevX/Minecraft-26.5-Clutter-Craft/issues) and attach `.minecraft/logs/latest.log`. |

### Updating or removing

- **To update**, replace the old `clutter-craft-*.jar` in `mods` with the new one.
- **To remove**, delete the jar. **Back up your worlds first:** blocks and items from this update disappear from any world that used them once the mod is gone.

### Building from source (developers)

Requires **JDK 25** and Git.

```bash
git clone https://github.com/FavoriteDevX/Minecraft-26.5-Clutter-Craft.git
cd Minecraft-26.5-Clutter-Craft
./gradlew runClient           # opens the game with the update
./gradlew build               # builds build/libs/clutter-craft-0.1.0.jar and runs the server GameTests
./gradlew runGameTest         # tests inside a real Minecraft server
./gradlew runClientGameTest   # opens the real client, plays every scene and saves the screenshots above
```

On Windows, use `gradlew.bat` instead of `./gradlew`. The built jar goes into `mods` exactly like the one in `dist/`.

### Proven in game, not just on paper

Every promise on this page has a test that runs inside Minecraft (`src/gametest`). Below are the real outputs of this commit's build:

<div align="center">
<img src="docs/execution/build_and_gametests.png" width="720" alt="Build and the 28 GameTests passing on a real Minecraft server">
<br><sub><code>./gradlew build</code> builds the jar and runs the 28 GameTests on a real Minecraft server (they run again in GitHub Actions on every push).</sub>
<br><br>
<img src="docs/execution/client_gametest.png" width="720" alt="The client test playing every scene in the real game">
<br><sub><code>./gradlew runClientGameTest</code> opens the real client, plays each scene with keyboard and mouse, checks the result and saves the screenshots above.</sub>
</div>

## Notes

- **About the "Sift dimension":** Minecraft 26.3 (and the 26.4 pre-releases) has no Sift dimension. The Sifter works in the Overworld, the Nether and the End today, and what it finds is **data-driven per dimension**: `data/cluttercraft/loot_table/sifting/<namespace>/<dimension>/<block>.json` overrides the default table for that dimension (the Nether already has its own gravel table). A future dimension only has to add its tables.
- **About the art:** no Mojang PNG was copied or edited. Every texture is drawn pixel by pixel by [`tools/generate_textures.py`](tools/generate_textures.py) in the game's style. The Cheese Block texture and the Sifter's look follow the reference images supplied for this update. Vanilla textures (pumpkin sides, beds, banners) are only *referenced* by the models, never redistributed. The Crying Obsidian sob reuses vanilla sound files by reference, pitched up.
- All JSON (models, blockstates, recipes, loot tables, tags, translations in English and Brazilian Portuguese) is generated by [`tools/generate_data.py`](tools/generate_data.py).

```
src/main/java/dev/cluttercraft/
  registry/    blocks, items, entities, components, recipes, tags, creative tab
  block/       cauldrons, placed food, cakes, beds, blankets, gunpowder trail, sifter, mixed slab
  entity/      thrown weapons, milk splash, milk arrow
  item/        weapon fusing, sketchbook, milk items, redstone guide
  gameplay/    one class per feature (trains, co-op mining, disco cube, cushion forts, easy redstone...)
  mixin/       the few places where the game itself has to change
src/client/    renderers (thrown weapons, bed sheets, mixed slabs, minecart chains) and the sketchbook screen
src/gametest/  in-game tests (server and client)
tools/         texture and JSON generators, terminal renderer
```

<sub>Clutter Craft 0.1.0 · Minecraft Java 26.3 (Fabric) · Code under the MIT license. "Minecraft" is a trademark of Mojang Synergies AB; this project is not affiliated with Mojang or Microsoft.</sub>
