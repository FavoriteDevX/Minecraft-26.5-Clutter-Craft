#!/usr/bin/env python3
"""
Builds docs/cover.png (the README cover) from the real in-game screenshots in docs/screenshots.

Usage:  python3 tools/make_cover.py      (requires Pillow)
"""
from __future__ import annotations

from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parent.parent
SHOTS = ROOT / "docs/screenshots"
TILES = ["13_bed_sheets", "05_cakes", "15_disco_cube", "16_cushion_fort", "03_placed_food", "22_pumpkin_faces"]
BOLD = ["/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf"]


def font(size):
    path = next(p for p in BOLD if Path(p).exists())
    return ImageFont.truetype(path, size)


def main() -> None:
    width, height = 1600, 800
    cols, rows = 3, 2
    tw, th = width // cols, height // rows
    cover = Image.new("RGB", (width, height))
    for i, name in enumerate(TILES):
        path = SHOTS / f"{name}.jpg"
        if not path.exists():
            continue
        im = Image.open(path).convert("RGB")
        scale = max(tw / im.width, th / im.height)
        im = im.resize((int(im.width * scale) + 1, int(im.height * scale) + 1), Image.LANCZOS)
        left, top = (im.width - tw) // 2, (im.height - th) // 2
        cover.paste(im.crop((left, top, left + tw, top + th)), ((i % cols) * tw, (i // cols) * th))

    # darken the middle band and write the title over it
    band = Image.new("L", (width, height), 0)
    d = ImageDraw.Draw(band)
    d.rectangle([0, height // 2 - 130, width, height // 2 + 130], fill=175)
    band = band.filter(ImageFilter.GaussianBlur(40))
    cover = Image.composite(Image.new("RGB", (width, height), (14, 12, 10)), cover, band)

    draw = ImageDraw.Draw(cover)
    title, sub = "CLUTTER CRAFT", "Minecraft 26.5  ·  new recipes, new items, new uses for everything"
    tf, sf = font(124), font(34)
    tx = (width - draw.textlength(title, font=tf)) / 2
    for dx, dy in [(6, 6), (4, 4)]:
        draw.text((tx + dx, height // 2 - 110 + dy), title, font=tf, fill=(62, 38, 8))
    draw.text((tx, height // 2 - 110), title, font=tf, fill=(255, 204, 76))
    sx = (width - draw.textlength(sub, font=sf)) / 2
    draw.text((sx + 3, height // 2 + 48 + 3), sub, font=sf, fill=(0, 0, 0))
    draw.text((sx, height // 2 + 48), sub, font=sf, fill=(240, 236, 226))
    out = ROOT / "docs/cover.png"
    out.parent.mkdir(parents=True, exist_ok=True)
    cover.save(out, optimize=True)
    print("cover written to", out)


if __name__ == "__main__":
    main()
