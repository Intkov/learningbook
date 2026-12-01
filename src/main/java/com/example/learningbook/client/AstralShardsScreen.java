package com.example.learningbook.client;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.client.ClientResearch;
import com.example.learningbook.client.ResearchDetailScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;


public class AstralShardsScreen
extends Screen {
    public static final int COUNT = 8;
    private static final int NODE = 40;
    private static final Identifier BG = LearningBookMod.id("textures/gui/bg_astral.png");
    private final Screen parent;
    private int px;
    private int py;
    private int pw;
    private int ph;
    private final int[] cx = new int[8];
    private final int[] cy = new int[8];

    public AstralShardsScreen(Screen parent) {
        super((Text)Text.translatable((String)"gui.learningbook.astral_shards"));
        this.parent = parent;
    }

    protected void init() {
        this.pw = Math.min(this.width - 20, 420);
        this.ph = Math.min(this.height - 20, 250);
        this.px = (this.width - this.pw) / 2;
        this.py = (this.height - this.ph) / 2;
        float spacing = Math.min(90.0f, (float)(this.pw - 40 - 20) / 3.0f);
        int mid = this.px + this.pw / 2;
        for (int i = 0; i < 8; ++i) {
            int row = i / 4;
            int col = i % 4;
            if (row == 1) {
                col = 3 - col;
            }
            this.cx[i] = Math.round((float)mid + ((float)col - 1.5f) * spacing);
            this.cy[i] = this.py + Math.round((float)this.ph * 0.4f) + row * Math.round((float)this.ph * 0.36f);
        }
    }

    public boolean shouldPause() {
        return false;
    }

    public void close() {
        this.client.setScreen(this.parent);
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.client.options.inventoryKey.matchesKey(keyCode, scanCode)) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private int nodeAt(double mx, double my) {
        for (int i = 0; i < 8; ++i) {
            if (!(mx >= (double)(this.cx[i] - 20)) || !(mx < (double)(this.cx[i] + 20)) || !(my >= (double)(this.cy[i] - 20)) || !(my < (double)(this.cy[i] + 20))) continue;
            return i + 1;
        }
        return 0;
    }

    private static boolean isOpen(int n) {
        return ClientResearch.unlocked(n);
    }

    private static ItemStack iconOf(int n) {
        if (n == 1) {
            return new ItemStack((ItemConvertible)LearningBookMod.PORTAL_PEDESTAL_ITEM);
        }
        return new ItemStack((ItemConvertible)LearningBookMod.ASTRAL_SHARDS[n - 2]);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int n;
        if (button == 0 && (n = this.nodeAt(mouseX, mouseY)) > 0 && AstralShardsScreen.isOpen(n)) {
            this.client.getSoundManager().play((SoundInstance)PositionedSoundInstance.master((RegistryEntry)SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
            this.client.setScreen((Screen)new ResearchDetailScreen(this, n));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    public void render(DrawContext gg, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gg);
        gg.fill(this.px - 3, this.py - 3, this.px + this.pw + 3, this.py + this.ph + 3, -12965376);
        gg.fill(this.px - 2, this.py - 2, this.px + this.pw + 2, this.py + this.ph + 2, -1790958);
        gg.drawTexture(BG, this.px, this.py, this.pw, this.ph, 0.0f, 0.0f, 256, 256, 256, 256);
        gg.fill(this.px, this.py, this.px + this.pw, this.py + this.ph, Integer.MIN_VALUE);
        gg.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.py + 12, 16769658);
        gg.drawCenteredTextWithShadow(this.textRenderer, (Text)Text.translatable((String)"gui.learningbook.back"), this.width / 2, this.py + this.ph - 12, 0x888888);
        for (int i = 0; i < 7; ++i) {
            int body;
            int x0 = Math.min(this.cx[i], this.cx[i + 1]);
            int x1 = Math.max(this.cx[i], this.cx[i + 1]);
            int y0 = Math.min(this.cy[i], this.cy[i + 1]);
            int y1 = Math.max(this.cy[i], this.cy[i + 1]);
            boolean lit = AstralShardsScreen.isOpen(i + 2);
            int n = body = lit ? -1790958 : -10859998;
            if (y0 == y1) {
                gg.fill(x0, y0 - 3, x1, y0 + 3, -12835328);
                gg.fill(x0, y0 - 2, x1, y0 + 2, body);
                if (!lit) continue;
                gg.fill(x0, y0 - 2, x1, y0 - 1, -4478);
                continue;
            }
            gg.fill(x0 - 3, y0, x0 + 3, y1, -12835328);
            gg.fill(x0 - 2, y0, x0 + 2, y1, body);
            if (!lit) continue;
            gg.fill(x0 - 2, y0, x0 - 1, y1, -4478);
        }
        int hovered = this.nodeAt(mouseX, mouseY);
        for (int i = 0; i < 8; ++i) {
            int n = i + 1;
            int x = this.cx[i] - 20;
            int y = this.cy[i] - 20;
            boolean open = AstralShardsScreen.isOpen(n);
            boolean hot = open && n == hovered;
            gg.fill(x - 2, y - 2, x + 40 + 2, y + 40 + 2, -12835328);
            gg.fill(x - 1, y - 1, x + 40 + 1, y + 40 + 1, !open ? -9741782 : (hot ? -7558 : -1790958));
            gg.fill(x + 1, y + 1, x + 40 - 1, y + 40 - 1, !open ? -15857126 : (hot ? -14017966 : -15397842));
            if (!open) {
                gg.drawCenteredTextWithShadow(this.textRenderer, String.valueOf(n), this.cx[i], this.cy[i] - 4, 0x6F6F6F);
                continue;
            }
            if (ClientResearch.studied(n)) {
                gg.drawItem(AstralShardsScreen.iconOf(n), this.cx[i] - 8, this.cy[i] - 8);
                gg.drawText(this.textRenderer, String.valueOf(n), x + 4, y + 4, 16765562, true);
                continue;
            }
            gg.drawCenteredTextWithShadow(this.textRenderer, "?", this.cx[i], this.cy[i] - 4, 16769658);
            gg.drawText(this.textRenderer, String.valueOf(n), x + 4, y + 4, 16765562, true);
        }
        if (hovered > 0) {
            Text tip = AstralShardsScreen.isOpen(hovered) ? ResearchDetailScreen.titleOf(hovered) : Text.translatable((String)"gui.learningbook.locked");
            gg.drawTooltip(this.textRenderer, tip, mouseX, mouseY);
        }
        super.render(gg, mouseX, mouseY, partialTick);
    }
}

