"""Текстура астрального ската (128x64). UV совпадают с AstralRayModel.
Запуск из корня репозитория: python3 tools/gen_ray_texture.py"""
import numpy as np
from PIL import Image

OUT = "src/main/resources/assets/learningbook/textures/entity/astral_ray.png"
R = np.random.default_rng(20261205)
BLUE = (79, 184, 255); VIO = (142, 92, 255); LAV = (184, 173, 223); LILAC = (158, 140, 214)
PINK = (224, 112, 255); DEEP = (44, 29, 90); WHITE = (255, 255, 255)

# имя: (u, v, w, h, d)
BOXES = {"body": (0, 0, 16, 3, 20), "wing": (0, 24, 16, 1, 14), "tail0": (72, 0, 3, 1, 6),
         "tail1": (90, 0, 2, 1, 6), "tail2": (72, 8, 2, 1, 6), "blade": (0, 40, 6, 1, 8),
         "stalk": (106, 0, 1, 1, 6), "lantern": (88, 8, 4, 4, 4)}


def lerp(a, b, t):
    t = max(0.0, min(1.0, t)); return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def faces(u, v, w, h, d):
    return {"right": (u, v + d, d, h), "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h),
            "back": (u + 2 * d + w, v + d, w, h), "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d)}


def paint(px, name, fn):
    for fname, (x0, y0, fw, fh) in faces(*BOXES[name]).items():
        for y in range(fh):
            for x in range(fw):
                px[x0 + x, y0 + y] = fn(fname, x, y, fw, fh)


def body(face, x, y, fw, fh):
    if face == "top":                                         # лавандово-сиреневая спина, светлые края, пятна
        edge = min(x, fw - 1 - x, y, fh - 1 - y)
        c = lerp(LILAC, VIO, 0.25 + 0.2 * (y / max(1, fh - 1)))
        if edge == 0:
            c = lerp(c, LAV, 0.8)
        if abs(x - (fw - 1) / 2) < 1.5 and y % 5 == 2:        # хребтовые отметины
            c = lerp(c, BLUE, 0.7)
        if R.random() < 0.06:
            c = lerp(c, WHITE, 0.4)
        return c + (255,)
    if face == "bottom":
        return lerp(LAV, WHITE, 0.25) + (255,)
    return lerp(LAV, LILAC, 0.5) + (255,)


def wing(face, x, y, fw, fh):
    # Только верх/низ: тонкие плоскости. Боковые грани прозрачны. Пластина сужается к концу (внешний край = большой x).
    if face not in ("top", "bottom"):
        return (0, 0, 0, 0)
    if x >= 8:
        half = 6.8 - (x - 8) * 0.62
        if abs(y - (fh - 1) / 2) > half:
            return (0, 0, 0, 0)
    edge = min(x, fw - 1 - x, y, fh - 1 - y)
    c = lerp(LILAC, VIO, 0.3) if face == "top" else lerp(LAV, WHITE, 0.25)
    if x >= 13 or y in (0, fh - 1):
        c = lerp(c, LAV, 0.6)
    if (x * 2 + y) % 7 == 0:                                  # прожилки
        c = lerp(c, BLUE, 0.35)
    alpha = 235 if x < 10 else int(235 - (x - 9) * 14)        # к краю прозрачнее
    return c + (max(90, alpha),)


def tail(a, b):
    def f(face, x, y, fw, fh):
        t = (x + y) / max(1, fw + fh - 2)
        c = lerp(a, b, t)
        if (x + y) % 4 == 0:
            c = lerp(c, LAV, 0.4)
        return c + (240,)
    return f


def blade(face, x, y, fw, fh):
    c = lerp(LAV, BLUE, 0.35 if face != "bottom" else 0.1)
    if x in (0, fw - 1) or y in (0, fh - 1):
        c = lerp(c, WHITE, 0.4)
    if (x + 2 * y) % 5 == 0:
        c = lerp(c, VIO, 0.4)
    return c + (215,)


def stalk(face, x, y, fw, fh):
    return lerp(DEEP, VIO, 0.4 + 0.1 * (x % 2)) + (255,)


def lantern(face, x, y, fw, fh):
    cx, cy = (fw - 1) / 2, (fh - 1) / 2
    d = max(abs(x - cx), abs(y - cy)) / max(cx, cy, 1)
    return lerp(WHITE, PINK, min(1.0, d * 0.9 + 0.1)) + (255,)


im = Image.new("RGBA", (128, 64), (0, 0, 0, 0)); px = im.load()
paint(px, "body", body)
paint(px, "wing", wing)
paint(px, "tail0", tail(LILAC, VIO))
paint(px, "tail1", tail(VIO, LILAC))
paint(px, "tail2", tail(LILAC, VIO))
paint(px, "blade", blade)
paint(px, "stalk", stalk)
paint(px, "lantern", lantern)
im.save(OUT); print("saved", OUT)
