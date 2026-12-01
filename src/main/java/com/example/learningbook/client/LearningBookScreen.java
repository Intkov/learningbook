package com.example.learningbook.client;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.Research;
import com.example.learningbook.progress.Branch;
import com.example.learningbook.progress.StudyRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Arrays;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;


public class LearningBookScreen
extends Screen {
    private static final String[] NAMES = new String[]{"astral", "mechanisms", "rituals", "combat"};
    private static final Identifier[] BACKGROUNDS = new Identifier[4];
    private static final Identifier[] ICONS = new Identifier[4];
    private static final Identifier PIPE = LearningBookMod.id("textures/gui/pipe.png");
    private static final Identifier GEAR_BIG = LearningBookMod.id("textures/gui/gear_44.png");
    private static final Identifier GEAR_SMALL = LearningBookMod.id("textures/gui/gear_30.png");
    private static final int ICON_TEX = 36;
    private static final int ICON_SIZE = 40;
    private static final float SCALE_IDLE = 1.0f;
    private static final float SCALE_HOVER = 1.09f;
    private static final float SCALE_OTHER = 0.93f;
    private static final float PIPE_TILE = 32.0f;
    private static final float PIPE_DIAG = 11.0f;
    private static final float PIPE_FRAME = 13.0f;
    private final float[] scale = new float[]{1.0f, 1.0f, 1.0f, 1.0f};
    private long lastNanos = System.nanoTime();
    private VAwakening anim;
    private final float[][] iconRect = new float[4][3];

    @Override
    protected void init() {
        if (ClientResearch.vReady && !ClientResearch.vUnlocked && this.anim == null) {
            this.anim = new VAwakening();
        }
    }

    public LearningBookScreen() {
        super((Text)Text.translatable((String)"gui.learningbook.title"));
    }

    public boolean shouldPause() {
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.client != null && this.client.options.inventoryKey.matchesKey(keyCode, scanCode)) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int section;
        if (this.anim != null && !this.anim.finished()) {
            this.anim.skip();
            return true;
        }
        if (button == 0 && (section = this.sectionAt(mouseX, mouseY)) >= 0) {
            this.client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            if (section == 0) {
                this.client.setScreen(new AstralShardsScreen(this));
            } else {
                Branch b = section == 1 ? Branch.MECHANISMS : (section == 2 ? Branch.RITUALS : Branch.COMBAT);
                if (b == Branch.RITUALS || StudyRegistry.hasAny(b)) {
                    this.client.setScreen(new BranchScreen(this, b, 0));
                } else {
                    this.client.setScreen(new SectionPlaceholderScreen(this, section));
                }
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** Рисует пробуждение V главы (анимация или итоговое состояние) и ведёт её жизненный цикл. */
    private void renderAwakening(DrawContext gg) {
        boolean persistent = ClientResearch.vUnlocked;
        if (this.anim == null && !persistent) {
            return;
        }
        float real = (float)System.nanoTime() / 1.0E9f;
        float t = this.anim != null && !persistent ? this.anim.time() : VAwakening.DURATION + 1.0f;
        VAwakening.draw(gg, this.iconRect[2], this.iconRect[3], t, real, this.width / 2.0f, this.height / 2.0f);
        if (this.anim == null) {
            return;
        }
        if (t >= VAwakening.DURATION && !this.anim.sent) {
            this.anim.sent = true;
            ClientPlayNetworking.send(Research.ANIM_DONE, PacketByteBufs.create());
        }
        if (this.anim.sent) {
            if (this.anim.openedAt < 0.0f && (ClientResearch.vUnlocked || t > VAwakening.DURATION + 3.0f)) {
                this.anim.openedAt = t;
            }
            if (this.anim.openedAt >= 0.0f && t >= this.anim.openedAt + 0.8f) {
                boolean unlocked = ClientResearch.vUnlocked;
                this.anim = null;
                if (unlocked) {
                    this.client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0f));
                    this.client.setScreen(new BranchScreen(this, Branch.RITUALS, 1));
                }
            }
        }
    }

    private float half() {
        return Math.min(110.0f, (float)(Math.min(this.width, this.height) - 50) / 2.0f);
    }

    private int sectionAt(double mx, double my) {
        float s = this.half();
        double dx = mx - (double)this.width / 2.0;
        double dy = my - (double)this.height / 2.0;
        if (Math.abs(dx) > (double)s || Math.abs(dy) > (double)s) {
            return -1;
        }
        if (Math.abs(dx) > Math.abs(dy)) {
            return dx < 0.0 ? 0 : 2;
        }
        return dy < 0.0 ? 1 : 3;
    }

    private float[] triangle(int i) {
        float cx = (float)this.width / 2.0f;
        float cy = (float)this.height / 2.0f;
        float s = this.half();
        float l = cx - s;
        float r = cx + s;
        float t = cy - s;
        float b = cy + s;
        switch (i) {
            case 0: {
                return new float[]{l, t, l, b, cx, cy};
            }
            case 1: {
                return new float[]{l, t, r, t, cx, cy};
            }
            case 2: {
                return new float[]{r, t, r, b, cx, cy};
            }
        }
        return new float[]{l, b, r, b, cx, cy};
    }

    private static float[] scaledAround(float[] v, float k) {
        float gx = (v[0] + v[2] + v[4]) / 3.0f;
        float gy = (v[1] + v[3] + v[5]) / 3.0f;
        float[] out = new float[6];
        for (int j = 0; j < 3; ++j) {
            out[j * 2] = gx + (v[j * 2] - gx) * k;
            out[j * 2 + 1] = gy + (v[j * 2 + 1] - gy) * k;
        }
        return out;
    }

    public void render(DrawContext gg, int mouseX, int mouseY, float partialTick) {
        int idx;
        int n;
        this.renderBackground(gg);
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (float)(now - this.lastNanos) / 1.0E9f);
        this.lastNanos = now;
        float ease = 1.0f - (float)Math.exp(-dt * 16.0f);
        int hovered = this.sectionAt(mouseX, mouseY);
        for (int i = 0; i < 4; ++i) {
            float target = hovered < 0 ? 1.0f : (i == hovered ? 1.09f : 0.93f);
            int n2 = i;
            this.scale[n2] = this.scale[n2] + (target - this.scale[i]) * ease;
        }
        Integer[] order = new Integer[]{0, 1, 2, 3};
        Arrays.sort(order, (a, b) -> Float.compare(this.scale[a], this.scale[b]));
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        Matrix4f matrix = gg.getMatrices().peek().getPositionMatrix();
        Integer[] integerArray = order;
        int n3 = integerArray.length;
        for (n = 0; n < n3; ++n) {
            idx = integerArray[n];
            float k = this.scale[idx];
            float glow = LearningBookScreen.clamp01((k - 0.93f) / 0.16000003f);
            float[] base = this.triangle(idx);
            int tint = (int)(150.0f + 105.0f * glow);
            this.texturedTriangle(matrix, idx, base, LearningBookScreen.scaledAround(base, k), tint);
        }
        this.drawPipes(matrix);
        RenderSystem.enableCull();
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        this.drawGears(gg);
        integerArray = order;
        n3 = integerArray.length;
        for (n = 0; n < n3; ++n) {
            idx = integerArray[n];
            float[] base = this.triangle(idx);
            float gx = (base[0] + base[2] + base[4]) / 3.0f;
            float gy = (base[1] + base[3] + base[5]) / 3.0f;
            float k = this.scale[idx];
            int size = Math.round(40.0f * k);
            int x = Math.round(gx - (float)size / 2.0f);
            int y = Math.round(gy - (float)size / 2.0f - 6.0f);
            this.iconRect[idx][0] = x;
            this.iconRect[idx][1] = y;
            this.iconRect[idx][2] = size;
            boolean awakenedIcon = (this.anim != null || ClientResearch.vUnlocked) && (idx == 2 || idx == 3);
            if (!awakenedIcon) {
                gg.drawTexture(ICONS[idx], x, y, size, size, 0.0f, 0.0f, 36, 36, 36, 36);
            }
            gg.drawCenteredTextWithShadow(this.textRenderer, (Text)Text.translatable((String)("gui.learningbook." + NAMES[idx])), Math.round(gx), y + size + 4, idx == hovered ? 0xFFFFFF : 0xBBBBBB);
        }
        this.renderAwakening(gg);
        gg.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 8, 0xFFFFFF);
        super.render(gg, mouseX, mouseY, partialTick);
    }

    private void drawPipes(Matrix4f m) {
        float cx = (float)this.width / 2.0f;
        float cy = (float)this.height / 2.0f;
        float s = this.half();
        float l = cx - s;
        float r = cx + s;
        float t = cy - s;
        float b = cy + s;
        this.pipe(m, l, t, cx, cy, 11.0f);
        this.pipe(m, r, t, cx, cy, 11.0f);
        this.pipe(m, r, b, cx, cy, 11.0f);
        this.pipe(m, l, b, cx, cy, 11.0f);
        this.pipe(m, l, t, r, t, 13.0f);
        this.pipe(m, r, t, r, b, 13.0f);
        this.pipe(m, r, b, l, b, 13.0f);
        this.pipe(m, l, b, l, t, 13.0f);
    }

    private void pipe(Matrix4f m, float x0, float y0, float x1, float y1, float width) {
        float ux;
        float ny;
        float dy = y1 - y0;
        float dx = x1 - x0;
        float len = (float)Math.sqrt(dx * dx + dy * dy);
        float uy = dy / len;
        float nx = -uy;
        if (-nx - 1.3f * (ny = (ux = dx / len)) < 0.0f) {
            nx = -nx;
            ny = -ny;
        }
        float hw = width / 2.0f;
        RenderSystem.setShader(GameRenderer::getPositionColorTexProgram);
        RenderSystem.setShaderTexture((int)0, (Identifier)PIPE);
        BufferBuilder bb = Tessellator.getInstance().getBuffer();
        bb.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR_TEXTURE);
        for (float s0 = 0.0f; s0 < len; s0 += 32.0f) {
            float s1 = Math.min(len, s0 + 32.0f);
            float v1 = (s1 - s0) / 32.0f;
            float ax = x0 + ux * s0;
            float ay = y0 + uy * s0;
            float bx = x0 + ux * s1;
            float by = y0 + uy * s1;
            bb.vertex(m, ax + nx * hw, ay + ny * hw, 0.0f).color(255, 255, 255, 255).texture(0.0f, 0.0f).next();
            bb.vertex(m, ax - nx * hw, ay - ny * hw, 0.0f).color(255, 255, 255, 255).texture(1.0f, 0.0f).next();
            bb.vertex(m, bx - nx * hw, by - ny * hw, 0.0f).color(255, 255, 255, 255).texture(1.0f, v1).next();
            bb.vertex(m, bx + nx * hw, by + ny * hw, 0.0f).color(255, 255, 255, 255).texture(0.0f, v1).next();
        }
        Tessellator.getInstance().draw();
    }

    private void drawGears(DrawContext gg) {
        float cx = (float)this.width / 2.0f;
        float cy = (float)this.height / 2.0f;
        float s = this.half();
        float t = (float)System.nanoTime() / 1.0E9f;
        this.gear(gg, GEAR_BIG, 44, cx, cy, t * 14.0f);
        this.gear(gg, GEAR_SMALL, 30, cx - s, cy - s, -t * 22.0f);
        this.gear(gg, GEAR_SMALL, 30, cx + s, cy - s, t * 22.0f);
        this.gear(gg, GEAR_SMALL, 30, cx + s, cy + s, -t * 22.0f);
        this.gear(gg, GEAR_SMALL, 30, cx - s, cy + s, t * 22.0f);
    }

    private void gear(DrawContext gg, Identifier tex, int size, float x, float y, float degrees) {
        gg.getMatrices().push();
        gg.getMatrices().translate(x, y, 0.0f);
        gg.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(degrees));
        gg.drawTexture(tex, -size / 2, -size / 2, size, size, 0.0f, 0.0f, size, size, size, size);
        gg.getMatrices().pop();
    }

    private static float clamp01(float v) {
        return v < 0.0f ? 0.0f : (v > 1.0f ? 1.0f : v);
    }

    private void texturedTriangle(Matrix4f m, int idx, float[] base, float[] inner, int tint) {
        float s = this.half();
        float left = (float)this.width / 2.0f - s;
        float top = (float)this.height / 2.0f - s;
        RenderSystem.setShader(GameRenderer::getPositionColorTexProgram);
        RenderSystem.setShaderTexture((int)0, (Identifier)BACKGROUNDS[idx]);
        BufferBuilder bb = Tessellator.getInstance().getBuffer();
        bb.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR_TEXTURE);
        for (int j = 0; j < 3; ++j) {
            float u = (base[j * 2] - left) / (2.0f * s);
            float v = (base[j * 2 + 1] - top) / (2.0f * s);
            bb.vertex(m, inner[j * 2], inner[j * 2 + 1], 0.0f).color(tint, tint, tint, 255).texture(u, v).next();
        }
        Tessellator.getInstance().draw();
    }

    static {
        for (int i = 0; i < 4; ++i) {
            LearningBookScreen.BACKGROUNDS[i] = LearningBookMod.id("textures/gui/bg_" + NAMES[i] + ".png");
            LearningBookScreen.ICONS[i] = LearningBookMod.id("textures/gui/icon_" + NAMES[i] + ".png");
        }
    }
}

