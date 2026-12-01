"""Текстура астральной медузы (64x64). Рисуется с нуля; UV считаются так же, как у кубоидов Minecraft.
Регионы должны совпадать с AstralJellyfishModel: (u, v, w, h, d)."""
import numpy as np
from PIL import Image

OUT = "src/main/resources/assets/learningbook/textures/entity/astral_jellyfish.png"
R = np.random.default_rng(20261201)

LAV = (184, 173, 223)   # #B8ADDF
BLUE = (79, 184, 255)   # #4FB8FF
VIO = (142, 92, 255)    # #8E5CFF
PINK = (224, 112, 255)  # #E070FF
DEEP = (44, 29, 90)     # #2C1D5A
NIGHT = (27, 18, 51)    # #1B1233

BOXES = {
    "bell_low": (0, 0, 12, 4, 12),
    "bell_mid": (0, 16, 10, 4, 10),
    "bell_top": (0, 30, 6, 2, 6),
    "core":     (0, 38, 4, 4, 4),
    "arm":      (0, 46, 2, 5, 2),
    "tentacle": (16, 46, 1, 4, 1),
}


def lerp(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def faces(u, v, w, h, d):
    return {
        "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
        "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h),
        "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
    }


def paint(px, name, fn):
    for fname, (x0, y0, fw, fh) in faces(*BOXES[name]).items():
        for y in range(fh):
            for x in range(fw):
                px[x0 + x, y0 + y] = fn(fname, x, y, fw, fh)


def shell(base, rim, alpha, bottom_tint):
    def f(face, x, y, fw, fh):
        if face == "bottom":
            c = lerp(base, bottom_tint, 0.55); a = alpha
        elif face == "top":
            c = lerp(base, (255, 255, 255), 0.25); a = alpha + 25
        else:
            t = y / max(1, fh - 1)             # низ яруса светлее — «кромка»
            c = lerp(base, rim, t ** 2); a = alpha + int(40 * t)
        if R.random() < 0.07:                   # редкие яркие пиксели
            c = lerp(c, (255, 255, 255), 0.5); a = min(255, a + 40)
        return c + (min(255, a),)
    return f


def core(face, x, y, fw, fh):
    cx, cy = (fw - 1) / 2, (fh - 1) / 2
    dist = max(abs(x - cx), abs(y - cy)) / max(cx, cy, 1)
    return lerp((255, 235, 255), PINK, dist) + (255,)


def arm(face, x, y, fw, fh):
    t = y / max(1, fh - 1)
    c = lerp(PINK, VIO, t)
    if R.random() < 0.15:
        c = lerp(c, LAV, 0.5)
    return c + (235,)


def tentacle(face, x, y, fw, fh):
    t = y / max(1, fh - 1)
    c = lerp(VIO, BLUE, t * 0.7)
    if y == fh - 1:
        c = lerp(c, LAV, 0.7)                  # светящийся «узел» на стыке звена
    elif R.random() < 0.2:
        c = lerp(c, DEEP, 0.5)
    return c + (230,)


im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
px = im.load()
paint(px, "bell_low", shell(lerp(LAV, BLUE, 0.35), lerp(BLUE, (255, 255, 255), 0.35), 150, PINK))
paint(px, "bell_mid", shell(lerp(LAV, BLUE, 0.15), LAV, 150, PINK))
paint(px, "bell_top", shell(LAV, (255, 255, 255), 165, VIO))
paint(px, "core", core)
paint(px, "arm", arm)
paint(px, "tentacle", tentacle)
im.save(OUT)
print("saved", OUT)
