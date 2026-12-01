"""Текстуры осколочного призрака (64x64): основная и слой свечения. UV совпадают с ShardWraithModel."""
import numpy as np
from PIL import Image

OUT = "src/main/resources/assets/learningbook/textures/entity/shard_wraith.png"
OUT_GLOW = "src/main/resources/assets/learningbook/textures/entity/shard_wraith_glow.png"
R = np.random.default_rng(20261204)
NIGHT = (20, 26, 46); DEEP = (30, 42, 70); DARK2 = (14, 18, 34)
CY = (79, 184, 255); CY_L = (150, 240, 240); TEAL = (110, 226, 222); WHITE = (235, 255, 255)

BOXES = {"head": (0, 0, 8, 8, 8), "torso": (0, 16, 8, 10, 4), "robe": (0, 32, 6, 8, 4),
         "arm": (32, 16, 3, 10, 3), "blade": (32, 32, 1, 3, 10), "shard": (0, 48, 2, 3, 1), "horn": (8, 48, 2, 4, 1)}


def lerp(a, b, t):
    t = max(0.0, min(1.0, t)); return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def faces(u, v, w, h, d):
    return {"right": (u, v + d, d, h), "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h),
            "back": (u + 2 * d + w, v + d, w, h), "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d)}


def paint(base, glow, name, fn):
    for face, (x0, y0, fw, fh) in faces(*BOXES[name]).items():
        for y in range(fh):
            for x in range(fw):
                c, g = fn(face, x, y, fw, fh)
                base[y0 + y, x0 + x] = c + (255,)
                if g is not None:
                    glow[y0 + y, x0 + x] = g + (255,)


def dark(strength=0.0):
    c = lerp(NIGHT, DEEP, R.random() * 0.5 + strength)
    if R.random() < 0.04:
        c = lerp(c, TEAL, 0.25)                    # редкие бирюзовые крапинки
    return c


def head(face, x, y, fw, fh):
    if face == "front":
        # большие глаза по бокам лица + маленькая «прорезь» по центру
        if x in (1, 2) and 3 <= y <= 5:
            c = CY_L if (x, y) != (1, 3) else WHITE
            return c, c
        if x in (5, 6) and 3 <= y <= 5:
            c = CY_L if (x, y) != (6, 3) else WHITE
            return c, c
        if x in (3, 4) and y == 4:
            return TEAL, TEAL
    if face in ("left", "right") and x in (3, 4) and 3 <= y <= 4:
        return CY, CY                              # боковое свечение
    return dark(), None


def body(face, x, y, fw, fh):
    if face == "front" and (x, y) in ((3, 4), (4, 4), (3, 5), (4, 5)):
        c = lerp(CY, TEAL, 0.5)
        return c, c                                # «ядро» на груди
    return dark(0.05), None


def robe(face, x, y, fw, fh):
    if y >= fh - 2 and (x + y) % 2 == 0:
        return DARK2, None                         # рваный низ
    return dark(), None


def shard(face, x, y, fw, fh):
    t = (x + y) / max(1, fw + fh - 2)
    c = lerp(CY_L, CY, t)
    return c, c


def blade(face, x, y, fw, fh):
    c = lerp(CY_L, CY, (x + y) / max(1, fw + fh - 2))
    if (x + 2 * y) % 5 == 0:
        c = lerp(c, WHITE, 0.5)
    return c, c


def arm(face, x, y, fw, fh):
    if y >= fh - 2:
        return CY, CY                              # светящаяся кисть
    return dark(), None


def main():
    base = np.zeros((64, 64, 4), dtype=np.uint8)
    glow = np.zeros((64, 64, 4), dtype=np.uint8)
    for name, fn in (("head", head), ("torso", body), ("robe", robe), ("arm", arm),
                     ("blade", blade), ("shard", shard), ("horn", shard)):
        paint(base, glow, name, fn)
    Image.fromarray(base, "RGBA").save(OUT)
    Image.fromarray(glow, "RGBA").save(OUT_GLOW)
    print("ok")


if __name__ == "__main__":
    main()
