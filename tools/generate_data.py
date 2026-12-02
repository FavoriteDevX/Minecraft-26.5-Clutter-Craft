#!/usr/bin/env python3
"""
JSON resources for Clutter Craft (assets + data), all in one place.

Writes blockstates, block and item models, item definitions, translations, sounds, loot tables,
recipes, tags, the Sulfur Cube "disco" archetype and the Sifter's loot tables. Standard library only.

Usage:  python3 tools/generate_data.py
"""
from __future__ import annotations

import json
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/cluttercraft"
VANILLA_ASSETS = RES / "assets/minecraft"
DATA = RES / "data"
NS = "cluttercraft"

COLORS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue",
          "brown", "green", "red", "black"]
FLAVORS = ["chocolate", "carrot", "sweet_berry", "glow_berry", "honey", "cheese"]
FACES = ["grin", "creeper", "spooky", "happy", "fangs", "surprised", "sleepy"]
STEWS = {"mushroom_stew": "mushroom_stew_surface", "beetroot_soup": "beetroot_soup_surface", "rabbit_stew": "rabbit_stew_surface"}
HORIZONTAL = {"north": 0, "east": 90, "south": 180, "west": 270}


def ns(path: str) -> str:
    return path if ":" in path else f"{NS}:{path}"


def write(path: Path, obj) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def cake_block_id(flavor: str) -> str:
    return "cheesecake" if flavor == "cheese" else f"{flavor}_cake"


# =========================================================================== assets: models

def model(name, obj):
    write(ASSETS / "models/block" / f"{name}.json", obj)


def item_def(name, model_id):
    write(ASSETS / "items" / f"{name}.json", {"model": {"type": "minecraft:model", "model": model_id}})


def flat_item(name, texture=None):
    write(ASSETS / "models/item" / f"{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": texture or f"{NS}:item/{name}"}})
    item_def(name, f"{NS}:item/{name}")


def box(frm, to, faces):
    return {"from": frm, "to": to, "faces": faces}


def cauldron_models():
    for stage in range(4):
        content = f"{NS}:block/milk" if stage == 0 else f"{NS}:block/milk_curdling_{stage}"
        model(f"milk_cauldron_{stage}", {"parent": "minecraft:block/template_cauldron_full", "textures": {
            "bottom": "minecraft:block/cauldron_bottom", "content": content, "inside": "minecraft:block/cauldron_inner",
            "particle": "minecraft:block/cauldron_side", "side": "minecraft:block/cauldron_side", "top": "minecraft:block/cauldron_top"}})
    write(ASSETS / "blockstates/milk_cauldron.json", {"variants": {f"curdle={s}": {"model": f"{NS}:block/milk_cauldron_{s}"} for s in range(4)}})
    model("cheese_cauldron", {"parent": "minecraft:block/template_cauldron_full", "textures": {
        "bottom": "minecraft:block/cauldron_bottom", "content": f"{NS}:block/cheese_block", "inside": "minecraft:block/cauldron_inner",
        "particle": "minecraft:block/cauldron_side", "side": "minecraft:block/cauldron_side", "top": "minecraft:block/cauldron_top"}})
    write(ASSETS / "blockstates/cheese_cauldron.json", {"variants": {"": {"model": f"{NS}:block/cheese_cauldron"}}})
    model("cheese_block", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/cheese_block"}})
    write(ASSETS / "blockstates/cheese_block.json", {"variants": {"": {"model": f"{NS}:block/cheese_block"}}})
    item_def("cheese_block", f"{NS}:block/cheese_block")


def bowl_models():
    wood = f"{NS}:block/wooden_bowl"
    walls = [
        box([4, 0, 4], [12, 1, 12], {f: {"texture": "#bowl"} for f in ("down", "up", "north", "south", "west", "east")}),
        box([3, 1, 3], [13, 4, 4], {f: {"texture": "#bowl"} for f in ("up", "north", "south", "west", "east")}),
        box([3, 1, 12], [13, 4, 13], {f: {"texture": "#bowl"} for f in ("up", "north", "south", "west", "east")}),
        box([3, 1, 4], [4, 4, 12], {f: {"texture": "#bowl"} for f in ("up", "west", "east")}),
        box([12, 1, 4], [13, 4, 12], {f: {"texture": "#bowl"} for f in ("up", "west", "east")}),
    ]
    model("placed_bowl_empty", {"parent": "minecraft:block/block", "textures": {"particle": wood, "bowl": wood}, "elements": walls})
    for food, surface in STEWS.items():
        model(f"placed_{food}", {"parent": "minecraft:block/block", "textures": {"particle": wood, "bowl": wood, "soup": f"{NS}:block/{surface}"},
                                 "elements": walls + [box([4, 1, 4], [12, 3.5, 12], {"up": {"texture": "#soup"}})]})
        write(ASSETS / "blockstates" / f"placed_{food}.json", {"variants": {
            "filled=true": {"model": f"{NS}:block/placed_{food}"}, "filled=false": {"model": f"{NS}:block/placed_bowl_empty"}}})

    # pumpkin pie: four quarters, one disappears per slice eaten
    quarters = [([1, 0, 1], [8, 3, 8]), ([8, 0, 1], [15, 3, 8]), ([8, 0, 8], [15, 3, 15]), ([1, 0, 8], [8, 3, 15])]
    for eaten in range(4):
        elements = []
        for frm, to in quarters[eaten:]:
            uv_top = [frm[0], frm[2], to[0], to[2]]
            elements.append(box(frm, to, {
                "down": {"texture": "#bottom", "uv": uv_top}, "up": {"texture": "#top", "uv": uv_top},
                "north": {"texture": "#side", "uv": [frm[0], 13, to[0], 16]}, "south": {"texture": "#side", "uv": [frm[0], 13, to[0], 16]},
                "west": {"texture": "#side", "uv": [frm[2], 13, to[2], 16]}, "east": {"texture": "#side", "uv": [frm[2], 13, to[2], 16]}}))
        model(f"placed_pumpkin_pie_{eaten}", {"parent": "minecraft:block/block", "textures": {
            "particle": f"{NS}:block/pumpkin_pie_top", "top": f"{NS}:block/pumpkin_pie_top", "side": f"{NS}:block/pumpkin_pie_side",
            "bottom": f"{NS}:block/pumpkin_pie_bottom"}, "elements": elements})
    write(ASSETS / "blockstates/placed_pumpkin_pie.json", {"variants": {
        f"slices_eaten={e}": {"model": f"{NS}:block/placed_pumpkin_pie_{e}"} for e in range(4)}})


def cake_elements(bites: int, tall: bool):
    x0 = 1 + bites * 2
    west = "#inside" if bites > 0 else "#side"
    layers = [(0, 8)] + ([(8, 16)] if tall else [])
    elements = []
    for y0, y1 in layers:
        faces = {"north": {"texture": "#side", "uv": [x0, 8, 15, 16]}, "south": {"texture": "#side", "uv": [1, 8, 15 - bites * 2, 16]},
                 "west": {"texture": west, "uv": [1, 8, 15, 16]}, "east": {"texture": "#side", "uv": [1, 8, 15, 16]}}
        if y0 == 0:
            faces["down"] = {"texture": "#bottom", "cullface": "down"}
        if y1 == layers[-1][1]:
            faces["up"] = {"texture": "#top"}
        elements.append(box([x0, y0, 1], [15, y1, 15], faces))
    return elements


def cake_models():
    """Flavoured cakes, plus the 'tall' (tiered) states for every cake, the plain cake included."""
    def textures(prefix):
        return {"particle": f"{prefix}_side", "bottom": f"{prefix}_bottom", "top": f"{prefix}_top", "side": f"{prefix}_side",
                "inside": f"{prefix}_inner"}

    for flavor in FLAVORS:
        block = cake_block_id(flavor)
        prefix = f"{NS}:block/{flavor}_cake"
        variants = {}
        for bites in range(7):
            for tall in (False, True):
                name = f"{block}{'_tall' if tall else ''}_{bites}"
                model(name, {"parent": "minecraft:block/block", "textures": textures(prefix), "elements": cake_elements(bites, tall)})
                variants[f"bites={bites},tall={'true' if tall else 'false'}"] = {"model": f"{NS}:block/{name}"}
        write(ASSETS / "blockstates" / f"{block}.json", {"variants": variants})
        flat_item(block, f"{NS}:item/{flavor}_cake")

    # the plain cake: vanilla models for the normal states, two-layer models for the tall states
    variants = {}
    for bites in range(7):
        plain = "minecraft:block/cake" if bites == 0 else f"minecraft:block/cake_slice{bites}"
        variants[f"bites={bites},tall=false"] = {"model": plain}
        model(f"cake_tall_{bites}", {"parent": "minecraft:block/block", "textures": textures("minecraft:block/cake"),
                                     "elements": cake_elements(bites, True)})
        variants[f"bites={bites},tall=true"] = {"model": f"{NS}:block/cake_tall_{bites}"}
    write(VANILLA_ASSETS / "blockstates/cake.json", {"variants": variants})


def comfort_models():
    for color in COLORS:
        tex = f"{NS}:block/{color}_sleeping_bag"
        side = f"{tex}_side"
        sides = {f: {"texture": "#side", "uv": [0, 13, 16, 16]} for f in ("north", "south", "west", "east")}
        model(f"{color}_sleeping_bag_foot", {"parent": "minecraft:block/block", "textures": {"particle": tex, "top": tex, "side": side},
                                             "elements": [box([0, 0, 0], [16, 3, 16], {"down": {"texture": "#top"}, "up": {"texture": "#top"}, **sides})]})
        model(f"{color}_sleeping_bag_head", {
            "parent": "minecraft:block/block",
            "textures": {"particle": tex, "top": f"{tex}_head", "side": side, "pillow": f"{NS}:block/sleeping_bag_pillow"},
            "elements": [
                box([0, 0, 0], [16, 3, 16], {"down": {"texture": "#top"}, "up": {"texture": "#top", "uv": [16, 16, 0, 0]}, **sides}),
                box([2, 3, 10], [14, 5, 15], {f: {"texture": "#pillow"} for f in ("up", "north", "south", "west", "east")}),
            ]})
        variants = {}
        for facing, rot in {"south": 0, "west": 90, "north": 180, "east": 270}.items():
            for part in ("foot", "head"):
                v = {"model": f"{NS}:block/{color}_sleeping_bag_{part}"}
                if rot:
                    v["y"] = rot
                variants[f"facing={facing},part={part}"] = v
        write(ASSETS / "blockstates" / f"{color}_sleeping_bag.json", {"variants": variants})
        flat_item(f"{color}_sleeping_bag")

        blanket = f"{NS}:block/{color}_fort_blanket"
        model(f"{color}_fort_blanket", {"parent": "minecraft:block/block", "textures": {"particle": blanket, "wool": blanket},
                                        "elements": [box([0, 0, 0], [16, 1, 16], {
                                            "down": {"texture": "#wool"}, "up": {"texture": "#wool"},
                                            **{f: {"texture": "#wool", "uv": [0, 15, 16, 16]} for f in ("north", "south", "west", "east")}})]})
        write(ASSETS / "blockstates" / f"{color}_fort_blanket.json", {"variants": {f"span={s}": {"model": f"{NS}:block/{color}_fort_blanket"}
                                                                                   for s in range(8)}})
        write(ASSETS / "models/item" / f"{color}_fort_blanket.json", {"parent": f"{NS}:block/{color}_fort_blanket"})
        item_def(f"{color}_fort_blanket", f"{NS}:item/{color}_fort_blanket")

    # sheeted bed: the vanilla bed models of each colour (the sheet is drawn by the block entity renderer)
    variants = {}
    for color in COLORS:
        for facing, rot in HORIZONTAL.items():
            for part in ("foot", "head"):
                for occupied in ("false", "true"):
                    v = {"model": f"minecraft:block/{color}_bed_{part}"}
                    if rot:
                        v["y"] = rot
                    variants[f"color={color},facing={facing},occupied={occupied},part={part}"] = v
    write(ASSETS / "blockstates/sheeted_bed.json", {"variants": variants})


def gadget_models():
    # gunpowder trail: a dot plus one line per connected side, lit or not
    for lit in ("", "_lit"):
        model(f"gunpowder_trail_dot{lit}", {"ambientocclusion": False, "textures": {
            "particle": f"{NS}:block/gunpowder_trail_dot{lit}", "dot": f"{NS}:block/gunpowder_trail_dot{lit}"},
            "elements": [box([0, 0.25, 0], [16, 0.25, 16], {"up": {"texture": "#dot", "uv": [0, 0, 16, 16]}})]})
        model(f"gunpowder_trail_side{lit}", {"ambientocclusion": False, "textures": {
            "particle": f"{NS}:block/gunpowder_trail_line{lit}", "line": f"{NS}:block/gunpowder_trail_line{lit}"},
            "elements": [box([0, 0.3, 0], [16, 0.3, 16], {"up": {"texture": "#line", "uv": [0, 0, 16, 16]}})]})
    parts = []
    for lit in ("false", "true"):
        suffix = "_lit" if lit == "true" else ""
        parts.append({"when": {"lit": lit}, "apply": {"model": f"{NS}:block/gunpowder_trail_dot{suffix}"}})
        for side, rot in HORIZONTAL.items():
            apply = {"model": f"{NS}:block/gunpowder_trail_side{suffix}"}
            if rot:
                apply["y"] = rot
            parts.append({"when": {"lit": lit, side: "true"}, "apply": apply})
    write(ASSETS / "blockstates/gunpowder_trail.json", {"multipart": parts})

    model("sifter", {"parent": "minecraft:block/orientable_with_bottom", "textures": {
        "top": f"{NS}:block/sifter_top", "front": f"{NS}:block/sifter_front", "side": f"{NS}:block/sifter_side",
        "bottom": f"{NS}:block/sifter_bottom"}})
    write(ASSETS / "blockstates/sifter.json", {"variants": {f"facing={f}": ({"model": f"{NS}:block/sifter", "y": r} if r else {"model": f"{NS}:block/sifter"})
                                                          for f, r in HORIZONTAL.items()}})
    item_def("sifter", f"{NS}:block/sifter")

    model("sift_water", {"textures": {"particle": "minecraft:block/water_still"}})
    write(ASSETS / "blockstates/sift_water.json", {"variants": {"": {"model": f"{NS}:block/sift_water"}}})

    model("mixed_slab", {"textures": {"particle": "minecraft:block/smooth_stone"}})
    write(ASSETS / "blockstates/mixed_slab.json", {"variants": {"": {"model": f"{NS}:block/mixed_slab"}}})

    for face in FACES:
        for kind, lit in (("carved_pumpkin", ""), ("jack_o_lantern", "_lit")):
            name = f"{face}_{kind}"
            model(name, {"parent": "minecraft:block/block", "textures": {
                "particle": "minecraft:block/pumpkin_side", "side": "minecraft:block/pumpkin_side", "top": "minecraft:block/pumpkin_top",
                "face": f"{NS}:block/pumpkin_face_{face}{lit}"},
                "elements": [
                    box([0, 0, 0], [16, 16, 16], {
                        "down": {"texture": "#top", "cullface": "down"}, "up": {"texture": "#top", "cullface": "up"},
                        "north": {"texture": "#side", "cullface": "north"}, "south": {"texture": "#side", "cullface": "south"},
                        "west": {"texture": "#side", "cullface": "west"}, "east": {"texture": "#side", "cullface": "east"}}),
                    box([0, 0, -0.01], [16, 16, -0.01], {"north": {"texture": "#face", "cullface": "north"}}),
                ]})
            write(ASSETS / "blockstates" / f"{name}.json", {"variants": {
                f"facing={f}": ({"model": f"{NS}:block/{name}", "y": r} if r else {"model": f"{NS}:block/{name}"}) for f, r in HORIZONTAL.items()}})
            item_def(name, f"{NS}:block/{name}")


def item_models():
    for name in ["cheese_slice", "splash_potion_of_milk", "milk_arrow", "redstone_guide", "sketchbook", "sift_water_bucket"]:
        flat_item(name)
    for tool in ["sword", "pickaxe", "axe", "shovel", "hoe"]:
        write(ASSETS / "models/item" / f"emerald_{tool}.json", {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/emerald_{tool}"}})
        item_def(f"emerald_{tool}", f"{NS}:item/emerald_{tool}")
    write(ASSETS / "models/item/emerald_spear.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/emerald_spear"}})
    write(ASSETS / "models/item/emerald_spear_in_hand.json", {"parent": "minecraft:item/spear_in_hand",
                                                             "textures": {"layer0": f"{NS}:item/emerald_spear_in_hand"}})
    write(ASSETS / "items/emerald_spear.json", {"model": {
        "type": "minecraft:select", "property": "minecraft:display_context",
        "cases": [{"when": ["gui", "ground", "fixed", "on_shelf"], "model": {"type": "minecraft:model", "model": f"{NS}:item/emerald_spear"}}],
        "fallback": {"type": "minecraft:model", "model": f"{NS}:item/emerald_spear_in_hand"}}, "swap_animation_scale": 1.95})


# =========================================================================== assets: lang + sounds

LANG = {
    "itemGroup.cluttercraft": ("Clutter Craft", "Clutter Craft"),
    "block.cluttercraft.cheese_block": ("Cheese Block", "Bloco de Queijo"),
    "block.cluttercraft.milk_cauldron": ("Cauldron of Milk", "Caldeirão com Leite"),
    "block.cluttercraft.cheese_cauldron": ("Cauldron of Cheese", "Caldeirão com Queijo"),
    "item.cluttercraft.cheese_slice": ("Cheese Slice", "Fatia de Queijo"),
    "block.cluttercraft.placed_mushroom_stew": ("Bowl of Mushroom Stew", "Tigela de Ensopado de Cogumelos"),
    "block.cluttercraft.placed_beetroot_soup": ("Bowl of Beetroot Soup", "Tigela de Sopa de Beterraba"),
    "block.cluttercraft.placed_rabbit_stew": ("Bowl of Rabbit Stew", "Tigela de Ensopado de Coelho"),
    "block.cluttercraft.placed_pumpkin_pie": ("Pumpkin Pie", "Torta de Abóbora"),
    "block.cluttercraft.chocolate_cake": ("Chocolate Cake", "Bolo de Chocolate"),
    "block.cluttercraft.carrot_cake": ("Carrot Cake", "Bolo de Cenoura"),
    "block.cluttercraft.sweet_berry_cake": ("Sweet Berry Cake", "Bolo de Frutas Vermelhas"),
    "block.cluttercraft.glow_berry_cake": ("Glow Berry Cake", "Bolo de Frutas Brilhantes"),
    "block.cluttercraft.honey_cake": ("Honey Cake", "Bolo de Mel"),
    "block.cluttercraft.cheesecake": ("Cheesecake", "Cheesecake"),
    "item.cluttercraft.splash_potion_of_milk": ("Splash Potion of Milk", "Poção Arremessável de Leite"),
    "entity.cluttercraft.splash_potion_of_milk": ("Splash Potion of Milk", "Poção Arremessável de Leite"),
    "entity.cluttercraft.thrown_weapon": ("Thrown Weapon", "Arma Disparada"),
    "item.cluttercraft.milk_arrow": ("Milk Arrow", "Flecha de Leite"),
    "entity.cluttercraft.milk_arrow": ("Milk Arrow", "Flecha de Leite"),
    "item.cluttercraft.emerald_sword": ("Emerald Sword", "Espada de Esmeralda"),
    "item.cluttercraft.emerald_shovel": ("Emerald Shovel", "Pá de Esmeralda"),
    "item.cluttercraft.emerald_pickaxe": ("Emerald Pickaxe", "Picareta de Esmeralda"),
    "item.cluttercraft.emerald_axe": ("Emerald Axe", "Machado de Esmeralda"),
    "item.cluttercraft.emerald_hoe": ("Emerald Hoe", "Enxada de Esmeralda"),
    "item.cluttercraft.emerald_spear": ("Emerald Spear", "Lança de Esmeralda"),
    "block.cluttercraft.sheeted_bed": ("Bed with Sheet", "Cama com Lençol"),
    "block.cluttercraft.gunpowder_trail": ("Gunpowder Trail", "Rastro de Pólvora"),
    "block.cluttercraft.sifter": ("Sifter", "Peneira"),
    "block.cluttercraft.mixed_slab": ("Mixed Slab", "Laje Mista"),
    "block.cluttercraft.sift_water": ("Sift Water", "Água do Sift"),
    "item.cluttercraft.sift_water_bucket": ("Bucket of Sift Water", "Balde de Água do Sift"),
    "item.cluttercraft.redstone_guide": ("Redstone for Beginners", "Redstone para Iniciantes"),
    "item.cluttercraft.sketchbook": ("Sketchbook", "Caderno de Desenho"),
    "tooltip.cluttercraft.fused_with": ("Fused with %s", "Fundida com %s"),
    "tooltip.cluttercraft.sketchbook.pages": ("%s of %s pages drawn", "%s de %s páginas desenhadas"),
    "sketchbook.cluttercraft.tool.pencil": ("Pencil", "Lápis"),
    "sketchbook.cluttercraft.tool.eraser": ("Eraser", "Borracha"),
    "sketchbook.cluttercraft.tool.fill": ("Fill", "Balde"),
    "sketchbook.cluttercraft.tool.picker": ("Pick Colour", "Conta-gotas"),
    "sketchbook.cluttercraft.clear": ("Clear Page", "Limpar Página"),
    "sketchbook.cluttercraft.page": ("Page %s/%s", "Página %s/%s"),
    "message.cluttercraft.sleeping_bag.cannot_sleep_here": ("You can't sleep here", "Você não pode dormir aqui"),
    "message.cluttercraft.sifter.full": ("The Sifter is full", "A Peneira está cheia"),
    "message.cluttercraft.anvil.needs_iron": ("You need %s Iron Ingots to repair this anvil", "Você precisa de %s Barras de Ferro para reparar esta bigorna"),
    "message.cluttercraft.train.first": ("Now use the chain on the minecart behind it", "Agora use a corrente no carrinho de trás"),
    "message.cluttercraft.train.linked": ("Minecarts chained together", "Carrinhos acorrentados"),
    "message.cluttercraft.train.loop": ("Those minecarts are already in the same train", "Esses carrinhos já estão no mesmo trem"),
    "message.cluttercraft.cushion.too_high": ("This cushion stack is as high as it gets", "Essa pilha de almofadas já está no máximo"),
    "message.cluttercraft.easy_redstone.on": ("Easy Redstone is ON: look at any redstone part to see what it does", "Redstone Fácil LIGADO: olhe para qualquer peça de redstone para ver o que ela faz"),
    "message.cluttercraft.easy_redstone.off": ("Easy Redstone is OFF", "Redstone Fácil DESLIGADO"),
    "hint.cluttercraft.signal": ("Signal %s/15", "Sinal %s/15"),
    "hint.cluttercraft.wire": ("fades 1 per block · a Repeater boosts it", "perde 1 por bloco · um Repetidor reforça"),
    "hint.cluttercraft.repeater": ("delay %s · output %s · use: change delay", "atraso %s · saída %s · usar: muda atraso"),
    "hint.cluttercraft.comparator.compare": ("compare mode · output %s · use: subtract", "modo comparar · saída %s · usar: subtrair"),
    "hint.cluttercraft.comparator.subtract": ("subtract mode · output %s · use: compare", "modo subtrair · saída %s · usar: comparar"),
    "hint.cluttercraft.lever": ("use: switch on/off", "usar: liga/desliga"),
    "hint.cluttercraft.button": ("short pulse when pressed", "pulso curto ao apertar"),
    "hint.cluttercraft.pressure_plate": ("on while something stands on it", "liga com algo em cima"),
    "hint.cluttercraft.torch": ("turns OFF if its block is powered", "desliga se o bloco dela tiver sinal"),
    "hint.cluttercraft.observer": ("watches %s · pulses %s", "observa %s · pulsa para %s"),
    "hint.cluttercraft.piston": ("pushes %s when powered", "empurra para %s com sinal"),
    "hint.cluttercraft.piston.extended": ("extended %s · cut power to retract", "estendido para %s · sem sinal recolhe"),
    "hint.cluttercraft.gunpowder_trail": ("light or power it: the flame runs to the TNT", "acenda ou dê sinal: a chama corre até a TNT"),
    "hint.cluttercraft.source": ("gives power", "fornece sinal"),
    "hint.cluttercraft.receiver.on": ("powered", "com sinal"),
    "hint.cluttercraft.receiver.off": ("no power: add a lever, torch or dust", "sem sinal: ponha alavanca, tocha ou pó"),
    "hint.cluttercraft.receiver.facing": ("%s · facing %s", "%s · virado para %s"),
    "direction.cluttercraft.north": ("north", "o norte"), "direction.cluttercraft.south": ("south", "o sul"),
    "direction.cluttercraft.east": ("east", "o leste"), "direction.cluttercraft.west": ("west", "o oeste"),
    "direction.cluttercraft.up": ("up", "cima"), "direction.cluttercraft.down": ("down", "baixo"),
    "subtitles.cluttercraft.crying_obsidian.sob": ("Crying Obsidian sobs", "Obsidiana Chorosa soluça"),
}
for material, en, pt in [("copper", "Copper", "Cobre"), ("iron", "Iron", "Ferro"), ("gold", "Gold", "Ouro"), ("redstone", "Redstone", "Redstone"),
                         ("lapis", "Lapis Lazuli", "Lápis-Lazúli"), ("quartz", "Quartz", "Quartzo"), ("amethyst", "Amethyst", "Ametista"),
                         ("emerald", "Emerald", "Esmeralda"), ("diamond", "Diamond", "Diamante"), ("netherite", "Netherite", "Netherite")]:
    LANG[f"fuse_material.cluttercraft.{material}"] = (en, pt)
COLOR_NAMES = {"white": ("White", "Branco", "Branca"), "orange": ("Orange", "Laranja", "Laranja"), "magenta": ("Magenta", "Magenta", "Magenta"),
               "light_blue": ("Light Blue", "Azul-Claro", "Azul-Clara"), "yellow": ("Yellow", "Amarelo", "Amarela"), "lime": ("Lime", "Verde-Limão", "Verde-Limão"),
               "pink": ("Pink", "Rosa", "Rosa"), "gray": ("Gray", "Cinza", "Cinza"), "light_gray": ("Light Gray", "Cinza-Claro", "Cinza-Clara"),
               "cyan": ("Cyan", "Ciano", "Ciano"), "purple": ("Purple", "Roxo", "Roxa"), "blue": ("Blue", "Azul", "Azul"), "brown": ("Brown", "Marrom", "Marrom"),
               "green": ("Green", "Verde", "Verde"), "red": ("Red", "Vermelho", "Vermelha"), "black": ("Black", "Preto", "Preta")}
for color, (en, pt_m, pt_f) in COLOR_NAMES.items():
    LANG[f"block.cluttercraft.{color}_sleeping_bag"] = (f"{en} Sleeping Bag", f"Saco de Dormir {pt_m}")
    LANG[f"block.cluttercraft.{color}_fort_blanket"] = (f"{en} Fort Blanket", f"Cobertor de Forte {pt_m}")
FACE_NAMES = {"grin": ("Grinning", "Sorridente"), "creeper": ("Creeper", "Creeper"), "spooky": ("Spooky", "Assustadora"),
              "happy": ("Happy", "Feliz"), "fangs": ("Fanged", "Dentuça"), "surprised": ("Surprised", "Surpresa"), "sleepy": ("Sleepy", "Sonolenta")}
for face, (en, pt) in FACE_NAMES.items():
    LANG[f"block.cluttercraft.{face}_carved_pumpkin"] = (f"{en} Carved Pumpkin", f"Abóbora Esculpida {pt}")
    LANG[f"block.cluttercraft.{face}_jack_o_lantern"] = (f"{en} Jack o'Lantern", f"Lanterna de Abóbora {pt}")


def lang_and_sounds():
    write(ASSETS / "lang/en_us.json", {k: v[0] for k, v in sorted(LANG.items())})
    write(ASSETS / "lang/pt_br.json", {k: v[1] for k, v in sorted(LANG.items())})
    # pitched-up ghast moans make a short, quiet sob (vanilla sound files, referenced, not copied)
    write(ASSETS / "sounds.json", {"block.crying_obsidian.sob": {
        "subtitle": "subtitles.cluttercraft.crying_obsidian.sob",
        "sounds": [{"name": f"minecraft:mob/ghast/moan{i}", "pitch": 1.9, "volume": 0.5} for i in range(1, 8)]}})


# =========================================================================== data: loot

def drop_self(block, item=None, conditions=None):
    entry = {"type": "minecraft:item", "name": ns(item or block)}
    pool = {"rolls": 1, "entries": [entry], "conditions": [{"condition": "minecraft:survives_explosion"}] + (conditions or [])}
    return {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{block}", "pools": [pool]}


def state_is(block, props):
    return {"condition": "minecraft:block_state_property", "block": ns(block), "properties": props}


def loot_tables():
    root = DATA / NS / "loot_table/blocks"
    for block in ["cheese_block", "sifter"] + [f"{c}_fort_blanket" for c in COLORS] + [f"{f}_carved_pumpkin" for f in FACES] \
            + [f"{f}_jack_o_lantern" for f in FACES]:
        write(root / f"{block}.json", drop_self(block))
    write(root / "milk_cauldron.json", drop_self("milk_cauldron", "minecraft:cauldron"))
    cheese = drop_self("cheese_cauldron", "minecraft:cauldron")
    cheese["pools"].append({"rolls": 1, "entries": [{"type": "minecraft:item", "name": ns("cheese_block")}]})
    write(root / "cheese_cauldron.json", cheese)
    for food in STEWS:
        block = f"placed_{food}"
        write(root / f"{block}.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{block}", "pools": [
            {"rolls": 1, "entries": [{"type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": f"minecraft:{food}", "conditions": [state_is(block, {"filled": "true"})]},
                {"type": "minecraft:item", "name": "minecraft:bowl"}]}]}]})
    write(root / "placed_pumpkin_pie.json", drop_self("placed_pumpkin_pie", "minecraft:pumpkin_pie",
                                                      [state_is("placed_pumpkin_pie", {"slices_eaten": "0"})]))
    for color in COLORS:
        write(root / f"{color}_sleeping_bag.json", drop_self(f"{color}_sleeping_bag", None, [state_is(f"{color}_sleeping_bag", {"part": "head"})]))
    write(root / "sheeted_bed.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/sheeted_bed", "pools": [
        {"rolls": 1, "conditions": [{"condition": "minecraft:survives_explosion"}, state_is("sheeted_bed", {"part": "head"})],
         "entries": [{"type": "minecraft:alternatives", "children": [
             {"type": "minecraft:item", "name": f"minecraft:{c}_bed", "conditions": [state_is("sheeted_bed", {"color": c})]} for c in COLORS]}]}]})
    write(root / "gunpowder_trail.json", drop_self("gunpowder_trail", "minecraft:gunpowder", [state_is("gunpowder_trail", {"lit": "false"})]))
    for flavor in FLAVORS:
        write(root / f"{cake_block_id(flavor)}.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{cake_block_id(flavor)}", "pools": []})


def sifting_tables():
    """What the Sifter shakes out of each block. 'empty' weight = nothing found that time."""
    def table(name, entries, empty, rolls=1):
        pool_entries = [{"type": "minecraft:empty", "weight": empty}]
        for item, weight, *count in entries:
            e = {"type": "minecraft:item", "name": item, "weight": weight}
            if count:
                e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": count[0], "max": count[1]}}]
            pool_entries.append(e)
        write(DATA / NS / "loot_table/sifting" / f"{name}.json", {"type": "minecraft:chest", "random_sequence": f"{NS}:sifting/{name}",
                                                                 "pools": [{"rolls": rolls, "entries": pool_entries}]})

    sherds = ["minecraft:angler_pottery_sherd", "minecraft:archer_pottery_sherd", "minecraft:prize_pottery_sherd", "minecraft:skull_pottery_sherd"]
    table("gravel", [("minecraft:flint", 30, 1, 2), ("minecraft:iron_nugget", 20, 1, 3), ("minecraft:gold_nugget", 8, 1, 2),
                     ("minecraft:coal", 8), ("minecraft:amethyst_shard", 3), ("minecraft:emerald", 1)] + [(s, 1) for s in sherds], 25)
    table("sand", [("minecraft:gold_nugget", 12, 1, 2), ("minecraft:bone_meal", 15), ("minecraft:pumpkin_seeds", 6), ("minecraft:melon_seeds", 6),
                   ("minecraft:cactus", 4), ("minecraft:prismarine_shard", 3), ("minecraft:cocoa_beans", 3), ("minecraft:dead_bush", 5)]
          + [(s, 1) for s in sherds], 35)
    table("red_sand", [("minecraft:gold_nugget", 18, 1, 3), ("minecraft:redstone", 10, 1, 2), ("minecraft:bone_meal", 10),
                       ("minecraft:cactus", 4), ("minecraft:dead_bush", 6)], 35)
    for dirt in ("dirt", "coarse_dirt"):
        table(dirt, [("minecraft:wheat_seeds", 22), ("minecraft:beetroot_seeds", 8), ("minecraft:potato", 5), ("minecraft:carrot", 5),
                     ("minecraft:bone_meal", 10), ("minecraft:clay_ball", 12, 1, 2), ("minecraft:iron_nugget", 5), ("minecraft:flint", 6)], 30)
    table("mud", [("minecraft:clay_ball", 25, 1, 3), ("minecraft:slime_ball", 3), ("minecraft:mangrove_propagule", 3),
                  ("minecraft:wheat_seeds", 10), ("minecraft:bone_meal", 8)], 30)
    for soul in ("soul_sand", "soul_soil"):
        table(soul, [("minecraft:quartz", 20, 1, 2), ("minecraft:glowstone_dust", 10, 1, 2), ("minecraft:gold_nugget", 15, 1, 3),
                     ("minecraft:nether_wart", 5), ("minecraft:bone", 10), ("minecraft:ghast_tear", 1)], 30)
    # a dimension can override any block: gravel sifted in the Nether finds more gold and quartz
    table("minecraft/the_nether/gravel", [("minecraft:gold_nugget", 25, 1, 4), ("minecraft:quartz", 20, 1, 2), ("minecraft:flint", 20),
                                          ("minecraft:magma_cream", 2), ("minecraft:blaze_powder", 2)], 25)


# =========================================================================== data: recipes

def shaped(name, pattern, key, result, count=1, category="misc"):
    write(DATA / NS / "recipe" / f"{name}.json", {"type": "minecraft:crafting_shaped", "category": category, "pattern": pattern,
                                                  "key": {k: v if v.startswith("#") or ":" in v else ns(v) for k, v in key.items()},
                                                  "result": {"id": ns(result), "count": count} if count > 1 else {"id": ns(result)}})


def shapeless(name, ingredients, result, count=1, category="misc"):
    write(DATA / NS / "recipe" / f"{name}.json", {"type": "minecraft:crafting_shapeless", "category": category,
                                                  "ingredients": [i if i.startswith("#") or ":" in i else ns(i) for i in ingredients],
                                                  "result": {"id": ns(result), "count": count} if count > 1 else {"id": ns(result)}})


def recipes():
    shapeless("cheese_slice", ["cheese_block"], "cheese_slice", 4)
    shaped("cheese_block_from_slices", ["SS", "SS"], {"S": "cheese_slice"}, "cheese_block", category="building")
    extras = {"chocolate": "minecraft:cocoa_beans", "carrot": "minecraft:carrot", "sweet_berry": "minecraft:sweet_berries",
              "glow_berry": "minecraft:glow_berries", "honey": "minecraft:honey_bottle", "cheese": "cheese_slice"}
    for flavor, extra in extras.items():
        shaped(cake_block_id(flavor), ["MXM", "SES", "WWW"], {"M": "minecraft:milk_bucket", "X": extra, "S": "minecraft:sugar",
                                                               "E": "#minecraft:eggs", "W": "minecraft:wheat"}, cake_block_id(flavor), category="misc")
    shapeless("splash_potion_of_milk", ["minecraft:milk_bucket", "minecraft:glass_bottle", "minecraft:glass_bottle", "minecraft:glass_bottle",
                                        "minecraft:gunpowder"], "splash_potion_of_milk", 3)
    shaped("milk_arrow", ["AAA", "AMA", "AAA"], {"A": "minecraft:arrow", "M": "minecraft:milk_bucket"}, "milk_arrow", 8, category="equipment")
    tools = {"sword": ["X", "X", "#"], "pickaxe": ["XXX", " # ", " # "], "axe": ["XX", "X#", " #"], "shovel": ["X", "#", "#"],
             "hoe": ["XX", " #", " #"], "spear": ["  X", " # ", "#  "]}
    for tool, pattern in tools.items():
        shaped(f"emerald_{tool}", pattern, {"X": f"#{NS}:emerald_tool_materials", "#": "minecraft:stick"}, f"emerald_{tool}", category="equipment")
    for color in COLORS:
        shaped(f"{color}_sleeping_bag", ["WWW", "LLL"], {"W": f"minecraft:{color}_wool", "L": "minecraft:leather"}, f"{color}_sleeping_bag")
        shaped(f"{color}_fort_blanket", ["SCS"], {"S": "minecraft:string", "C": f"minecraft:{color}_carpet"}, f"{color}_fort_blanket", 2)
    shaped("sifter", ["I#I", "IFI", "ICI"], {"I": "minecraft:iron_ingot", "#": "minecraft:iron_bars", "F": "minecraft:string",
                                             "C": "minecraft:copper_ingot"}, "sifter")
    shapeless("redstone_guide", ["minecraft:book", "minecraft:redstone"], "redstone_guide")
    shapeless("sift_water_bucket", ["minecraft:water_bucket", "minecraft:flint", "minecraft:quartz", "minecraft:iron_nugget"], "sift_water_bucket")
    shapeless("sketchbook", ["minecraft:book", "minecraft:feather", "#minecraft:dyes"], "sketchbook")
    # anvil repair (the in-world way is sneak + use iron ingots on the anvil)
    write(DATA / NS / "recipe/chipped_anvil_from_damaged.json", {"type": "minecraft:crafting_shapeless", "category": "misc",
                                                                 "ingredients": ["minecraft:damaged_anvil"] + ["minecraft:iron_ingot"] * 4,
                                                                 "result": {"id": "minecraft:chipped_anvil"}})
    write(DATA / NS / "recipe/anvil_from_chipped.json", {"type": "minecraft:crafting_shapeless", "category": "misc",
                                                         "ingredients": ["minecraft:chipped_anvil"] + ["minecraft:iron_ingot"] * 4,
                                                         "result": {"id": "minecraft:anvil"}})
    write(DATA / NS / "recipe/weapon_fusing.json", {"type": f"{NS}:weapon_fusing"})


# =========================================================================== data: tags + archetype

def tag(kind, namespace, name, values):
    write(DATA / namespace / "tags" / kind / f"{name}.json", {"values": values})


def tags():
    weapons = ["#minecraft:swords", "#minecraft:axes", "#minecraft:spears", "minecraft:trident", "minecraft:mace"]
    tag("item", NS, "crossbow_weapon_ammo", weapons)
    tag("item", NS, "fusable_weapons", weapons)
    tag("item", NS, "emerald_tool_materials", ["minecraft:emerald"])
    tag("item", NS, "siftable", ["minecraft:gravel", "minecraft:sand", "minecraft:red_sand", "minecraft:dirt", "minecraft:coarse_dirt",
                                 "minecraft:mud", "minecraft:soul_sand", "minecraft:soul_soil"])
    for tool in ["sword", "pickaxe", "axe", "shovel", "hoe", "spear"]:
        plural = {"axe": "axes", "spear": "spears"}.get(tool, tool + "s")
        tag("item", "minecraft", plural, [ns(f"emerald_{tool}")])
    tag("item", "minecraft", "sulfur_cube_swallowable", ["minecraft:beacon"])
    tag("item", "minecraft", "arrows", [ns("milk_arrow")])
    tag("fluid", "minecraft", "water", [ns("sift_water"), ns("flowing_sift_water")])
    optional = lambda t: {"id": t, "required": False}
    tag("item", NS, "sift_raw_materials", [optional("#c:ingots"), optional("#c:nuggets"), optional("#c:gems"), optional("#c:raw_materials"),
                                            optional("#c:dusts"), "#minecraft:planks", "#minecraft:logs", "#minecraft:wool", "minecraft:stick",
                                            "minecraft:string", "minecraft:leather", "minecraft:flint", "minecraft:paper", "minecraft:coal",
                                            "minecraft:charcoal", "minecraft:quartz", "minecraft:amethyst_shard", "minecraft:netherite_scrap",
                                            "minecraft:slime_ball", "minecraft:feather", "minecraft:clay_ball", "minecraft:sugar",
                                            "minecraft:wheat", "minecraft:bone_meal", "minecraft:blaze_powder", "minecraft:prismarine_shard",
                                            "minecraft:copper_ingot", "minecraft:iron_ingot", "minecraft:gold_ingot", "minecraft:netherite_ingot",
                                            "minecraft:diamond", "minecraft:emerald", "minecraft:redstone", "minecraft:lapis_lazuli"])
    tag("item", NS, "sulfur_cube_archetype/disco", ["minecraft:beacon"])

    tag("block", "minecraft", "mineable/pickaxe", [ns("sifter")])
    tag("block", "minecraft", "mineable/axe", [ns(f"{f}_{k}") for f in FACES for k in ("carved_pumpkin", "jack_o_lantern")])
    tag("block", "minecraft", "mineable/hoe", [ns("cheese_block")])
    tag("block", "minecraft", "cauldrons", [ns("milk_cauldron"), ns("cheese_cauldron")])
    tag("block", "minecraft", "candle_cakes", [])
    tag("block", NS, "redstone_components", [
        "minecraft:redstone_wire", "minecraft:repeater", "minecraft:comparator", "minecraft:lever", "#minecraft:buttons",
        "#minecraft:pressure_plates", "minecraft:redstone_torch", "minecraft:redstone_wall_torch", "minecraft:observer", "minecraft:piston",
        "minecraft:sticky_piston", "minecraft:redstone_lamp", "minecraft:dispenser", "minecraft:dropper", "minecraft:hopper",
        "minecraft:note_block", "minecraft:daylight_detector", "minecraft:target", "minecraft:redstone_block", "minecraft:tnt",
        "#minecraft:doors", "#minecraft:trapdoors", "#minecraft:fence_gates", "minecraft:crafter", "minecraft:bell", ns("gunpowder_trail")])
    (DATA / "minecraft/tags/block/candle_cakes.json").unlink(missing_ok=True)

    # The Disco archetype: bouncier than the regular cube, so it dances around the room.
    write(DATA / NS / "sulfur_cube_archetype/disco.json", {
        "attribute_modifiers": [
            {"amount": -1.0, "attribute": "minecraft:knockback_resistance", "id": f"{NS}:disco_add_knockback_resistance", "operation": "add_value"},
            {"amount": -1.0, "attribute": "minecraft:explosion_knockback_resistance", "id": f"{NS}:disco_add_explosion_knockback_resistance",
             "operation": "add_value"},
            {"amount": 0.95, "attribute": "minecraft:bounciness", "id": f"{NS}:disco_add_bounciness", "operation": "add_value"},
            {"amount": -0.7, "attribute": "minecraft:friction_modifier", "id": f"{NS}:disco_mul_friction_modifier", "operation": "add_multiplied_total"},
            {"amount": -0.95, "attribute": "minecraft:air_drag_modifier", "id": f"{NS}:disco_mul_air_drag_modifier", "operation": "add_multiplied_total"}],
        "buoyant": True,
        "items": f"#{NS}:sulfur_cube_archetype/disco",
        "knockback_modifiers": {"horizontal_power": 0.4125, "vertical_power": 0.105},
        "sound_settings": {"hit_sound": "minecraft:entity.sulfur_cube.bouncy.hit", "push_sound": "minecraft:entity.sulfur_cube.bouncy.push",
                           "push_sound_cooldown": 0.7, "push_sound_impulse_threshold": 0.3}})


def main():
    for generated in (ASSETS / "blockstates", ASSETS / "models", ASSETS / "items", ASSETS / "lang", VANILLA_ASSETS, DATA):
        shutil.rmtree(generated, ignore_errors=True)
    cauldron_models()
    bowl_models()
    cake_models()
    comfort_models()
    gadget_models()
    item_models()
    lang_and_sounds()
    loot_tables()
    sifting_tables()
    recipes()
    tags()
    print("resources written to", RES)


if __name__ == "__main__":
    main()
