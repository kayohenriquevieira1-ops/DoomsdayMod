#!/usr/bin/env python3
"""Recorta icones 16x16 das skins 64x64 *_suit.png. Requer Pillow."""
from pathlib import Path

from PIL import Image

ASSETS = Path(__file__).resolve().parent / "src/main/resources/assets/aegischronicles/textures"
# arquivo do traje -> prefixo do item no jogo
SUITS = {"ironman": "iron_man", "captain": "captain", "doom": "doom", "thor": "thor"}

# frente de cada parte: (base_x, base_y, camada_x, camada_y, largura, altura)
HEAD = (8, 8, 40, 8, 8, 8)
BODY = (20, 20, 20, 36, 8, 12)
RIGHT_ARM = (44, 20, 44, 36, 4, 12)
LEFT_ARM = (36, 52, 52, 52, 4, 12)
RIGHT_LEG = (4, 20, 4, 36, 4, 12)
LEFT_LEG = (20, 52, 4, 52, 4, 12)


def front(skin, part):
    bx, by, ox, oy, w, h = part
    base = skin.crop((bx, by, bx + w, by + h))
    base.alpha_composite(skin.crop((ox, oy, ox + w, oy + h)))
    return base


def join(skin, parts, top=0, bottom=None):
    """Coloca as partes lado a lado (o lado direito do jogador fica a esquerda)."""
    images = [front(skin, p) for p in parts]
    bottom = images[0].height if bottom is None else bottom
    out = Image.new("RGBA", (sum(i.width for i in images), bottom - top))
    x = 0
    for image in images:
        out.paste(image.crop((0, top, image.width, bottom)), (x, 0))
        x += image.width
    return out


def icon(image, scale):
    image = image.resize((image.width * scale, image.height * scale), Image.Resampling.NEAREST)
    out = Image.new("RGBA", (16, 16))
    out.paste(image, ((16 - image.width) // 2, (16 - image.height) // 2))
    return out


def main():
    target = ASSETS / "item"
    for suit, item in SUITS.items():
        source = ASSETS / "models/armor" / f"{suit}_suit.png"
        if not source.exists():
            print(f"AVISO: falta {source.name}; icones de {item} nao gerados")
            continue
        skin = Image.open(source).convert("RGBA")
        if skin.size != (64, 64):
            raise SystemExit(f"{source.name} tem {skin.size}; o esperado e 64x64")
        target.mkdir(parents=True, exist_ok=True)
        icons = {
            "helmet": icon(front(skin, HEAD), 2),
            "chestplate": icon(join(skin, (RIGHT_ARM, BODY, LEFT_ARM)), 1),
            "leggings": icon(join(skin, (RIGHT_LEG, LEFT_LEG), 0, 8), 2),
            "boots": icon(join(skin, (RIGHT_LEG, LEFT_LEG), 8, 12), 2),
        }
        for piece, image in icons.items():
            image.save(target / f"{item}_{piece}.png")
        print(f"icones de {item} gerados")


if __name__ == "__main__":
    main()
