#!/usr/bin/env python3
"""Gera os quatro ícones 16x16 de cada skin 64x64 (base + segunda camada)."""
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent
ASSETS = ROOT / "src/main/resources/assets/aegischronicles/textures"
ARMOR_DIR = ASSETS / "models/armor"
ITEM_DIR = ASSETS / "item"

SUITS = {
    "ironman": "iron_man",
    "captain": "captain",
    "doom": "doom",
    "thor": "thor",
}

# (base_x, base_y, overlay_x, overlay_y, width, height) — faces frontais do atlas.
HEAD = (8, 8, 40, 8, 8, 8)
BODY = (20, 20, 20, 36, 8, 12)
RIGHT_ARM = (44, 20, 44, 36, 4, 12)
LEFT_ARM = (36, 52, 52, 52, 4, 12)
RIGHT_LEG = (4, 20, 4, 36, 4, 12)
LEFT_LEG = (20, 52, 4, 52, 4, 12)


def front(skin: Image.Image, region: tuple[int, int, int, int, int, int]) -> Image.Image:
    bx, by, ox, oy, width, height = region
    base = skin.crop((bx, by, bx + width, by + height))
    overlay = skin.crop((ox, oy, ox + width, oy + height))
    base.alpha_composite(overlay)
    return base


def join(skin: Image.Image, regions: tuple, top: int = 0, bottom: int | None = None) -> Image.Image:
    pieces = [front(skin, region) for region in regions]
    crop_bottom = pieces[0].height if bottom is None else bottom
    result = Image.new("RGBA", (sum(piece.width for piece in pieces), crop_bottom - top))
    x = 0
    for piece in pieces:
        result.alpha_composite(piece.crop((0, top, piece.width, crop_bottom)), (x, 0))
        x += piece.width
    return result


def to_icon(image: Image.Image, scale: int) -> Image.Image:
    resized = image.resize(
        (image.width * scale, image.height * scale),
        Image.Resampling.NEAREST,
    )
    if resized.width > 16 or resized.height > 16:
        raise ValueError(f"Recorte {resized.size} excede o canvas 16x16")
    result = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    result.alpha_composite(resized, ((16 - resized.width) // 2, (16 - resized.height) // 2))
    return result


def main() -> None:
    missing = [
        str(ARMOR_DIR / f"{name}_suit.png")
        for name in SUITS
        if not (ARMOR_DIR / f"{name}_suit.png").is_file()
    ]
    if missing:
        raise SystemExit("ERRO: texturas obrigatórias ausentes:\n" + "\n".join(missing))

    ITEM_DIR.mkdir(parents=True, exist_ok=True)
    for suit, item in SUITS.items():
        source = ARMOR_DIR / f"{suit}_suit.png"
        with Image.open(source) as opened:
            skin = opened.convert("RGBA")

        if skin.size != (64, 64):
            raise SystemExit(f"ERRO: {source.name} tem {skin.size}; esperado 64x64")

        icons = {
            "helmet": to_icon(front(skin, HEAD), 2),
            "chestplate": to_icon(join(skin, (RIGHT_ARM, BODY, LEFT_ARM)), 1),
            "leggings": to_icon(join(skin, (RIGHT_LEG, LEFT_LEG), 0, 8), 2),
            "boots": to_icon(join(skin, (RIGHT_LEG, LEFT_LEG), 8, 12), 2),
        }

        for piece, image in icons.items():
            destination = ITEM_DIR / f"{item}_{piece}.png"
            image.save(destination, format="PNG")
            if image.size != (16, 16):
                raise SystemExit(f"ERRO: ícone {destination.name} não ficou 16x16")

        print(f"OK: 4 ícones 16x16 gerados para {suit}")


if __name__ == "__main__":
    main()
