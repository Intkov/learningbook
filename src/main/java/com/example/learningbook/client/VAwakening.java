package com.example.learningbook.client;

import com.example.learningbook.LearningBookMod;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/**
 * Пробуждение V главы на главном экране книги:
 * 1) свеча («Ритуалы») загорается красным пламенем,
 * 2) меч («Боевые искусства») переворачивается остриём вниз, рукоятью к свече,
 * 3) между ними протягивается сине-красная лоза (как растительность Нижнего мира).
 * Вызов {@link #draw} с t >= {@link #DURATION} рисует итоговое состояние (оно же показывается
 * постоянно после открытия главы).
 */
public final class VAwakening {
    public static final float DURATION = 6.4f;
    private static final Identifier CANDLE = LearningBookMod.id("textures/gui/icon_rituals.png");
    private static final Identifier SWORD = LearningBookMod.id("textures/gui/icon_combat.png");

    private long startNanos = System.nanoTime();
    public boolean sent = false;
    public float openedAt = -1.0f;

    public float time() {
        return (System.nanoTime() - this.startNanos) / 1.0E9f;
    }

    public boolean finished() {
        return this.time() >= DURATION;
    }

    public void skip() {
        this.startNanos = System.nanoTime() - (long)(DURATION * 1.0E9f);
    }

    private static float smooth(float a, float b, float t) {
        float x = Math.max(0.0f, Math.min(1.0f, (t - a) / (b - a)));
        return x * x * (3.0f - 2.0f * x);
    }

    /**
     * @param candle  {x, y, размер} иконки свечи
     * @param sword   {x, y, размер} иконки меча
     * @param t       время анимации в секундах
     * @param real    реальное время (для мерцания), секунды
     */
    public static void draw(DrawContext g, float[] candle, float[] sword, float t, float real, float screenCx, float screenCy) {
        float kc = candle[2] / 36.0f;
        float ks = sword[2] / 36.0f;
        float lit = smooth(0.2f, 2.0f, t);
        float rot = smooth(1.8f, 3.8f, t);
        float grow = smooth(3.6f, 5.8f, t);

        // ---- свеча без жёлтого пламени (строки 0..10 текстуры скрыты) ----
        int cy0 = Math.round(candle[1] + 11.0f * kc);
        g.drawTexture(CANDLE, Math.round(candle[0]), cy0, Math.round(candle[2]), Math.round(25.0f * kc), 0.0f, 11.0f, 36, 25, 36, 36);

        // ---- меч, переворот на 180° вокруг центра ----
        float scx = sword[0] + sword[2] / 2.0f;
        float scy = sword[1] + sword[2] / 2.0f - (float)Math.sin(Math.PI * rot) * 6.0f * ks;
        g.getMatrices().push();
        g.getMatrices().translate(scx, scy, 0.0f);
        g.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0f * rot));
        int half = Math.round(sword[2] / 2.0f);
        g.drawTexture(SWORD, -half, -half, Math.round(sword[2]), Math.round(sword[2]), 0.0f, 0.0f, 36, 36, 36, 36);
        g.getMatrices().pop();

        // ---- лоза: от рукояти перевёрнутого меча к телу свечи ----
        if (grow > 0.0f) {
            float sx = sword[0] + sword[2] / 2.0f + 10.0f * ks;
            float sy = sword[1] + sword[2] / 2.0f - 11.0f * ks;
            float ex = candle[0] + 11.0f * kc;
            float ey = candle[1] + 22.0f * kc;
            drawVine(g, sx, sy, ex, ey, grow, real, screenCx, screenCy, Math.max(1.0f, Math.min(kc, ks)));
        }

        // ---- пламя свечи ----
        if (lit > 0.0f) {
            drawFlame(g, candle[0] + 17.5f * kc, candle[1] + 11.0f * kc, kc, lit, real);
        }
    }

    private static void drawFlame(DrawContext g, float wx, float wy, float k, float lit, float real) {
        float flick = (float)(Math.sin(real * 13.0) * 0.5 + Math.sin(real * 7.3 + 1.0) * 0.5);
        float h = (11.0f + flick * 1.2f) * k * lit;
        // мягкое красное свечение
        for (int i = 3; i >= 1; --i) {
            int a = (int)(0x1C * lit);
            int r = Math.round((5 + i * 4) * k * lit);
            g.fill(Math.round(wx - r), Math.round(wy - h * 0.55f - r), Math.round(wx + r), Math.round(wy - h * 0.55f + r), (a << 24) | 0xC01020);
        }
        int rows = Math.max(1, Math.round(h));
        for (int i = 0; i < rows; ++i) {
            float f = (float)i / rows;                 // 0 = у фитиля, 1 = кончик
            float width = (float)Math.sin(Math.min(1.0f, f * 1.15f + 0.1f) * Math.PI * 0.9) * 2.8f * k * (1.0f - f * 0.5f);
            float sway = flick * f * f * 1.4f * k;
            int y = Math.round(wy - 1 - i);
            int x0 = Math.round(wx - width + sway);
            int x1 = Math.round(wx + width + sway);
            if (x1 <= x0) {
                x1 = x0 + 1;
            }
            g.fill(x0, y, x1, y + 1, 0xFFB3121F);
            int cw = Math.round(width * 0.55f);
            if (cw > 0 && f < 0.8f) {
                g.fill(Math.round(wx - cw + sway), y, Math.round(wx + cw + sway), y + 1, f < 0.45f ? 0xFFFF6A4D : 0xFFE02B2B);
            }
            if (f < 0.3f && width > 1.0f) {
                g.fill(Math.round(wx - 1 + sway), y, Math.round(wx + 1 + sway), y + 1, 0xFFFFC7A8);
            }
        }
    }

    private static void drawVine(DrawContext g, float sx, float sy, float ex, float ey, float grow, float real, float scx, float scy, float k) {
        float dx = ex - sx;
        float dy = ey - sy;
        float len = (float)Math.sqrt(dx * dx + dy * dy);
        if (len < 1.0f) {
            return;
        }
        float nx = -dy / len;
        float ny = dx / len;
        float mx = (sx + ex) / 2.0f;
        float my = (sy + ey) / 2.0f;
        if (nx * (mx - scx) + ny * (my - scy) < 0.0f) {
            nx = -nx;
            ny = -ny;
        }
        float cx = mx + nx * len * 0.28f;
        float cy = my + ny * len * 0.28f;
        int steps = Math.max(24, (int)(len * 1.4f));
        int last = (int)(steps * grow);
        int px = Math.max(2, Math.round(1.7f * k));
        for (int i = 0; i <= last; ++i) {
            float u = (float)i / steps;
            float a = (1 - u) * (1 - u);
            float b = 2 * (1 - u) * u;
            float c = u * u;
            float bx = a * sx + b * cx + c * ex;
            float by = a * sy + b * cy + c * ey;
            float tx = 2 * (1 - u) * (cx - sx) + 2 * u * (ex - cx);
            float ty = 2 * (1 - u) * (cy - sy) + 2 * u * (ey - cy);
            float tl = (float)Math.sqrt(tx * tx + ty * ty);
            float tnx = -ty / tl;
            float tny = tx / tl;
            float wave = (float)Math.sin(u * len / 5.0f + real * 1.5f) * 2.4f * k;
            int ax = Math.round(bx + tnx * wave);
            int ay = Math.round(by + tny * wave);
            int bxx = Math.round(bx - tnx * wave);
            int byy = Math.round(by - tny * wave);
            // тёмная обводка + две пряди: багровая и синяя (искажённая лоза Незера)
            g.fill(ax - 1, ay - 1, ax + px + 1, ay + px + 1, 0xFF14091F);
            g.fill(bxx - 1, byy - 1, bxx + px + 1, byy + px + 1, 0xFF14091F);
            g.fill(ax, ay, ax + px, ay + px, 0xFFC0182F);
            g.fill(bxx, byy, bxx + px, byy + px, 0xFF2AA7D8);
            if (i % 9 == 4) {
                float side = (i / 9) % 2 == 0 ? 1.0f : -1.0f;
                int lx = Math.round(bx + tnx * side * (5.0f * k));
                int ly = Math.round(by + tny * side * (5.0f * k));
                g.fill(lx, ly, lx + px + 1, ly + px + 1, side > 0 ? 0xFF2AA7D8 : 0xFFC0182F);
                g.fill(lx - 1, ly - 1, lx, ly + px + 2, 0xFF14091F);
            }
        }
        if (grow < 1.0f) {
            float u = (float)last / steps;
            float a = (1 - u) * (1 - u);
            float b = 2 * (1 - u) * u;
            float c = u * u;
            int hx = Math.round(a * sx + b * cx + c * ex);
            int hy = Math.round(a * sy + b * cy + c * ey);
            g.fill(hx - 2, hy - 2, hx + 3, hy + 3, 0x66FF4D6A);
        }
    }
}
