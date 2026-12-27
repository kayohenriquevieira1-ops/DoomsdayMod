#!/usr/bin/env python3
"""Gera armaduras (128x64) e icones (32x32) com designs proprios. Requer Pillow.
Nao sobrescreve PNG existente; use --force."""
import random
import sys
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageFilter

ASSETS = Path(__file__).resolve().parent / "src/main/resources/assets/doomsdaymod/textures"
FORCE = "--force" in sys.argv
S = 2  # pixels de textura por unidade UV do modelo

# id do item: (textura, base, detalhe, brilho, material)
SETS = {
    "doom": ("doom", (92, 62, 118), (184, 134, 72), (255, 176, 40), "metal"),
    "iron_man": ("ironman", (38, 122, 126), (78, 82, 94), (235, 60, 200), "metal"),
    "captain": ("cap", (126, 112, 58), (196, 110, 48), (90, 230, 120), "fibra"),
    "thor": ("thor", (214, 204, 178), (164, 92, 60), (130, 90, 255), "metal"),
}


def mul(color, factor, alpha=255):
    return tuple(max(0, min(255, int(c * factor))) for c in color[:3]) + (alpha,)


def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (255,)


class Canvas:
    def __init__(self, w, h, seed):
        self.img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        self.px = self.img.load()
        self.rng = random.Random(seed)

    def fill(self, box, color, material="metal"):
        """Preenche com gradiente vertical e micro-variacao de material."""
        x0, y0, x1, y1 = box
        for y in range(y0, y1):
            streak = self.rng.uniform(-0.07, 0.07)
            for x in range(x0, x1):
                f = 1.12 - 0.26 * (y - y0) / max(1, y1 - y0 - 1)
                if material == "metal":  # escovado: riscos horizontais
                    f += streak + self.rng.uniform(-0.025, 0.025)
                    if (x - x0 + (y - y0) // 2) % 13 in (0, 1):
                        f += 0.09
                elif material == "fibra":  # trama tatica
                    f += (0.07 if (x + y) % 2 else -0.07) + self.rng.uniform(-0.03, 0.03)
                else:  # tecido pesado: dobras verticais
                    f += (-0.12, -0.04, 0.08, 0.02)[(x // 2) % 4] + self.rng.uniform(-0.05, 0.05)
                self.px[x, y] = mul(color, f)

    def bevel(self, box):
        """Topo e esquerda 25% mais claros; base e direita 35% mais escuras."""
        x0, y0, x1, y1 = box
        for y in range(y0, y1):
            for x in range(x0, x1):
                if x == x1 - 1 or y == y1 - 1:
                    self.px[x, y] = mul(self.px[x, y], 0.65)
                elif x == x0 or y == y0:
                    self.px[x, y] = mul(self.px[x, y], 1.25)

    def plate(self, box, color, material="metal"):
        self.fill(box, color, material)
        self.bevel(box)

    def seam(self, x0, x1, y):
        """Linha de painel: 1px de sombra + 1px de brilho."""
        for x in range(x0, x1):
            self.px[x, y] = mul(self.px[x, y], 0.5)
            self.px[x, y + 1] = mul(self.px[x, y + 1], 1.3)

    def vseam(self, x, y0, y1):
        for y in range(y0, y1):
            self.px[x, y] = mul(self.px[x, y], 0.5)
            self.px[x + 1, y] = mul(self.px[x + 1, y], 1.3)

    def rivet(self, x, y):
        self.px[x, y] = mul(self.px[x, y], 1.6)
        self.px[x + 1, y] = mul(self.px[x + 1, y], 1.15)
        self.px[x, y + 1] = mul(self.px[x, y + 1], 0.9)
        self.px[x + 1, y + 1] = mul(self.px[x + 1, y + 1], 0.45)

    def glow(self, box, color):
        """Gradiente radial: centro quase branco, borda na cor viva."""
        x0, y0, x1, y1 = box
        cx, cy = (x0 + x1 - 1) / 2, (y0 + y1 - 1) / 2
        rx, ry = max(1.0, (x1 - x0) / 2), max(1.0, (y1 - y0) / 2)
        for y in range(y0, y1):
            for x in range(x0, x1):
                t = min(1.0, (((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2) ** 0.5)
                self.px[x, y] = mix((250, 250, 250), color, t)


def faces(u, v, w, h, d):
    """Retangulos (ja em 2x) das faces de uma caixa do modelo humanoide."""
    def r(x, y, fw, fh):
        return (x * S, y * S, (x + fw) * S, (y + fh) * S)
    return {
        "top": r(u + d, v, w, d), "bottom": r(u + d + w, v, w, d),
        "right": r(u, v + d, d, h), "front": r(u + d, v + d, w, h),
        "left": r(u + d + w, v + d, d, h), "back": r(u + 2 * d + w, v + d, w, h),
    }


HEAD = faces(0, 0, 8, 8, 8)
BODY = faces(16, 16, 8, 12, 4)
ARM = faces(40, 16, 4, 12, 4)
LEG = faces(0, 16, 4, 12, 4)
SIDES = ("right", "front", "left", "back")


def rows(face, top, bottom):
    """Faixa de uma face, em pixels 2x contados a partir do topo dela."""
    x0, y0, x1, _ = face
    return (x0, y0 + top, x1, y0 + bottom)


def helmet(c, base, trim, glow, mat):
    for name in SIDES + ("top",):
        c.plate(HEAD[name], base, mat)
    x, y, x1, y1 = HEAD["front"]
    c.plate((x + 1, y, x1 - 1, y + 5), base, mat)         # testa
    c.plate((x + 6, y, x + 10, y + 5), trim)              # crista
    c.plate((x + 1, y + 5, x1 - 1, y + 11), trim)         # moldura do visor
    c.glow((x + 3, y + 7, x + 7, y + 9), glow)            # visor
    c.glow((x + 9, y + 7, x + 13, y + 9), glow)
    c.plate((x, y + 11, x + 5, y1), base, mat)            # protecoes laterais
    c.plate((x1 - 5, y + 11, x1, y1), base, mat)
    c.plate((x + 5, y + 11, x1 - 5, y1), trim)            # queixo
    for gy in (y + 12, y + 14):
        c.seam(x + 6, x1 - 6, gy)
    for name in ("right", "left"):
        sx, sy, sx1, _ = HEAD[name]
        c.plate((sx + 4, sy + 5, sx1 - 4, sy + 13), trim)  # disco lateral
        c.rivet(sx + 7, sy + 8)
    tx, ty, tx1, ty1 = HEAD["top"]
    c.plate((tx + 6, ty, tx + 10, ty1), trim)


def cuirass(c, item_id, base, trim, glow, mat):
    for name in SIDES:
        c.plate(BODY[name], base, mat)
    c.plate(BODY["top"], trim)
    x, y, x1, y1 = BODY["front"]
    c.plate((x, y, x + 8, y + 10), base, mat)             # peitorais
    c.plate((x + 8, y, x1, y + 10), base, mat)
    c.plate((x + 3, y, x1 - 3, y + 3), trim)              # gola
    for top in (11, 14, 17):                              # abdomen
        c.plate((x + 3, y + top, x1 - 3, y + top + 3), base, mat)
    c.plate((x, y + 20, x1, y1), trim)                    # cinto
    c.rivet(x + 2, y + 21)
    c.rivet(x1 - 4, y + 21)
    for rx in (x + 1, x1 - 3):
        c.rivet(rx, y + 2)
    if item_id == "iron_man":                             # duas faixas de luz
        c.glow((x + 2, y + 4, x + 4, y + 10), glow)
        c.glow((x1 - 4, y + 4, x1 - 2, y + 10), glow)
    elif item_id == "captain":                            # divisas
        for i in range(6):
            for dx in (x + 2 + i, x1 - 3 - i):
                c.px[dx, y + 4 + i // 2] = mul(glow, 1.0)
                c.px[dx, y + 7 + i // 2] = mul(glow, 0.65)
    else:                                                 # runas
        for dx, dy in ((2, 4), (2, 5), (3, 6), (2, 7), (2, 8), (13, 4), (12, 5), (13, 6), (13, 7), (12, 8)):
            c.px[x + dx, y + dy] = mix((250, 250, 250), glow, 0.6)
    bx, by, bx1, by1 = BODY["back"]
    c.vseam(bx + 7, by + 1, by1 - 4)
    c.seam(bx, bx1, by + 9)
    c.plate((bx, by + 20, bx1, by1), trim)


def arms(c, base, trim, glow, mat):
    for name in SIDES:
        f = ARM[name]
        c.plate(rows(f, 0, 24), base, mat)
        c.plate(rows(f, 0, 8), trim)                      # ombreira
        c.seam(f[0], f[2], f[1] + 4)
        c.rivet(f[0] + 1, f[1] + 1)
        c.rivet(f[2] - 3, f[1] + 1)
        c.plate(rows(f, 10, 15), base, mat)               # cotovelo
        c.plate(rows(f, 16, 24), trim)                    # manopla
        c.seam(f[0], f[2], f[1] + 19)
    c.plate(ARM["top"], trim)
    x, y, x1, _ = ARM["front"]
    c.glow((x + 3, y + 21, x1 - 3, y + 23), glow)


def boots(c, base, trim, mat):
    for name in SIDES:
        f = LEG[name]
        c.plate(rows(f, 12, 24), base, mat)
        c.plate(rows(f, 12, 16), trim)                    # cano
        c.seam(f[0], f[2], f[1] + 19)
        c.plate(rows(f, 21, 24), trim)                    # sola
        c.rivet(f[0] + 1, f[1] + 17)
    c.plate(LEG["bottom"], trim)


def leggings(c, base, trim, glow, mat):
    for name in SIDES:
        c.plate(rows(BODY[name], 16, 24), base, mat)
        c.plate(rows(BODY[name], 18, 22), trim)           # cinto
        f = LEG[name]
        c.plate(rows(f, 0, 9), base, mat)                 # coxa
        c.plate(rows(f, 9, 16), trim)                     # joelheira
        c.plate(rows(f, 16, 24), base, mat)               # canela
        c.seam(f[0], f[2], f[1] + 4)
        c.rivet(f[0] + 1, f[1] + 11)
        c.rivet(f[2] - 3, f[1] + 11)
    x, y, x1, _ = BODY["front"]
    c.glow((x + 6, y + 18, x + 10, y + 22), glow)         # fivela


def armor_layers(item_id, name, base, trim, glow, mat):
    one = Canvas(128, 64, name + "1")
    helmet(one, base, trim, glow, mat)
    cuirass(one, item_id, base, trim, glow, mat)
    arms(one, base, trim, glow, mat)
    boots(one, base, trim, mat)
    # area (32,0)-(64,16): pecas em relevo e capa
    cloth = "tecido" if item_id in ("doom", "thor") else "metal"
    one.plate((64, 0, 128, 32), trim, cloth)
    one.plate((66, 2, 86, 30), trim, cloth)               # face externa da capa
    one.plate((88, 2, 108, 30), trim, cloth)
    # area (56,16): joia em relevo
    one.plate((112, 32, 124, 38), trim)
    one.glow((114, 34, 118, 38), glow)

    two = Canvas(128, 64, name + "2")
    leggings(two, base, trim, glow, mat)
    two.plate((64, 0, 128, 32), trim)
    return one.img, two.img


ICON_SHAPES = {
    "helmet": [[(7, 12), (10, 6), (15, 4), (16, 4), (21, 6), (24, 12), (24, 24), (19, 27),
                (19, 19), (12, 19), (12, 27), (7, 24)]],
    "chestplate": [[(3, 9), (9, 4), (13, 7), (18, 7), (22, 4), (28, 9), (27, 16), (23, 15),
                    (22, 27), (9, 27), (8, 15), (4, 16)]],
    "leggings": [[(8, 4), (23, 4), (25, 28), (18, 28), (16, 14), (15, 14), (13, 28), (6, 28)]],
    "boots": [[(6, 8), (13, 8), (13, 27), (3, 27), (3, 22), (6, 20)],
              [(18, 8), (25, 8), (25, 20), (28, 22), (28, 27), (18, 27)]],
}


def icon(item_id, piece, base, trim, glow, mat):
    mask = Image.new("L", (32, 32), 0)
    draw = ImageDraw.Draw(mask)
    for polygon in ICON_SHAPES[piece]:
        draw.polygon(polygon, fill=255)

    c = Canvas(32, 32, item_id + piece)
    c.fill((0, 0, 32, 32), base, mat)
    bands = {"helmet": (9, 13), "chestplate": (20, 24), "leggings": (4, 8), "boots": (8, 12)}
    top, bottom = bands[piece]
    c.plate((0, top, 32, bottom), trim)
    if piece == "helmet":
        c.glow((10, 14, 15, 18), glow)
        c.glow((17, 14, 22, 18), glow)
    elif piece == "chestplate":
        c.vseam(15, 8, 20)
        c.glow((13, 11, 19, 17), glow)
    elif piece == "leggings":
        c.plate((0, 17, 32, 21), trim)
        c.glow((13, 5, 19, 8), glow)
    else:
        c.seam(0, 32, 18)
        c.plate((0, 24, 32, 28), trim)

    # profundidade: chanfro seguindo a silhueta
    m = mask.load()
    for y in range(1, 31):
        for x in range(1, 31):
            if not m[x, y]:
                continue
            if not (m[x + 1, y] and m[x, y + 1]):
                c.px[x, y] = mul(c.px[x, y], 0.65)
            elif not (m[x - 1, y] and m[x, y - 1]):
                c.px[x, y] = mul(c.px[x, y], 1.25)
    spec = {"helmet": (11, 8), "chestplate": (8, 9), "leggings": (10, 10), "boots": (8, 14)}[piece]
    for dx, dy, f in ((0, 0, 1.9), (1, 0, 1.5), (0, 1, 1.5), (1, -1, 1.3)):
        p = (spec[0] + dx, spec[1] + dy)
        c.px[p] = mul(c.px[p], f)

    out = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    ring = ImageChops.subtract(mask.filter(ImageFilter.MaxFilter(3)), mask)
    out.paste((18, 16, 22, 255), (0, 0), ring)
    out.paste(c.img, (0, 0), mask)
    return out


def save(img, path):
    if path.exists() and not FORCE:
        return
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)
    print("gerado", path.name)


for item_id, (name, base, trim, glow, mat) in SETS.items():
    one, two = armor_layers(item_id, name, base, trim, glow, mat)
    save(one, ASSETS / "models/armor" / f"{name}_layer_1.png")
    save(two, ASSETS / "models/armor" / f"{name}_layer_2.png")
    for piece in ICON_SHAPES:
        save(icon(item_id, piece, base, trim, glow, mat), ASSETS / "item" / f"{item_id}_{piece}.png")
