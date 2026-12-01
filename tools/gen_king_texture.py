"""Текстуры кристального короля (128x128): основная и слой свечения. UV совпадают с CrystalKingModel.
Золото в палитру не вводится. Запуск из корня репозитория: python3 tools/gen_king_texture.py"""
import numpy as np
from PIL import Image

OUT = "src/main/resources/assets/learningbook/textures/entity/crystal_king.png"
OUT_GLOW = "src/main/resources/assets/learningbook/textures/entity/crystal_king_glow.png"
R = np.random.default_rng(20261206)
NIGHT = (27, 18, 51); DEEP = (44, 29, 90); VIO = (142, 92, 255); VIO_D = (96, 60, 180)
LAV = (184, 173, 223); BLUE = (79, 184, 255); PINK = (224, 112, 255); WHITE = (255, 255, 255)

# имя: (u, v, w, h, d)
BOXES = {"head": (0, 0, 8, 8, 8), "crown": (32, 0, 9, 2, 9), "prong": (68, 0, 1, 4, 1), "prong_big": (72, 0, 1, 6, 1),
         "gem": (76, 0, 2, 2, 1), "torso": (0, 16, 8, 12, 4), "skirt": (24, 16, 8, 8, 4), "arm": (48, 16, 3, 10, 3),
         "pad": (60, 16, 4, 2, 4), "b16": (0, 40, 2, 16, 1), "b13": (6, 40, 2, 13, 1), "b10": (12, 40, 2, 10, 1),
         "b8": (18, 40, 2, 8, 1)}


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


def shade(a, b, k=0.5):
    return lerp(a, b, R.random() * k)


def head(face, x, y, fw, fh):
    if face == "front":
        if y in (3, 4) and x in (1, 2, 5, 6):                 # глаза: светлая лаванда с розовым зрачком
            c = PINK if x in (2, 5) else lerp(LAV, WHITE, 0.6)
            return c, c
        if y == 6 and 2 <= x <= 5:
            return NIGHT, None                               # строгий рот-полоса
    if face in ("left", "right") and x in (3, 4) and y == 3:
        return PINK, PINK
    return shade(VIO_D, VIO, 0.7), None


def crown(face, x, y, fw, fh):
    c = lerp(LAV, WHITE, 0.15 + 0.25 * R.random())
    if face in ("front", "back", "left", "right") and (x + y) % 3 == 0:
        c = lerp(c, VIO, 0.25)
    return c, None


def prong(face, x, y, fw, fh):
    c = lerp(LAV, WHITE, 0.2 + 0.5 * (1 - y / max(1, fh - 1)))
    return c, lerp(c, BLUE, 0.3)


def gem(face, x, y, fw, fh):
    c = lerp(PINK, WHITE, 0.55 if (x, y) == (0, 0) else 0.0)
    return c, c


def torso(face, x, y, fw, fh):
    edge = x in (0, fw - 1) or y == 0
    if face in ("front", "back") and (x in (3, 4)) and y > 0:
        return lerp(LAV, VIO, 0.5), None                      # лавандовая вертикальная отделка
    if face == "front" and (x, y) in ((3, 5), (4, 5), (3, 6), (4, 6)):
        c = lerp(PINK, WHITE, 0.4 if (x, y) == (3, 5) else 0.0)
        return c, c                                           # розовый камень на груди
    if edge and face in ("front", "back"):
        return lerp(LAV, DEEP, 0.4), None
    if y >= fh - 1:
        return lerp(LAV, DEEP, 0.3), None                     # нижний кант
    return shade(NIGHT, DEEP, 0.9), None


def skirt(face, x, y, fw, fh):
    if y >= fh - 1:
        return lerp(LAV, DEEP, 0.2), None                     # лавандовый подол
    if face in ("front", "back") and x in (3, 4):
        return lerp(LAV, VIO, 0.6), None
    return shade(NIGHT, DEEP, 0.8), None


def arm(face, x, y, fw, fh):
    if y >= fh - 3:
        return lerp(LAV, DEEP, 0.2), None                     # лавандовая манжета
    return shade(NIGHT, DEEP, 0.8), None


def pad(face, x, y, fw, fh):
    return lerp(LAV, WHITE, 0.3 * R.random()), None


def blade(color_a, color_b):
    def f(face, x, y, fw, fh):
        t = y / max(1, fh - 1)                                # y=0 — острие
        c = lerp(lerp(color_a, WHITE, 0.45), color_b, t)
        if x == 0 and face in ("front", "back"):
            c = lerp(c, WHITE, 0.25)
        return c, lerp(c, WHITE, 0.1)
    return f


def main():
    base = np.zeros((128, 128, 4), dtype=np.uint8)
    glow = np.zeros((128, 128, 4), dtype=np.uint8)
    for name, fn in (("head", head), ("crown", crown), ("prong", prong), ("prong_big", prong), ("gem", gem),
                     ("torso", torso), ("skirt", skirt), ("arm", arm), ("pad", pad),
                     ("b16", blade(BLUE, VIO)), ("b13", blade(VIO, VIO_D)),
                     ("b10", blade(BLUE, VIO)), ("b8", blade(VIO, VIO_D))):
        paint(base, glow, name, fn)
    Image.fromarray(base, "RGBA").save(OUT)
    Image.fromarray(glow, "RGBA").save(OUT_GLOW)
    print("ok")


if __name__ == "__main__":
    main()
