#!/usr/bin/env python3
"""Gera as texturas base (designs genericos). Nao sobrescreve PNG existente; use --force."""
import struct
import sys
import zlib
from pathlib import Path

ASSETS = Path(__file__).resolve().parent / "src/main/resources/assets/doomsdaymod/textures"
FORCE = "--force" in sys.argv
CLEAR = (0, 0, 0, 0)

# id do item: (nome da textura de armadura, cor base, cor de detalhe)
SETS = {
    "doom": ("doom", (92, 62, 118), (184, 134, 72)),
    "iron_man": ("ironman", (38, 122, 126), (70, 74, 82)),
    "captain": ("cap", (126, 112, 58), (196, 110, 48)),
    "thor": ("thor", (214, 204, 178), (164, 92, 60)),
}

SHAPES = {
    "helmet": lambda x, y: 3 <= x <= 12 and 3 <= y <= 11 and not (5 <= x <= 10 and y >= 8),
    "chestplate": lambda x, y: (2 <= y <= 13 and 4 <= x <= 11) or (2 <= y <= 6 and 1 <= x <= 14),
    "leggings": lambda x, y: 4 <= x <= 11 and 2 <= y <= 14 and not (7 <= x <= 8 and y > 5),
    "boots": lambda x, y: 8 <= y <= 13 and (2 <= x <= 6 or 9 <= x <= 13),
}


def shade(color, factor):
    return tuple(max(0, min(255, int(c * factor))) for c in color) + (255,)


def metal(color, x, y, height):
    """Gradiente vertical, brilho diagonal e riscos de metal escovado."""
    factor = 1.2 - 0.45 * (y % height) / height
    if (x + y) % 11 < 2:
        factor += 0.15
    factor += ((x * 7 + y * 13) % 5 - 2) * 0.025
    return shade(color, factor)


def write_png(path, width, height, pixel):
    if path.exists() and not FORCE:
        return
    path.parent.mkdir(parents=True, exist_ok=True)
    raw = b"".join(
        b"\0" + b"".join(bytes(pixel(x, y)) for x in range(width)) for y in range(height))

    def chunk(tag, data):
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data))

    header = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header)
                     + chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b""))
    print("gerado", path.name)


def armor_pixel(base, trim):
    def pixel(x, y):
        if x >= 32 and y < 16:  # area dos detalhes em relevo e da capa
            return metal(trim, x, y, 16)
        if y % 6 == 5:  # juntas entre placas
            return shade(base, 0.55)
        return metal(base, x, y, 6)
    return pixel


def icon_pixel(shape, base, trim):
    def pixel(x, y):
        if not shape(x, y):
            return CLEAR
        edge = not all(shape(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        if edge:
            return shade(base, 0.45)
        if y in (5, 10):
            return metal(trim, x, y, 16)
        return metal(base, x, y, 16)
    return pixel


for item_id, (armor_name, base, trim) in SETS.items():
    for layer in (1, 2):
        write_png(ASSETS / "models/armor" / f"{armor_name}_layer_{layer}.png",
                  64, 32, armor_pixel(base, trim))
    for piece, shape in SHAPES.items():
        write_png(ASSETS / "item" / f"{item_id}_{piece}.png", 16, 16, icon_pixel(shape, base, trim))
