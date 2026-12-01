"""Текстура духа-светлячка (32x32). UV совпадают с AstralWispModel."""
import numpy as np
from PIL import Image

OUT = "src/main/resources/assets/learningbook/textures/entity/astral_wisp.png"
R = np.random.default_rng(20261202)
PINK = (224, 112, 255); VIO = (142, 92, 255); LAV = (184, 173, 223)
YEL = (245, 226, 122); YEL_L = (255, 245, 180); YEL_D = (214, 180, 80); EYE = (27, 18, 51)

BOXES = {"head": (0, 0, 5, 5, 5), "eye": (0, 10, 1, 2, 1),
         "tail1": (0, 14, 4, 4, 4), "tail2": (0, 22, 3, 3, 3), "tail3": (0, 28, 2, 2, 2)}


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


def head(face, x, y, fw, fh):
    cx, cy = (fw - 1) / 2, (fh - 1) / 2
    dist = max(abs(x - cx), abs(y - cy)) / max(cx, cy, 1)
    c = lerp(YEL_L, YEL, dist)
    if face in ("back", "top", "bottom"):
        c = lerp(YEL, PINK, 0.45 if face != "back" else 0.7)   # затылок переходит в розовое свечение
    elif face in ("left", "right"):
        c = lerp(YEL, YEL_D, 0.3 + 0.4 * (x / max(1, fw - 1) if face == "right" else 1 - x / max(1, fw - 1)))
    if R.random() < 0.06:
        c = lerp(c, (255, 255, 255), 0.4)
    return c + (255,)


def tail(alpha, a, b):
    def f(face, x, y, fw, fh):
        c = lerp(a, b, R.random() * 0.5 + (0.3 if face in ("bottom", "back") else 0))
        if R.random() < 0.1:
            c = lerp(c, LAV, 0.6)
        return c + (alpha,)
    return f


im = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); px = im.load()
paint(px, "head", head)
paint(px, "eye", lambda *a: EYE + (255,))
paint(px, "tail1", tail(235, PINK, VIO))
paint(px, "tail2", tail(190, PINK, VIO))
paint(px, "tail3", tail(140, VIO, LAV))
im.save(OUT); print("saved", OUT)
