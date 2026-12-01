"""Текстура звёздного карпа (64x32). UV совпадают с StarCarpModel."""
import numpy as np
from PIL import Image

OUT = "src/main/resources/assets/learningbook/textures/entity/star_carp.png"
R = np.random.default_rng(20261203)
BLUE = (79, 184, 255); TEAL = (110, 226, 222); VIO = (142, 92, 255); LAV = (184, 173, 223)
PINK = (224, 112, 255); DEEP = (44, 29, 90); NIGHT = (27, 18, 51); WHITE = (255, 255, 255)

BOXES = {"body": (0, 0, 3, 4, 8), "head": (24, 0, 3, 3, 3), "tailbase": (38, 0, 1, 3, 3),
         "tailfin": (0, 14, 1, 6, 4), "dorsal": (12, 14, 1, 4, 5), "pect": (26, 14, 3, 1, 3)}


def lerp(a, b, t):
    t = max(0.0, min(1.0, t)); return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def faces(u, v, w, h, d):
    return {"right": (u, v + d, d, h), "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h),
            "back": (u + 2 * d + w, v + d, w, h), "top": (u, v, 0, 0), "bottom": (0, 0, 0, 0)} | \
           {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d)}


def paint(px, name, fn):
    for fname, (x0, y0, fw, fh) in faces(*BOXES[name]).items():
        for y in range(fh):
            for x in range(fw):
                px[x0 + x, y0 + y] = fn(fname, x, y, fw, fh)


def body(face, x, y, fw, fh):
    if face in ("top",):
        return lerp(VIO, BLUE, 0.3) + (255,)
    if face in ("bottom",):
        return lerp(TEAL, LAV, 0.5) + (255,)
    # боковины (left/right): z вдоль ширины 8 px, высота 4 px. Звёздчатый узел — крест 3x3 в центре.
    if face in ("left", "right") and fw == 8:
        if (x, y) in {(4, 1), (4, 2), (3, 1), (5, 1), (3, 2), (5, 2), (4, 0), (4, 3)} and not (x, y) in {(3, 1), (5, 1), (3, 2), (5, 2)}:
            return (lerp(PINK, WHITE, 0.7) if (x, y) == (4, 1) else PINK) + (255,)
        if (x, y) in {(3, 1), (5, 1), (3, 2), (5, 2)}:
            return lerp(PINK, VIO, 0.4) + (255,)
    t = y / max(1, fh - 1)
    c = lerp(BLUE, TEAL, 1 - t * 0.8)
    if R.random() < 0.08:
        c = lerp(c, WHITE, 0.35)
    return c + (255,)


def head(face, x, y, fw, fh):
    c = lerp(TEAL, BLUE, 0.2)
    if face in ("left", "right") and (x, y) == (1, 1):
        return NIGHT + (255,)                                 # глаза-квадраты по бокам головы
    return c + (255,)


def fin(a, b, alpha=235):
    def f(face, x, y, fw, fh):
        t = (x + y) / max(1, fw + fh - 2)
        c = lerp(a, b, t)
        if (x + 2 * y) % 3 == 0:                              # «прожилка» листа
            c = lerp(c, WHITE, 0.3)
        return c + (alpha,)
    return f


im = Image.new("RGBA", (64, 32), (0, 0, 0, 0)); px = im.load()
paint(px, "body", body)
paint(px, "head", head)
paint(px, "tailbase", fin(VIO, BLUE))
paint(px, "tailfin", fin(LAV, TEAL))
paint(px, "dorsal", fin(VIO, LAV))
paint(px, "pect", fin(TEAL, LAV))
im.save(OUT); print("saved", OUT)
