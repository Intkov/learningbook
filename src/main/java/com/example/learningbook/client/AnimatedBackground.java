package com.example.learningbook.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/**
 * Лёгкая анимация поверх существующих фонов учебника (bg_*.png). Сами текстуры не меняются и не заменяются:
 * рисуется только прозрачный оверлей — медленный световой блик и редкие мерцающие искры в цвете ветви.
 * Время берётся из системных часов, поэтому скорость не зависит от FPS. Позиции считаются от размера окна
 * на каждом кадре, поэтому изменение размера окна поддерживается. Эффект целиком клиентский, на прогрессию
 * и сервер не влияет. Выключить: {@link #ENABLED} = false.
 */
public final class AnimatedBackground {
    public static boolean ENABLED = true;

    private static final int MOTES = 20;
    private static final int MARGIN = 10;          // не заходим на рамку и орнамент по краям

    private AnimatedBackground() {
    }

    /** Вызывать сразу после отрисовки фона (и его затемнения), до текста и кнопок. */
    public static void draw(DrawContext g, Identifier bg, int x, int y, int w, int h) {
        if (!ENABLED || w < 4 * MARGIN || h < 4 * MARGIN) {
            return;
        }
        String id = branchOf(bg);
        int rgb;
        double speed;
        switch (id) {
            case "mechanisms" -> { rgb = 0x9CB4D8; speed = 0.6; }
            case "rituals" -> { rgb = 0xFF8C3C; speed = 1.4; }
            case "combat" -> { rgb = 0xC896B4; speed = 0.8; }
            case "sacrifice" -> { rgb = 0xE64664; speed = 1.0; }
            default -> { rgb = 0xB078FF; speed = 1.0; }          // astral и неизвестные
        }
        double t = Util.getMeasuringTimeMs() / 1000.0;
        int ix0 = x + MARGIN;
        int iy0 = y + MARGIN;
        int ix1 = x + w - MARGIN;
        int iy1 = y + h - MARGIN;
        int iw = ix1 - ix0;
        int ih = iy1 - iy0;

        // 1) Световой блик: мягкая полоса медленно идёт сверху вниз (цикл ~18 с), по краям цикла гаснет.
        double p = (t * speed / 18.0) % 1.0;
        double env = Math.sin(Math.PI * p);
        int peak = (int) (0x18 * env);
        if (peak > 0) {
            int half = Math.max(8, ih / 8);
            int cy = iy0 + (int) (p * ih);
            int a0 = Math.max(iy0, cy - half);
            int a1 = Math.min(iy1, cy);
            int b0 = Math.min(iy1, cy);
            int b1 = Math.min(iy1, cy + half);
            int clear = rgb;
            int tint = (peak << 24) | rgb;
            if (a1 > a0) {
                g.fillGradient(ix0, a0, ix1, a1, clear, tint);
            }
            if (b1 > b0) {
                g.fillGradient(ix0, b0, ix1, b1, tint, clear);
            }
        }

        // 2) Искры: медленно поднимаются, плавно появляются/гаснут и мерцают. Позиции детерминированы по индексу.
        for (int i = 0; i < MOTES; i++) {
            double r1 = frac(Math.sin(i * 12.9898 + 1.0) * 43758.5453);
            double r2 = frac(Math.sin(i * 78.233 + 2.0) * 24634.6345);
            double r3 = frac(Math.sin(i * 39.346 + 3.0) * 83758.1337);
            double r4 = frac(Math.sin(i * 11.135 + 4.0) * 15731.7431);
            double rise = frac(r2 + t * speed * (0.012 + 0.02 * r3));
            double fade = Math.sin(Math.PI * rise);
            double twinkle = 0.55 + 0.45 * Math.sin(t * 1.7 * speed + r4 * 6.2832);
            int alpha = (int) (0x78 * fade * twinkle);
            if (alpha <= 2) {
                continue;
            }
            int px = ix0 + (int) (r1 * iw + Math.sin(t * 0.5 + r3 * 6.2832) * 5.0);
            int py = iy1 - (int) (rise * ih);
            px = Math.max(ix0, Math.min(ix1 - 2, px));
            int s = r4 > 0.8 ? 2 : 1;
            g.fill(px, py, px + s, py + s, (alpha << 24) | rgb);
        }
    }

    private static double frac(double v) {
        return v - Math.floor(v);
    }

    /** "textures/gui/bg_<ветвь>.png" -> "<ветвь>". */
    private static String branchOf(Identifier bg) {
        String path = bg.getPath();
        int s = path.lastIndexOf("bg_");
        int e = path.lastIndexOf('.');
        return s >= 0 && e > s ? path.substring(s + 3, e) : "";
    }
}
