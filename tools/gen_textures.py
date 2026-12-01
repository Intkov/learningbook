#!/usr/bin/env python3
"""Generates all textures of the altar module (32x32, same scale as the base mod).
Palette is derived from the existing assets: near-black rock, violet veins, blue crystals;
new accent = red (blue-red sacrifice energy). Run: python3 tools/gen_textures.py"""
import os, math
import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "learningbook", "textures")
S = 32

ROCK_D = (14, 12, 22); ROCK_M = (30, 26, 44); ROCK_L = (52, 44, 72)
VIO = (84, 52, 140); VIO_L = (122, 79, 208); VIO_D = (34, 28, 58)
BLU = (58, 109, 240); BLU_L = (139, 200, 253); BLU_W = (216, 240, 255)
RED = (168, 20, 60); RED_L = (224, 48, 90); RED_W = (255, 143, 168)
STONE = (62, 63, 76); STONE_L = (125, 127, 141); STONE_D = (34, 28, 58)


def out(rel):
    p = os.path.join(ROOT, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    return p


def vnoise(seed, cell=4, w=S, h=S):
    """tileable value noise 0..1"""
    r = np.random.default_rng(seed)
    n = max(2, w // cell)
    g = r.random((n, n))
    t = np.tile(g, (3, 3))
    im = Image.fromarray((t * 255).astype("uint8")).resize((3 * w, 3 * h), Image.BILINEAR)
    return np.asarray(im, dtype=float)[h:2 * h, w:2 * w] / 255.0


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def base_rock(seed, dark=ROCK_D, light=ROCK_M, extra=ROCK_L):
    n = vnoise(seed, 4) * 0.6 + vnoise(seed + 1, 2) * 0.4
    im = Image.new("RGBA", (S, S))
    px = im.load()
    r = np.random.default_rng(seed + 9)
    for y in range(S):
        for x in range(S):
            c = lerp(dark, light, min(1, n[y, x] * 1.3))
            if r.random() < 0.04:
                c = lerp(c, extra, 0.6)
            px[x, y] = c + (255,)
    return im


def cracks(im, seed, color=VIO, count=3, glow=None):
    r = np.random.default_rng(seed)
    px = im.load()
    for _ in range(count):
        x, y = int(r.integers(0, S)), int(r.integers(0, S))
        d = r.choice([(1, 0), (0, 1), (1, 1), (1, -1)])
        for _ in range(int(r.integers(8, 18))):
            px[x % S, y % S] = color + (255,)
            if glow is not None and r.random() < 0.25:
                px[(x + 1) % S, y % S] = glow + (255,)
            if r.random() < 0.4:
                d = (int(r.choice([-1, 0, 1])) or d[0], int(r.choice([-1, 0, 1])) or d[1])
            x += d[0]; y += d[1]
    return im


def shard(draw, x, y, h, w, kind, up=True):
    """pixel crystal: kind 'b' blue / 'r' red"""
    base, light, white = (BLU, BLU_L, BLU_W) if kind == "b" else (RED_L, RED_W, (255, 220, 230))
    dark = BLU if kind == "r" else RED
    sgn = -1 if up else 1
    for i in range(h):
        taper = 1 - i / max(1, h) * 0.9
        ww = max(1, int(round(w * taper)))
        yy = y + sgn * i
        draw.rectangle([x - ww // 2, yy, x - ww // 2 + ww - 1, yy], fill=base + (255,))
        draw.point((x - ww // 2, yy), fill=light + (255,))
        draw.point((x - ww // 2 + ww - 1, yy), fill=(lerp(base, (0, 0, 0), 0.35)) + (255,))
    draw.point((x - (1 if w > 2 else 0), y + sgn * max(0, h // 3)), fill=white + (255,))


def inclusions(im, seed, n, bigger=False):
    r = np.random.default_rng(seed)
    d = ImageDraw.Draw(im)
    for i in range(n):
        x, y = int(r.integers(3, S - 3)), int(r.integers(5, S - 3))
        k = "b" if r.random() < 0.55 else "r"
        shard(d, x, y, int(r.integers(4, 8 if bigger else 6)), int(r.integers(2, 4)), k, up=bool(r.random() < 0.7))


def save(im, rel):
    im.save(out(rel))


def rune(im, ox, oy, scale, color, glow, kind=0):
    """abstract sigils (not letters): ring+dot, triangle, diamond, chain of dots"""
    d = ImageDraw.Draw(im)
    k = scale
    c = (ox + 2 * k, oy + 3 * k)
    shapes = {
        0: lambda f, w: (d.ellipse([c[0] - 2 * k, c[1] - 2 * k, c[0] + 2 * k, c[1] + 2 * k], outline=f, width=w), d.point(c, fill=f)),
        1: lambda f, w: d.polygon([(c[0], c[1] - 3 * k), (c[0] - 2 * k, c[1] + 2 * k), (c[0] + 2 * k, c[1] + 2 * k)], outline=f),
        2: lambda f, w: (d.polygon([(c[0], c[1] - 3 * k), (c[0] + 2 * k, c[1]), (c[0], c[1] + 3 * k), (c[0] - 2 * k, c[1])], outline=f), d.line([c[0] - 2 * k, c[1], c[0] + 2 * k, c[1]], fill=f)),
        3: lambda f, w: [d.rectangle([c[0] - 1, c[1] + j * 2 * k - 2 * k, c[0], c[1] + j * 2 * k - 2 * k + 1], fill=f) for j in range(3)],
    }
    shapes[kind % 4](glow + (255,), 2 if k > 1 else 1)
    shapes[kind % 4](color + (255,), 1)


# ------------------------------------------------------------------ blocks
def crystal_rock():
    for i, (seed, cnt, big) in enumerate([(11, 2, False), (23, 4, False), (37, 6, True)]):
        im = base_rock(seed)
        cracks(im, seed + 5, VIO_D, 3)
        cracks(im, seed + 6, VIO, 1)
        inclusions(im, seed + 7, cnt, big)
        save(im, f"block/crystal_rock_{i}.png")


def brick_pattern(seed, light=STONE_L, mid=STONE, dark=STONE_D, seam=ROCK_D):
    im = Image.new("RGBA", (S, S), mid + (255,))
    px = im.load()
    n = vnoise(seed, 2)
    for y in range(S):
        for x in range(S):
            px[x, y] = lerp(mid, light, n[y, x] * 0.5) + (255,)
    d = ImageDraw.Draw(im)
    for y in (0, 15, 16, 31):
        d.line([0, y, S, y], fill=seam + (255,))
    for (y0, y1, xs) in [(1, 14, (8, 24)), (17, 30, (0, 16))]:
        for x in xs:
            d.line([x, y0, x, y1], fill=seam + (255,))
    for y in (1, 17):
        d.line([0, y, S, y], fill=light + (255,))
    return im


def polished():
    im = base_rock(61, (24, 20, 36), (44, 38, 62), (70, 60, 96))
    d = ImageDraw.Draw(im)
    for y in (0, 15, 16, 31):
        d.line([0, y, S, y], fill=ROCK_D + (255,))
    for x in (0, 15, 16, 31):
        d.line([x, 0, x, S], fill=ROCK_D + (255,))
    for x, y in [(2, 2), (18, 2), (2, 18), (18, 18)]:
        d.rectangle([x, y, x + 10, y + 1], fill=(88, 72, 128, 255))
        d.point((x + 5, y + 5), fill=BLU_L + (255,))
    save(im, "block/polished_crystal_rock.png")


def ritual_rune():
    im = brick_pattern(5, (92, 94, 110), (54, 55, 68), STONE_D)
    d = ImageDraw.Draw(im)
    d.rectangle([4, 4, 27, 27], fill=ROCK_D + (255,), outline=VIO + (255,))
    for i, (cx, cy, col) in enumerate([(6, 6, "b"), (18, 6, "r"), (6, 18, "r"), (18, 18, "b")]):
        rune(im, cx + 1, cy, 2, BLU_L if col == "b" else RED_W, BLU if col == "b" else RED, i)
    save(im, "block/ritual_rune_block.png")


def attuned_rock():
    im = base_rock(71, (16, 10, 24), (38, 24, 54), (74, 44, 96))
    cracks(im, 72, RED, 4, glow=BLU)
    cracks(im, 73, RED_L, 2, glow=None)
    cracks(im, 74, BLU, 2, glow=RED)
    inclusions(im, 75, 3)
    save(im, "block/attuned_crystal_rock.png")


def soils():
    top = base_rock(81, (22, 14, 36), (60, 34, 84), (96, 56, 130))
    cracks(top, 82, ROCK_D, 5)
    cracks(top, 83, VIO_L, 2)
    d = ImageDraw.Draw(top)
    r = np.random.default_rng(84)
    for _ in range(5):
        x, y = int(r.integers(1, S - 1)), int(r.integers(1, S - 1))
        d.point((x, y), fill=RED_L + (255,))
    save(top, "block/distorted_earth_top.png")
    side = base_rock(85, (20, 12, 32), (50, 28, 70), (80, 48, 110))
    sd = ImageDraw.Draw(side)
    for x in range(S):
        h = 3 + int((vnoise(86, 4)[0][x]) * 5)
        sd.line([x, 0, x, h], fill=lerp((96, 56, 130), (60, 34, 84), 0.4) + (255,))
        sd.point((x, h), fill=VIO + (255,))
    cracks(side, 87, ROCK_D, 3)
    save(side, "block/distorted_earth_side.png")
    save(base_rock(88, (18, 12, 28), (40, 26, 58), (60, 40, 80)), "block/distorted_earth_bottom.png")
    # attuned
    atop = Image.open(out("block/distorted_earth_top.png")).convert("RGBA")
    cracks(atop, 91, RED, 5, glow=BLU)
    cracks(atop, 92, RED_L, 3)
    cracks(atop, 93, BLU, 2, glow=RED)
    save(atop, "block/attuned_earth_top.png")
    aside = Image.open(out("block/distorted_earth_side.png")).convert("RGBA")
    cracks(aside, 94, RED, 3, glow=BLU)
    save(aside, "block/attuned_earth_side.png")


def altar():
    side = brick_pattern(101, (84, 86, 102), (48, 49, 62), STONE_D)
    d = ImageDraw.Draw(side)
    d.rectangle([0, 11, 31, 20], fill=ROCK_D + (255,))
    d.line([0, 11, 31, 11], fill=VIO + (255,)); d.line([0, 20, 31, 20], fill=VIO + (255,))
    for i in range(4):
        rune(side, 2 + i * 8, 13, 1, BLU_L if i % 2 == 0 else RED_W, BLU if i % 2 == 0 else RED, i)
    save(side, "block/sacrifice_altar_side.png")
    top = brick_pattern(102, (92, 94, 110), (58, 59, 72), STONE_D)
    d = ImageDraw.Draw(top)
    d.rectangle([2, 2, 29, 29], outline=VIO + (255,))
    for (x, y, k) in [(4, 4, "b"), (24, 4, "r"), (4, 24, "r"), (24, 24, "b")]:
        d.rectangle([x, y, x + 3, y + 3], fill=ROCK_D + (255,), outline=(VIO_L + (255,)))
        d.point((x + 1, y + 1), fill=(BLU_L if k == "b" else RED_W) + (255,))
    save(top, "block/sacrifice_altar_top.png")
    bot = brick_pattern(103, (70, 72, 86), (40, 41, 52), STONE_D)
    save(bot, "block/sacrifice_altar_bottom.png")
    # animated energy surface: 8 frames
    frames = 8
    sheet = Image.new("RGBA", (S, S * frames))
    for f in range(frames):
        im = Image.new("RGBA", (S, S))
        px = im.load()
        ph = f / frames * 2 * math.pi
        for y in range(S):
            for x in range(S):
                dx, dy = x - 15.5, y - 15.5
                rad = math.hypot(dx, dy); ang = math.atan2(dy, dx)
                v = math.sin(ang * 3 + rad * 0.55 - ph) * 0.5 + math.sin(ang * 2 - rad * 0.3 + ph * 2) * 0.25 + 0.5
                t = max(0, min(1, v))
                red = lerp(RED, RED_L, t) if t > 0.5 else lerp(BLU, VIO_L, t * 2)
                col = lerp(BLU if t < 0.5 else RED_L, (30, 12, 60), 0.15 + 0.45 * (1 - t))
                col = lerp(col, red, 0.25); col = lerp(col, (20, 10, 44), 0.25)
                if t > 0.96:
                    col = lerp(col, BLU_L if (x // 3 + y // 3) % 2 else RED_L, 0.6)
                px[x, y] = col + (255,)
        sheet.paste(im, (0, f * S))
    sheet.save(out("block/sacrifice_altar_core.png"))
    with open(out("block/sacrifice_altar_core.png.mcmeta"), "w") as fh:
        fh.write('{"animation":{"frametime":3,"interpolate":true}}')


def cross_plant(draw_fn, rel, seed):
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    draw_fn(im, ImageDraw.Draw(im), np.random.default_rng(seed))
    save(im, rel)


def cluster():
    def f(im, d, r):
        shard(d, 16, 31, 20, 6, "b")
        shard(d, 9, 31, 12, 4, "r")
        shard(d, 23, 31, 14, 5, "r")
        shard(d, 4, 31, 7, 3, "b")
        shard(d, 28, 31, 9, 3, "b")
        d.rectangle([1, 30, 30, 31], fill=ROCK_M + (255,))
        for x in range(1, 31, 3):
            d.point((x, 29), fill=VIO + (255,))
    cross_plant(f, "block/crystal_cluster.png", 1)


def root():
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    r = np.random.default_rng(5)
    def branch(x, y, ang, ln, depth):
        for i in range(ln):
            x += math.cos(ang); y += math.sin(ang)
            ang += r.normal(0, 0.28)
            xi, yi = int(x) % S, int(y) % S
            d.point((xi, yi), fill=(46, 24, 62, 255))
            d.point(((xi + 1) % S, yi), fill=(70, 34, 90, 255))
            if i % 5 == 2:
                d.point((xi, yi), fill=(RED_L if r.random() < 0.5 else BLU_L) + (255,))
            if depth < 2 and r.random() < 0.12:
                branch(x, y, ang + r.choice([-1, 1]) * 0.8, ln // 2, depth + 1)
    for k in range(5):
        branch(16, 16, k * 1.25 + 0.3, 14, 0)
    d.ellipse([14, 14, 17, 17], fill=(46, 24, 62, 255)); d.point((15, 15), fill=RED_W + (255,))
    save(im, "block/energy_root.png")


def bloom():
    def f(im, d, r):
        for y in range(14, 32):
            d.point((15 + int(math.sin(y * 0.4) * 1.5), y), fill=(60, 36, 90, 255))
            d.point((16 + int(math.sin(y * 0.4) * 1.5), y), fill=(40, 24, 66, 255))
        for ang in range(0, 360, 45):
            a = math.radians(ang)
            for t in range(2, 8):
                x = int(16 + math.cos(a) * t * 1.2); y = int(10 + math.sin(a) * t * 0.9)
                d.point((x, y), fill=(lerp(BLU, BLU_L, t / 8)) + (255,))
        d.ellipse([13, 7, 18, 12], fill=RED_L + (255,)); d.point((15, 9), fill=RED_W + (255,))
        for (x, y) in [(6, 24), (25, 22), (10, 28)]:
            d.line([x, y, x, y - 5], fill=VIO + (255,)); d.point((x, y - 6), fill=BLU_L + (255,))
    cross_plant(f, "block/astral_bloom.png", 2)


def bark(seed, hue):
    im = Image.new("RGBA", (S, S))
    px = im.load()
    n = vnoise(seed, 2, S, S)
    r = np.random.default_rng(seed)
    cols = [(r.random()) for _ in range(S)]
    for y in range(S):
        for x in range(S):
            t = 0.35 * n[y, x] + 0.65 * (math.sin(x * 1.1 + cols[x] * 6) * 0.5 + 0.5)
            px[x, y] = lerp(hue[0], hue[1], t) + (255,)
    for x in range(0, S, 5):
        for y in range(S):
            if r.random() < 0.5:
                px[(x + int(r.integers(0, 2))) % S, y] = hue[2] + (255,)
    for _ in range(18):
        x, y = int(r.integers(0, S)), int(r.integers(0, S - 4))
        for k in range(int(r.integers(2, 5))):
            px[x, y + k] = (RED_L if r.random() < 0.65 else BLU_L) + (255,)
    return im


def veinwood():
    hue = ((28, 18, 40), (64, 40, 84), (14, 10, 22))
    save(bark(121, hue), "block/veinwood_log.png")
    top = Image.new("RGBA", (S, S))
    d = ImageDraw.Draw(top); px = top.load()
    for y in range(S):
        for x in range(S):
            rad = math.hypot(x - 15.5, y - 15.5)
            px[x, y] = (lerp((86, 52, 104), (52, 30, 70), (math.sin(rad * 1.2) * 0.5 + 0.5)) if rad < 14 else lerp((28, 18, 40), (64, 40, 84), 0.4)) + (255,)
    d.ellipse([13, 13, 18, 18], fill=RED + (255,)); d.point((15, 15), fill=RED_W + (255,)); d.point((16, 16), fill=BLU_L + (255,))
    save(top, "block/veinwood_log_top.png")
    pl = brick_pattern(125, (110, 70, 120), (82, 50, 94), (30, 18, 42), seam=(22, 12, 30))
    save(pl, "block/veinwood_planks.png")
    # leaves (cutout)
    lv = Image.new("RGBA", (S, S), (0, 0, 0, 0)); px = lv.load()
    r = np.random.default_rng(130)
    n = vnoise(131, 2)
    for y in range(S):
        for x in range(S):
            if n[y, x] > 0.36 or r.random() < 0.08:
                t = r.random()
                px[x, y] = (lerp((40, 34, 110), (88, 70, 190), t) if t > 0.15 else lerp(BLU, BLU_L, r.random())) + (255,)
    for _ in range(9):
        x, y = int(r.integers(0, S)), int(r.integers(0, S))
        if px[x, y][3]: px[x, y] = (RED_L if r.random() < 0.6 else RED_W) + (255,)
    save(lv, "block/veinwood_leaves.png")

    def sap(im, d, r):
        d.line([16, 31, 16, 18], fill=(64, 40, 84, 255), width=2)
        for (x, y, dx) in [(16, 20, -1), (16, 22, 1), (16, 17, 0)]:
            for k in range(1, 7):
                d.point((x + dx * k, y - k // 2 - (1 if dx == 0 else 0)), fill=lerp((58, 50, 150), BLU_L, k / 8) + (255,))
        d.ellipse([12, 8, 20, 15], fill=(88, 70, 190, 255)); d.point((16, 11), fill=RED_W + (255,))
    cross_plant(sap, "block/veinwood_sapling.png", 3)


# ------------------------------------------------------------------ items / particles
def items():
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.ellipse([7, 7, 24, 24], fill=(70, 70, 76, 255))
    d.ellipse([9, 9, 22, 22], fill=(190, 190, 196, 255))
    d.ellipse([11, 11, 20, 20], fill=(235, 235, 240, 255))
    d.ellipse([13, 12, 17, 16], fill=(255, 255, 255, 255))
    for (x, y) in [(8, 15), (23, 15), (15, 8), (15, 23)]:
        d.point((x, y), fill=(255, 255, 255, 255))
    d.rectangle([13, 3, 18, 6], fill=(60, 60, 66, 255))
    d.rectangle([14, 4, 17, 5], fill=(150, 150, 156, 255))
    d.point((15, 7), fill=(255, 255, 255, 255)); d.point((16, 6), fill=(230, 230, 235, 255))
    save(im, "item/soul_essence.png")
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    shard(d, 12, 26, 20, 7, "b"); shard(d, 20, 28, 16, 6, "r"); shard(d, 7, 28, 9, 4, "r")
    save(im, "item/resonance_crystal.png")
    for name, base, hi in [("soul_wisp", BLU_L, BLU_W), ("blood_mote", RED_L, RED_W)]:
        p = Image.new("RGBA", (8, 8), (0, 0, 0, 0)); d = ImageDraw.Draw(p)
        d.ellipse([1, 1, 6, 6], fill=base + (200,)); d.ellipse([2, 2, 5, 5], fill=hi + (255,))
        save(p, f"particle/{name}.png")


if __name__ == "__main__":
    crystal_rock(); polished(); ritual_rune(); attuned_rock(); soils(); altar()
    cluster(); root(); bloom(); veinwood(); items()
    print("textures ok")
