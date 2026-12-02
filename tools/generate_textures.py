#!/usr/bin/env python3
"""
Texture generator for Clutter Craft.

Every texture here is ORIGINAL and drawn pixel by pixel by code: no Mojang PNG is copied,
edited or redistributed. What follows the game is the *style*:

  * 16x16 sprites (32x32 for the spear held in hand, like the vanilla spears);
  * short palettes ramped from dark to light, with light coming from the top left;
  * items get a 1 px outline in the darkest tone of their own material (never pure black);
  * blocks tile without seams and use hand-placed noise, not smooth gradients.

The Cheese Block is the one exception to "drawn by code": its 16x16 pattern is the
reference texture supplied for this update (stored below as a palette-indexed grid).

Usage:  python3 tools/generate_textures.py      (requires Pillow)
Output: src/main/resources/assets/cluttercraft/textures/...
"""
from __future__ import annotations

import math
import random
import zlib
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / "src/main/resources/assets/cluttercraft/textures"
CLEAR = (0, 0, 0, 0)

DYES = {
    "white": "f9fffe", "orange": "f9801d", "magenta": "c74ebd", "light_blue": "3ab3da",
    "yellow": "fed83d", "lime": "80c71f", "pink": "f38baa", "gray": "474f52",
    "light_gray": "9d9d97", "cyan": "169c9c", "purple": "8932b8", "blue": "3c44aa",
    "brown": "835432", "green": "5e7c16", "red": "b02e26", "black": "1d1d21",
}


# --------------------------------------------------------------------------- helpers

def hexc(value: str, alpha: int = 255) -> tuple[int, int, int, int]:
    value = value.lstrip("#")
    return (int(value[0:2], 16), int(value[2:4], 16), int(value[4:6], 16), alpha)


def ramp(*colors: str) -> list[tuple[int, int, int, int]]:
    """Ramp from darkest to lightest."""
    return [hexc(c) for c in colors]


def mix(a, b, t: float):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3)) + (255,)


def scale(c, f: float):
    return tuple(max(0, min(255, int(round(c[i] * f)))) for i in range(3)) + (255,)


def pick(r: list, t: float):
    t = max(0.0, min(0.9999, t))
    return r[int(t * len(r))]


class Canvas:
    def __init__(self, w: int = 16, h: int = 16, fill=CLEAR):
        self.w, self.h = w, h
        self.px = [[fill for _ in range(w)] for _ in range(h)]

    def get(self, x, y):
        if 0 <= x < self.w and 0 <= y < self.h:
            return self.px[y][x]
        return CLEAR

    def set(self, x, y, c):
        x, y = int(x), int(y)
        if 0 <= x < self.w and 0 <= y < self.h:
            self.px[y][x] = c

    def setw(self, x, y, c):
        self.px[int(y) % self.h][int(x) % self.w] = c

    def filled(self, x, y) -> bool:
        return self.get(x, y)[3] > 0

    def rect(self, x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.set(x, y, c)

    def outer_outline(self, color, diagonal=False):
        """Draws `color` around the shape (classic item sprite outline)."""
        n = [(1, 0), (-1, 0), (0, 1), (0, -1)]
        if diagonal:
            n += [(1, 1), (1, -1), (-1, 1), (-1, -1)]
        edge = set()
        for y in range(self.h):
            for x in range(self.w):
                if self.filled(x, y):
                    continue
                if any(self.filled(x + dx, y + dy) for dx, dy in n):
                    edge.add((x, y))
        for x, y in edge:
            self.px[y][x] = color

    def inner_outline(self, color):
        edge = []
        for y in range(self.h):
            for x in range(self.w):
                if self.filled(x, y) and any(not self.filled(x + dx, y + dy) for dx, dy in [(1, 0), (-1, 0), (0, 1), (0, -1)]):
                    edge.append((x, y))
        for x, y in edge:
            self.px[y][x] = color

    def image(self) -> Image.Image:
        im = Image.new("RGBA", (self.w, self.h))
        im.putdata([p for row in self.px for p in row])
        return im

    def save(self, rel: str):
        path = TEX / rel
        path.parent.mkdir(parents=True, exist_ok=True)
        self.image().save(path)


def seg_dist(px, py, x0, y0, x1, y1):
    dx, dy = x1 - x0, y1 - y0
    l2 = dx * dx + dy * dy
    t = 0 if l2 == 0 else max(0.0, min(1.0, ((px - x0) * dx + (py - y0) * dy) / l2))
    return math.hypot(px - (x0 + t * dx), py - (y0 + t * dy)), t


def thick_line(x0, y0, x1, y1, w, size=16):
    """Pixels whose centre lies within `w` of the segment (coordinates in pixel centres)."""
    out = []
    for y in range(size):
        for x in range(size):
            d, t = seg_dist(x, y, x0, y0, x1, y1)
            if d <= w:
                out.append((x, y, t))
    return out


def noise_tile(pal, seed, size=16, blotch=0.35):
    rnd = random.Random(seed)
    cv = Canvas(size, size)
    mid = len(pal) // 2
    for y in range(size):
        for x in range(size):
            cv.set(x, y, pal[mid if rnd.random() > 0.4 else max(0, mid - 1)])
    for _ in range(int(size * size * blotch)):
        x, y = rnd.randrange(size), rnd.randrange(size)
        c = pal[rnd.choice([0, mid - 1, mid, mid + 1, len(pal) - 1]) % len(pal)]
        for dx, dy in [(0, 0), (1, 0), (0, 1)][: rnd.randint(1, 3)]:
            cv.setw(x + dx, y + dy, c)
    return cv


# --------------------------------------------------------------------------- cheese

# The reference cheese texture supplied for this update, sampled on its 16x16 grid and
# reduced to its five tones (0 = lightest ... 4 = darkest).
CHEESE_TONES = ramp("ffdf62", "ffcc4c", "d9aa35", "d4a322", "b27e16")
CHEESE_GRID = [
    "0112441121124321",
    "1222221101212221",
    "3442211222101211",
    "4312100033100124",
    "3321100143111134",
    "3112011443211244",
    "2022113432112211",
    "1221103332112210",
    "1321221110114001",
    "3411011200134111",
    "4430012100344311",
    "4323111311443221",
    "3121123412433112",
    "1012233432210022",
    "0011334310000021",
    "0112334311001240",
]


def cheese_tile() -> Canvas:
    cv = Canvas()
    for y, row in enumerate(CHEESE_GRID):
        for x, ch in enumerate(row):
            cv.set(x, y, CHEESE_TONES[int(ch)])
    return cv


def cheese_textures():
    cheese_tile().save("block/cheese_block.png")

    # Milk in the cauldron, then three curdling stages that drift towards the cheese.
    milk = ramp("e6e2d6", "eeebe2", "f6f4ee", "fdfcf8")
    milk_tile = noise_tile(milk, 41, blotch=0.18)
    milk_tile.save("block/milk.png")
    cheese = cheese_tile()
    rnd = random.Random(7)
    lumps = [(x, y) for y in range(16) for x in range(16)]
    rnd.shuffle(lumps)
    for stage, share in [(1, 0.25), (2, 0.55), (3, 0.85)]:
        cv = Canvas()
        for y in range(16):
            for x in range(16):
                cv.set(x, y, mix(milk_tile.get(x, y), (250, 236, 190, 255), stage * 0.12))
        for x, y in lumps[: int(256 * share)]:
            cv.set(x, y, mix(cv.get(x, y), cheese.get(x, y), 0.55 + 0.15 * stage))
        cv.save(f"block/milk_curdling_{stage}.png")

    # Cheese Slice: a wedge with holes.
    cv = Canvas()
    tones = CHEESE_TONES
    for y in range(4, 13):
        for x in range(2, 15):
            # wedge: long side along the bottom, point on the left
            if x - 2 >= (12 - y) * 1.4 - 1:
                top = y <= 5 or x - 2 < (12 - y) * 1.4 + 1.2
                cv.set(x, y, tones[0] if top else tones[1 if (x + y) % 5 else 2])
    for hx, hy in [(9, 9), (12, 7), (6, 11), (12, 11)]:
        cv.set(hx, hy, tones[3])
        cv.set(hx + 1, hy, tones[2])
    for x in range(2, 15):
        cv.set(x, 12, tones[2])
    cv.outer_outline(hexc("8a5f10"))
    cv.save("item/cheese_slice.png")


# --------------------------------------------------------------------------- food blocks

WOOD = ramp("4a2e15", "62401f", "7a5229", "94683a", "ad8250")


def bowl_textures():
    cv = Canvas()
    rnd = random.Random(3)
    for y in range(16):
        base = WOOD[2] if (y // 2) % 2 else WOOD[3]
        for x in range(16):
            c = base
            if rnd.random() < 0.18:
                c = WOOD[1]
            if rnd.random() < 0.06:
                c = WOOD[4]
            cv.set(x, y, c)
    cv.save("block/wooden_bowl.png")

    def soup(name, pal, chunks, seed):
        cv = noise_tile(pal, seed, blotch=0.25)
        rnd = random.Random(seed + 1)
        for c in chunks:
            for _ in range(5):
                x, y = rnd.randrange(16), rnd.randrange(16)
                cv.setw(x, y, hexc(c))
                cv.setw(x + 1, y, hexc(c))
        cv.save(f"block/{name}.png")

    soup("mushroom_stew_surface", ramp("6b4a2c", "7d5735", "8f6841", "a47b51"), ["c9a77c", "b22b2b", "e8d5b5"], 11)
    soup("beetroot_soup_surface", ramp("6e1220", "8a1a2a", "a32434", "bb3646"), ["d9616f", "5b0c18"], 12)
    soup("rabbit_stew_surface", ramp("7a4a24", "8f5a2e", "a36a38", "b77d46"), ["f08a1c", "e2c26a", "5e8c2a", "c49a6c"], 13)

    # Pumpkin pie (placed)
    crust = ramp("8f5b22", "b07432", "c98b42", "dca45a", "eabd78")
    filling = ramp("a8501a", "c2621f", "d77428", "e88b37")
    top = Canvas()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d <= 7.6:
                if d >= 6.0:
                    top.set(x, y, crust[3] if (x + y) % 3 else crust[4])
                else:
                    top.set(x, y, filling[2] if (x * 3 + y) % 5 else filling[3])
    for x, y in [(6, 6), (9, 8), (7, 10), (5, 8)]:
        top.set(x, y, filling[1])
    top.save("block/pumpkin_pie_top.png")
    side = Canvas()
    for y in range(16):
        for x in range(16):
            side.set(x, y, crust[2] if y % 4 else crust[1])
        side.set(0, y, crust[1])
    for x in range(16):
        side.set(x, 0, crust[4] if x % 2 else crust[3])
    side.save("block/pumpkin_pie_side.png")
    noise_tile(crust[:4], 21, blotch=0.2).save("block/pumpkin_pie_bottom.png")


# --------------------------------------------------------------------------- cakes

# flavour: (frosting ramp, sponge ramp, topping colours, item icon accent)
CAKES = {
    "chocolate": (ramp("3b1d0e", "4f2914", "63361c", "7a4527"), ramp("3d2110", "52301a", "6a4024", "7f5030"), ["f2e6d8", "b5161c"]),
    "carrot": (ramp("d8d2c0", "e8e3d4", "f4f1e7", "fffdf6"), ramp("9c4a14", "b85a1a", "cf6b22", "e2802e"), ["f08a1c", "4f9a2a"]),
    "sweet_berry": (ramp("b8475f", "cf5c74", "e27a90", "f19aac"), ramp("a3683a", "bd7d48", "d29257", "e1a768"), ["8e0c1e", "c2132a"]),
    "glow_berry": (ramp("d9a73a", "e8bb48", "f5cf5a", "ffe27a"), ramp("a3683a", "bd7d48", "d29257", "e1a768"), ["ff9c1a", "fff2a8"]),
    "honey": (ramp("c27a12", "dc931a", "eeac28", "fbc63d"), ramp("a3683a", "bd7d48", "d29257", "e1a768"), ["ffe08a", "8a5208"]),
    "cheese": (ramp("e7cf8e", "f1dca0", "f8e8b8", "fff4d2"), ramp("b8862f", "cf9d3d", "e2b452", "f0c766"), ["d64a3a", "ffcc4c"]),
}


def cake_textures(name, frost, sponge, toppings):
    rnd = random.Random(zlib.crc32(name.encode()) & 0xFFFF)
    # top: frosting with a slightly darker rim and toppings
    top = Canvas()
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            top.set(x, y, frost[1] if edge else frost[2 if (x * 7 + y * 3) % 6 else 3])
    for i in range(7):
        x, y = rnd.randrange(2, 14), rnd.randrange(2, 14)
        top.set(x, y, hexc(toppings[i % len(toppings)]))
    top.save(f"block/{name}_cake_top.png")

    side = Canvas()
    drip = [rnd.randint(1, 3) for _ in range(16)]
    for x in range(16):
        for y in range(8, 16):
            r = y - 8
            if r < drip[x]:
                side.set(x, y, frost[2] if r < drip[x] - 1 else frost[1])
            else:
                side.set(x, y, frost[1] if r == 5 else sponge[2 if (x + y * 3) % 7 else 1])
    side.save(f"block/{name}_cake_side.png")

    inner = Canvas()
    for x in range(16):
        for y in range(8, 16):
            r = y - 8
            if r < 1:
                inner.set(x, y, frost[2])
            elif r == 5:
                inner.set(x, y, frost[1])
            else:
                inner.set(x, y, sponge[2 if (x * 5 + y) % 9 else 3])
    for i in range(4):
        inner.set(rnd.randrange(16), rnd.randrange(10, 16), sponge[1])
    inner.save(f"block/{name}_cake_inner.png")
    noise_tile(sponge, zlib.crc32(name.encode()) & 0xFF, blotch=0.15).save(f"block/{name}_cake_bottom.png")

    # item icon: a cake seen from the front-top, like the vanilla icon style (drawn here)
    icon = Canvas()
    for y in range(7, 14):
        for x in range(1, 15):
            icon.set(x, y, sponge[2] if y < 13 else sponge[1])
    for x in range(1, 15):
        if x % 2:
            icon.set(x, 7 + (x % 3), frost[2])
    for y in range(2, 9):
        half = 6.6 * math.sqrt(max(0.0, 1 - ((y - 5.5) / 3.6) ** 2))
        for x in range(16):
            if abs(x + 0.5 - 8) <= half:
                icon.set(x, y, frost[3] if y < 5 else frost[2])
    for x, y in [(5, 4), (9, 3), (11, 5), (7, 6)]:
        icon.set(x, y, hexc(toppings[(x + y) % len(toppings)]))
    icon.outer_outline(scale(sponge[0], 0.7))
    icon.save(f"item/{name}_cake.png")


# --------------------------------------------------------------------------- emerald gear

EMERALD = ramp("0a4a22", "117a37", "17a346", "3dd06a", "9ff2b8")
EMERALD_OUTLINE = hexc("06301a")
STICK = ramp("3b2410", "5c3a1b", "7d5227")
STICK_OUTLINE = hexc("2a190a")


def draw_handle(cv, x0, y0, x1, y1, size=16, w=0.55):
    for x, y, t in thick_line(x0, y0, x1, y1, w, size):
        cv.set(x, y, STICK[2] if (x + y) % 3 else STICK[1])


def draw_emerald(cv, pixels, light_axis=(1, -1)):
    if not pixels:
        return
    xs = [p[0] for p in pixels]
    ys = [p[1] for p in pixels]
    for x, y, *_ in pixels:
        t = ((x - min(xs)) * -light_axis[0] + (y - min(ys)) * -light_axis[1])
        span = max(1, (max(xs) - min(xs)) + (max(ys) - min(ys)))
        k = 0.85 - 0.7 * (t / span)
        cv.set(x, y, pick(EMERALD[:4], k + (0.08 if (x * 3 + y) % 4 == 0 else 0)))


def emerald_tools():
    # sword: blade from the guard up to the tip, highlight along one edge
    cv = Canvas()
    draw_handle(cv, 1.5, 14.5, 4, 12)
    blade = thick_line(5, 11, 13.6, 2.4, 0.9)
    draw_emerald(cv, blade)
    for x, y, t in thick_line(5.4, 10.2, 13, 2.6, 0.3):
        cv.set(x, y, EMERALD[4])
    for x, y, t in thick_line(3, 9, 7, 13, 0.6):  # cross guard
        cv.set(x, y, EMERALD[1])
    cv.set(13, 2, EMERALD[4])
    cv.outer_outline(EMERALD_OUTLINE)
    cv.save("item/emerald_sword.png")

    # pickaxe: arched head over a diagonal handle
    cv = Canvas()
    draw_handle(cv, 1, 15, 10, 6)
    head = []
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 3.2, y - 12.8)
            ang = math.degrees(math.atan2(12.8 - y, x - 3.2))
            if 9.3 <= d <= 11.2 and 0 <= ang <= 92:
                head.append((x, y))
    draw_emerald(cv, head)
    cv.outer_outline(EMERALD_OUTLINE)
    cv.save("item/emerald_pickaxe.png")

    # axe: wide blade to the upper right of the handle
    cv = Canvas()
    draw_handle(cv, 2, 15, 9.5, 4.5)
    head = [(x, y) for y in range(16) for x in range(16)
            if 6 <= x <= 14 and 0 <= y <= 9 and math.hypot(x - 9.5, y - 4.5) <= 5.3 and x + 2 >= y and not (x <= 8 and y >= 7)]
    draw_emerald(cv, head)
    for y in range(1, 8):
        cv.set(14 if 2 <= y <= 6 else 13, y, EMERALD[4])
    draw_handle(cv, 7.5, 7.5, 10.5, 3.5)
    cv.outer_outline(EMERALD_OUTLINE)
    cv.save("item/emerald_axe.png")

    # shovel: rounded scoop at the end of the handle
    cv = Canvas()
    draw_handle(cv, 1, 15, 9, 7)
    head = [(x, y) for y in range(16) for x in range(16) if seg_dist(x, y, 10, 6, 12.6, 3.4)[0] <= 2.2]
    draw_emerald(cv, head)
    cv.outer_outline(EMERALD_OUTLINE)
    cv.save("item/emerald_shovel.png")

    # hoe: an L-shaped blade
    cv = Canvas()
    draw_handle(cv, 1, 15, 10, 6)
    head = [(x, y, 0) for x, y, _ in thick_line(7, 3, 12.5, 3, 0.8)] + [(x, y, 0) for x, y, _ in thick_line(12.5, 3, 12.5, 6.5, 0.7)]
    draw_emerald(cv, head)
    cv.outer_outline(EMERALD_OUTLINE)
    cv.save("item/emerald_hoe.png")

    # spear: inventory icon (16x16) and the long in-hand sprite (32x32)
    for size, rel in [(16, "item/emerald_spear.png"), (32, "item/emerald_spear_in_hand.png")]:
        cv = Canvas(size, size)
        k = size / 16
        draw_handle(cv, 0.5 * k, size - 1 - 0.5 * k, size - 6.2 * k, 5.2 * k, size, 0.55 if size == 16 else 0.75)
        tip = [(x, y) for y in range(size) for x in range(size)
               if seg_dist(x, y, size - 6 * k, 5.5 * k, size - 1.4 * k, 0.9 * k)[0] <= (1.25 * k) * (1 - seg_dist(x, y, size - 6 * k, 5.5 * k, size - 1.4 * k, 0.9 * k)[1] * 0.75)]
        draw_emerald(cv, tip)
        cv.outer_outline(EMERALD_OUTLINE)
        cv.save(rel)


# --------------------------------------------------------------------------- milk splash potion

def splash_milk():
    cv = Canvas()
    glass = hexc("c9d8e6")
    milk = ramp("dedad0", "eeebe3", "fbfaf6", "ffffff")
    for y in range(6, 15):
        for x in range(3, 14):
            if math.hypot(x - 8, (y - 10.2) * 1.15) <= 5.2:
                cv.set(x, y, milk[2] if y > 8 else milk[3])
    for x in range(6, 11):
        for y in range(3, 7):
            cv.set(x, y, glass if x in (6, 10) else milk[1] if y == 6 else hexc("e8f0f6"))
    cv.rect(6, 1, 10, 2, hexc("8a5a2c"))
    cv.rect(7, 1, 9, 1, hexc("b07a42"))
    cv.set(5, 9, milk[3])
    cv.set(5, 10, milk[3])
    cv.set(6, 8, hexc("ffffff"))
    for x, y in [(10, 12), (11, 11), (9, 13)]:
        cv.set(x, y, milk[0])
    cv.outer_outline(hexc("5b6f84"))
    cv.save("item/splash_potion_of_milk.png")


# --------------------------------------------------------------------------- sleeping bags

def sleeping_bags():
    pillow = Canvas()
    for y in range(16):
        for x in range(16):
            pillow.set(x, y, hexc("ece8de") if (x + y) % 5 else hexc("dcd6c8"))
    pillow.save("block/sleeping_bag_pillow.png")
    for color, value in DYES.items():
        base = hexc(value)
        if color == "white":
            base = hexc("e9ecec")
        dark, darker, light = scale(base, 0.78), scale(base, 0.6), mix(base, (255, 255, 255, 255), 0.25)
        # quilted top: diamond stitching
        top = Canvas()
        for y in range(16):
            for x in range(16):
                stitch = (x + y) % 8 == 0 or (x - y) % 8 == 0
                top.set(x, y, dark if stitch else (light if (x * 3 + y) % 11 == 0 else base))
        top.save(f"block/{color}_sleeping_bag.png")
        # head part: the bag opening folded back, lining visible
        head = Canvas()
        for y in range(16):
            for x in range(16):
                if y < 7:
                    head.set(x, y, hexc("d9cfb8") if (x + y) % 4 else hexc("c9bea5"))
                elif y == 7:
                    head.set(x, y, darker)
                else:
                    stitch = (x + y) % 8 == 0 or (x - y) % 8 == 0
                    head.set(x, y, dark if stitch else base)
        for x in range(16):
            head.set(x, 8, light)
        head.save(f"block/{color}_sleeping_bag_head.png")
        side = Canvas()
        for y in range(16):
            for x in range(16):
                side.set(x, y, dark if y % 16 >= 13 else base)
        for x in range(0, 16, 2):
            side.set(x, 12, hexc("c0c0c0"))  # zipper
        side.save(f"block/{color}_sleeping_bag_side.png")
        # item: rolled bag with two straps
        icon = Canvas()
        for y in range(4, 13):
            for x in range(2, 14):
                if (x - 2.5) ** 2 / 36 + 0 * y >= 0:
                    icon.set(x, y, light if y == 5 else base if y < 10 else dark)
        for y in range(5, 12):
            icon.set(13, y, darker)
            icon.set(14, y, dark if 6 <= y <= 10 else CLEAR)
        for x, y in [(12, 7), (13, 8), (12, 9)]:
            icon.set(x, y, darker)
        for sx in (5, 10):
            for y in range(4, 13):
                icon.set(sx, y, hexc("5a3a20"))
        icon.outer_outline(scale(base, 0.45))
        icon.save(f"item/{color}_sleeping_bag.png")


# --------------------------------------------------------------------------- fort blankets and pillow fight

def fort_blankets():
    for color, value in DYES.items():
        base = hexc(value)
        if color == "white":
            base = hexc("eef0f0")
        dark = scale(base, 0.8)
        cv = Canvas()
        for y in range(16):
            for x in range(16):
                fold = y in (5, 6, 11, 12)
                border = x in (0, 15) or y in (0, 15)
                cv.set(x, y, dark if fold or border else base)
        for x in range(0, 16, 3):
            cv.set(x, 0, scale(base, 0.65))
            cv.set(x, 15, scale(base, 0.65))
        cv.save(f"block/{color}_fort_blanket.png")


def milk_arrow():
    """Item: tip at the bottom left dripping milk, cream fletching at the top right, milk drops around."""
    shaft = ramp("3b2410", "5c3a1b", "7d5227")
    cv = Canvas()
    for i in range(9):
        x, y = 4 + i, 11 - i
        cv.set(x, y, shaft[2] if i % 2 else shaft[1])
        cv.set(x + 1, y, shaft[0])
    for x, y, c in [(12, 1, "fbf6e8"), (13, 1, "e9e0c8"), (14, 2, "e9e0c8"), (14, 3, "fbf6e8"), (11, 2, "d8ccb0"), (13, 3, "bfb293"),
                    (12, 4, "d8ccb0"), (11, 3, "fbf6e8"), (13, 2, "fffdf6")]:
        cv.set(x, y, hexc(c))
    for x, y, c in [(2, 13, "f4f6f8"), (3, 13, "dfe5ea"), (2, 12, "ffffff"), (3, 12, "c9d1d8"), (4, 12, "aab3bb"), (1, 14, "ffffff"),
                    (3, 14, "8c959e"), (2, 14, "e9edf0"), (4, 13, "fffdf6"), (5, 13, "fbf6e8")]:
        cv.set(x, y, hexc(c))
    cv.outer_outline(hexc("2a1a0c"))
    for x, y, c in [(0, 4, "fbf6e8"), (4, 2, "efe6cf"), (6, 5, "fffdf6"), (9, 9, "efe6cf"), (12, 8, "fbf6e8"), (7, 13, "fffdf6"),
                    (14, 10, "efe6cf"), (1, 9, "fbf6e8"), (10, 13, "e9e0c8")]:
        cv.set(x, y, hexc(c))
    cv.save("item/milk_arrow.png")

    # Entity texture: same 32x32 layout as an arrow (side view on top, tail view below), drawn new.
    ent = Canvas(32, 32)
    for x in range(32):
        ent.set(x, 2, shaft[1] if x % 3 else shaft[2])
    head = ["ffffff", "f4f6f8", "dfe5ea", "c9d1d8"]
    for y, row in enumerate(["###.", ".###", "####", ".###", "###."]):
        for x, ch in enumerate(row):
            if ch == "#":
                ent.set(x, y, hexc(head[(x + y) % 4]))
    for y, row in enumerate([".###", "###.", "####", "###.", ".###"]):
        for x, ch in enumerate(row):
            if ch == "#":
                ent.set(28 + x, y, hexc("fbf6e8" if (x + y) % 2 else "e9e0c8"))
    for x in (13, 14, 17, 18):
        ent.set(x, 1, hexc("fffdf6"))
        ent.set(x, 3, hexc("fffdf6"))
    for y in range(5, 10):
        ent.set(2, y, hexc("e9e0c8"))
        ent.set(7, y, hexc("e9e0c8"))
    for x in range(10):
        ent.set(x, 7, hexc("fbf6e8"))
    ent.save("entity/projectiles/milk_arrow.png")


def sift_water_bucket():
    """A plain iron-grey bucket (drawn here) holding pale, mineral-teal Sift Water."""
    cv = Canvas()
    metal = ramp("4a4f55", "6f767d", "9aa2aa", "c7ced5")
    water = ramp("3fae98", "5fcab3", "8fe3cf", "c4f5ea")
    for y in range(4, 15):
        half = 6 - (y - 4) * 0.25
        for x in range(16):
            if abs(x + 0.5 - 8) <= half:
                cv.set(x, y, metal[1] if x < 8 else metal[2])
    for x in range(3, 13):
        cv.set(x, 4, metal[3])
        cv.set(x, 5, water[2] if 4 <= x <= 11 else metal[3])
        cv.set(x, 6, water[1] if 4 <= x <= 11 else metal[2])
    for x, y in [(5, 5), (9, 6), (7, 5)]:
        cv.set(x, y, water[3])
    for x in range(4, 12):
        cv.set(x, 1 if x in (4, 11) else 0, metal[0]) if False else None
    for x, y in [(3, 3), (4, 2), (5, 1), (6, 1), (7, 1), (8, 1), (9, 1), (10, 1), (11, 2), (12, 3)]:
        cv.set(x, y, metal[0])
    cv.outer_outline(hexc("2a2e33"))
    cv.save("item/sift_water_bucket.png")


def main():
    cheese_textures()
    bowl_textures()
    for name, (frost, sponge, toppings) in CAKES.items():
        cake_textures(name, frost, sponge, toppings)
    emerald_tools()
    splash_milk()
    sleeping_bags()
    fort_blankets()
    sifter_textures()
    pumpkin_faces()
    gunpowder_trail()
    books_and_icon()
    milk_arrow()
    sift_water_bucket()
    print("textures written to", TEX)



# --------------------------------------------------------------------------- sifter (from the reference block)

def sifter_textures():
    metal = ramp("141416", "232326", "333338", "45454b", "5c5c63", "76767e")
    def frame(seed):
        cv = noise_tile(metal[1:4], seed, blotch=0.12)
        for i in range(16):
            for e in (0, 15):
                cv.set(i, e, metal[0])
                cv.set(e, i, metal[0])
            cv.set(i, 1, metal[4])
            cv.set(1, i, metal[4])
            cv.set(i, 14, metal[1])
            cv.set(14, i, metal[1])
        for cx, cy in [(2, 2), (13, 2), (2, 13), (13, 13)]:
            cv.set(cx, cy, metal[5])
        return cv

    top = frame(51)
    for gy in range(3):
        for gx in range(3):
            x0, y0 = 3 + gx * 4, 3 + gy * 4
            for y in range(y0, y0 + 3):
                for x in range(x0, x0 + 3):
                    top.set(x, y, metal[0] if (x, y) != (x0, y0) else metal[1])
    for i in range(3, 13):
        for k in (6, 10):
            top.set(i, k, metal[4])
            top.set(k, i, metal[4])
    top.save("block/sifter_top.png")

    front = frame(52)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d <= 5.6:
                ang = math.degrees(math.atan2(y - 7.5, x - 7.5)) % 90
                blade = 12 <= ang <= 40 and d >= 1.5
                front.set(x, y, metal[4] if blade else metal[0])
            elif d <= 6.4:
                front.set(x, y, metal[3])
    front.set(7, 7, metal[5])
    front.set(8, 8, metal[5])
    front.save("block/sifter_front.png")

    side = frame(53)
    # small embossed sieve emblem (a funnel over three dots)
    for x, y in [(5, 5), (6, 5), (7, 5), (8, 5), (9, 5), (10, 5), (6, 6), (9, 6), (7, 7), (8, 7), (7, 8), (8, 8)]:
        side.set(x, y, metal[5])
    for x in (6, 8, 10):
        side.set(x - 1, 10, metal[4])
    side.save("block/sifter_side.png")
    frame(54).save("block/sifter_bottom.png")


# --------------------------------------------------------------------------- carved pumpkin faces

FACES = {
    "grin": [
        "................", "................", "................", "...##......##...",
        "..####....####..", "..####....####..", "................", "................",
        "..############..", "..#.##.##.##.#..", "..############..", "...##########...",
        ".....##.###.....", "................", "................", "................"],
    "creeper": [
        "................", "................", "................", "..####....####..",
        "..####....####..", "..####....####..", "......####......", "....########....",
        "....########....", "....###..###....", "....###..###....", "................",
        "................", "................", "................", "................"],
    "spooky": [
        "................", "................", "..##........##..", "..###......###..",
        "...###....###...", "...####..####...", "................", "................",
        ".#..#..#..#..#..", ".##############.", "..############..", "...#..#..#..#...",
        "................", "................", "................", "................"],
    "happy": [
        "................", "................", "................", "...##......##...",
        "..#..#....#..#..", ".#....#..#....#.", "................", "................",
        ".#............#.", ".##..........##.", "..############..", "...##########...",
        ".....######.....", "................", "................", "................"],
    "fangs": [
        "................", "................", "...###....###...", "..#####..#####..",
        "..##.##..##.##..", "...###....###...", "................", "................",
        "..############..", "..#..######..#..", "..############..", "...##########...",
        "................", "................", "................", "................"],
    "surprised": [
        "................", "................", "...###....###...", "..##.##..##.##..",
        "..#...#..#...#..", "..##.##..##.##..", "...###....###...", "................",
        "......####......", ".....######.....", ".....##..##.....", ".....######.....",
        "......####......", "................", "................", "................"],
    "sleepy": [
        "................", "................", "................", "................",
        "..#####..#####..", "...###....###...", "................", "............#...",
        "...........#....", "....#.....####..", ".....######.....", "......####......",
        "................", "................", "................", "................"],
}


def pumpkin_faces():
    carved = (hexc("2a1304"), hexc("4a250a"), hexc("6b3a12"))
    lit = (hexc("ffb52e"), hexc("ffd84a"), hexc("fff3a8"))
    for name, rows in FACES.items():
        for suffix, (deep, mid, rim) in (("", carved), ("_lit", lit)):
            cv = Canvas()
            for y, row in enumerate(rows):
                for x, ch in enumerate(row):
                    if ch == "#":
                        above = y > 0 and rows[y - 1][x] == "#"
                        below = y < 15 and rows[y + 1][x] == "#"
                        cv.set(x, y, rim if not above else (deep if below else mid))
            cv.save(f"block/pumpkin_face_{name}{suffix}.png")


# --------------------------------------------------------------------------- gunpowder trail

def gunpowder_trail():
    for suffix, pal in (("", ramp("3a3a3a", "5e5e5e", "858585", "b0b0b0")), ("_lit", ramp("a33a08", "e2650f", "ffa424", "ffe873"))):
        rnd = random.Random(77)
        dot = Canvas()
        for y in range(16):
            for x in range(16):
                if math.hypot(x - 7.5, y - 7.5) <= 3.8 and rnd.random() < 0.9:
                    dot.set(x, y, pal[rnd.randrange(len(pal))])
        dot.save(f"block/gunpowder_trail_dot{suffix}.png")
        line = Canvas()
        for y in range(0, 6):
            for x in range(5, 11):
                if rnd.random() < 0.85:
                    line.set(x, y, pal[rnd.randrange(len(pal))])
        line.save(f"block/gunpowder_trail_line{suffix}.png")


# --------------------------------------------------------------------------- books and icon

def book(cover, spine, accent_pixels, accent, rel):
    cv = Canvas()
    for y in range(2, 15):
        for x in range(3, 13):
            cv.set(x, y, cover if x > 4 else spine)
    for y in range(3, 14):
        cv.set(13, y, hexc("efe6cf"))
    for x, y in accent_pixels:
        cv.set(x, y, accent)
    cv.outer_outline(scale(spine, 0.6))
    cv.save(rel)


def books_and_icon():
    redstone = [(7, 5), (9, 5), (8, 6), (7, 7), (9, 7), (8, 8), (10, 8), (6, 9), (8, 10), (9, 11)]
    book(hexc("8a1d1d"), hexc("5c1010"), redstone, hexc("ff3b2e"), "item/redstone_guide.png")
    cv = Canvas()
    for y in range(2, 15):
        for x in range(3, 13):
            cv.set(x, y, hexc("a87a4a") if x > 4 else hexc("6b4a2b"))
    for y in range(3, 14):
        cv.set(13, y, hexc("efe6cf"))
    for (x, y), c in zip([(7, 5), (10, 6), (8, 9), (11, 10), (6, 11)], ["3c6edc", "f39a2c", "5d8f2e", "c0221a", "8932b8"]):
        cv.set(x, y, hexc(c))
        cv.set(x + 1, y, hexc(c))
    cv.outer_outline(hexc("3a2614"))
    cv.save("item/sketchbook.png")

    icon = cheese_tile().image().resize((128, 128), Image.NEAREST)
    icon.save(TEX.parent / "icon.png")



if __name__ == "__main__":
    main()
