package com.example.learningbook.client;

import com.example.learningbook.LearningBookMod;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;


public class SectionPlaceholderScreen
extends Screen {
    private static final String[] NAMES = new String[]{"astral", "mechanisms", "rituals", "combat"};
    private final Screen parent;
    private final Identifier background;
    private final Identifier icon;
    private int px;
    private int py;
    private int pw;
    private int ph;

    public SectionPlaceholderScreen(Screen parent, int section) {
        super((Text)Text.translatable((String)("gui.learningbook." + NAMES[section])));
        this.parent = parent;
        this.background = LearningBookMod.id("textures/gui/bg_" + NAMES[section] + ".png");
        this.icon = LearningBookMod.id("textures/gui/icon_" + NAMES[section] + ".png");
    }

    protected void init() {
        this.pw = Math.min(this.width - 20, 380);
        this.ph = Math.min(this.height - 20, 230);
        this.px = (this.width - this.pw) / 2;
        this.py = (this.height - this.ph) / 2;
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

    public void render(DrawContext gg, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gg);
        gg.fill(this.px - 3, this.py - 3, this.px + this.pw + 3, this.py + this.ph + 3, -12965376);
        gg.fill(this.px - 2, this.py - 2, this.px + this.pw + 2, this.py + this.ph + 2, -1790958);
        gg.drawTexture(this.background, this.px, this.py, this.pw, this.ph, 0.0f, 0.0f, 256, 256, 256, 256);
        gg.fill(this.px, this.py, this.px + this.pw, this.py + this.ph, -1879048192);
        gg.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.py + 14, 16769658);
        gg.drawTexture(this.icon, this.width / 2 - 28, this.py + 40, 56, 56, 0.0f, 0.0f, 36, 36, 36, 36);
        List<OrderedText> lines = this.textRenderer.wrapLines(StringVisitable.plain((String)Text.translatable((String)"gui.learningbook.empty_section").getString()), this.pw - 60);
        int y = this.py + 112;
        for (OrderedText line : lines) {
            gg.drawText(this.textRenderer, line, this.width / 2 - this.textRenderer.getWidth(line) / 2, y, 0xBBBBBB, false);
            y += 10;
        }
        gg.drawCenteredTextWithShadow(this.textRenderer, (Text)Text.translatable((String)"gui.learningbook.back"), this.width / 2, this.py + this.ph - 12, 0x888888);
        super.render(gg, mouseX, mouseY, partialTick);
    }
}

