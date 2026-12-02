#!/usr/bin/env python3
"""
Renders a terminal transcript (a text file) as a PNG, for the "running it" screenshots in the README.

Usage:  python3 tools/render_terminal.py <transcript.txt> <out.png> [title]   (requires Pillow)
Lines are coloured like a terminal: commands in cyan, passes and successes in green, failures in red.
"""
from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

FONT_CANDIDATES = [
    "/usr/share/fonts/truetype/jetbrains-mono/JetBrainsMono-Regular.ttf",
    "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf",
]
BG = (24, 26, 33)
BAR = (40, 43, 54)
TEXT = (210, 214, 222)
DIM = (130, 136, 150)
GREEN = (126, 211, 110)
RED = (240, 110, 110)
CYAN = (110, 200, 230)
YELLOW = (235, 200, 100)


def colour(line: str):
    low = line.lower()
    if line.startswith("$ "):
        return CYAN
    if "failed" in low or "error" in low:
        return RED
    if "passed" in low or "successful" in low or "ok:" in low or "screenshot" in low:
        return GREEN
    if line.startswith("> task") or line.startswith("> Task"):
        return DIM
    if "warn" in low:
        return YELLOW
    return TEXT


def render(lines: list[str], out: Path, title: str) -> None:
    font_path = next(p for p in FONT_CANDIDATES if Path(p).exists())
    font = ImageFont.truetype(font_path, 17)
    line_h = 24
    width = int(max(980, 48 + max(font.getlength(l) for l in lines)))
    height = 56 + line_h * len(lines) + 24
    img = Image.new("RGB", (width, height), BG)
    draw = ImageDraw.Draw(img)
    draw.rectangle([0, 0, width, 36], fill=BAR)
    for i, c in enumerate([(237, 106, 94), (245, 191, 79), (98, 197, 84)]):
        draw.ellipse([16 + i * 22, 12, 28 + i * 22, 24], fill=c)
    tw = draw.textlength(title, font=font)
    draw.text(((width - tw) / 2, 8), title, fill=DIM, font=font)
    y = 52
    for line in lines:
        draw.text((20, y), line, fill=colour(line), font=font)
        y += line_h
    img.save(out)


def main() -> None:
    src, out = Path(sys.argv[1]), Path(sys.argv[2])
    title = sys.argv[3] if len(sys.argv) > 3 else "Terminal"
    lines = [l.rstrip("\n").replace("\t", "    ") for l in src.read_text(encoding="utf-8").splitlines()]
    render(lines, out, title)


if __name__ == "__main__":
    main()
