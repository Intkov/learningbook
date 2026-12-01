package com.example.learningbook.client;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.progress.Branch;
import com.example.learningbook.progress.StudyDef;
import com.example.learningbook.progress.StudyRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Универсальный экран ветки: показывает изучения из {@link StudyRegistry} сеткой по позициям (col,row).
 * Во вкладке «Ритуалы» есть вторая страница — секретная V глава (видна только после открытия).
 * Для будущих изучений «Боевых искусств»/«Механизмов» достаточно зарегистрировать их в реестре.
 */
public class BranchScreen extends Screen {
    private static final int NODE = 40;

    private record Page(Branch branch, Identifier bg, String titleKey, int border, int edgeOn, int edgeOff) {
    }

    private final Screen parent;
    private final List<Page> pages = new ArrayList<>();
    private int page;
    private int px, py, pw, ph;
    private ButtonWidget prev;
    private ButtonWidget next;
    private final String[] sectionNames = {"astral", "mechanisms", "rituals", "combat"};

    public BranchScreen(Screen parent, Branch main, int startPage) {
        super(Text.translatable("gui.learningbook." + main.id));
        this.parent = parent;
        this.pages.add(new Page(main, LearningBookMod.id("textures/gui/bg_" + main.id + ".png"), "gui.learningbook." + main.id, 0xFF3A2A0A, 0xFFE4C84A, 0xFF5B4A22));
        if (main == Branch.RITUALS && ClientResearch.vUnlocked) {
            this.pages.add(new Page(Branch.SACRIFICE, LearningBookMod.id("textures/gui/bg_sacrifice.png"), "gui.learningbook.sacrifice", 0xFF2A0A18, 0xFFE0405A, 0xFF4A1A2E));
        }
        this.page = Math.max(0, Math.min(startPage, this.pages.size() - 1));
    }

    @Override
    protected void init() {
        this.pw = Math.min(this.width - 20, 420);
        this.ph = Math.min(this.height - 20, 250);
        this.px = (this.width - this.pw) / 2;
        this.py = (this.height - this.ph) / 2;
        this.prev = this.addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> this.page = Math.max(0, this.page - 1))
            .dimensions(this.px + 8, this.py + 6, 20, 20).build());
        this.next = this.addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> this.page = Math.min(this.pages.size() - 1, this.page + 1))
            .dimensions(this.px + this.pw - 28, this.py + 6, 20, 20).build());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.client != null && this.client.options.inventoryKey.matchesKey(keyCode, scanCode)) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private Page cur() {
        return this.pages.get(this.page);
    }

    private int[] nodeCenter(StudyDef d) {
        float spacing = Math.min(90.0f, (float)(this.pw - 40 - 20) / 3.0f);
        int x = Math.round(this.px + this.pw / 2.0f + (d.col - 1.5f) * spacing);
        int y = this.py + Math.round(this.ph * 0.4f) + d.row * Math.round(this.ph * 0.36f);
        return new int[]{x, y};
    }

    private static boolean isOpen(StudyDef d) {
        for (String r : d.requires) {
            if (ClientResearch.level(r) < 1) {
                return false;
            }
        }
        return true;
    }

    private StudyDef nodeAt(double mx, double my) {
        for (StudyDef d : StudyRegistry.of(this.cur().branch())) {
            int[] c = this.nodeCenter(d);
            if (mx >= c[0] - 20 && mx < c[0] + 20 && my >= c[1] - 20 && my < c[1] + 20) {
                return d;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            StudyDef d = this.nodeAt(mouseX, mouseY);
            if (d != null && isOpen(d)) {
                this.client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                this.client.setScreen(new StudyDetailScreen(this, d));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void edge(DrawContext g, int[] a, int[] b, boolean lit, Page pg) {
        int body = lit ? pg.edgeOn() : pg.edgeOff();
        int x0 = Math.min(a[0], b[0]);
        int x1 = Math.max(a[0], b[0]);
        int y0 = Math.min(a[1], b[1]);
        int y1 = Math.max(a[1], b[1]);
        // горизонталь на высоте начала, затем вертикаль у конца (L-образно)
        g.fill(x0, a[1] - 2, x1, a[1] + 2, 0xFF140A00);
        g.fill(x0, a[1] - 1, x1, a[1] + 1, body);
        g.fill(b[0] - 2, y0, b[0] + 2, y1, 0xFF140A00);
        g.fill(b[0] - 1, y0, b[0] + 1, y1, body);
    }

    @Override
    public void render(DrawContext g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        Page pg = this.cur();
        List<StudyDef> defs = StudyRegistry.of(pg.branch());
        g.fill(this.px - 3, this.py - 3, this.px + this.pw + 3, this.py + this.ph + 3, 0xFF140A00);
        g.fill(this.px - 2, this.py - 2, this.px + this.pw + 2, this.py + this.ph + 2, pg.edgeOn());
        g.drawTexture(pg.bg(), this.px, this.py, this.pw, this.ph, 0.0f, 0.0f, 256, 256, 256, 256);
        g.fill(this.px, this.py, this.px + this.pw, this.py + this.ph, 0x88000000);
        AnimatedBackground.draw(g, pg.bg(), this.px, this.py, this.pw, this.ph);
        g.drawCenteredTextWithShadow(this.textRenderer, Text.translatable(pg.titleKey()), this.width / 2, this.py + 12, pg.branch() == Branch.SACRIFICE ? 0xFF6B7F : 0xFFE87A);
        g.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("gui.learningbook.back"), this.width / 2, this.py + this.ph - 12, 0x888888);
        if (this.pages.size() > 1) {
            g.drawCenteredTextWithShadow(this.textRenderer, (this.page + 1) + "/" + this.pages.size(), this.width / 2, this.py + 26, 0xAAAAAA);
        }
        this.prev.visible = this.page > 0;
        this.next.visible = this.page < this.pages.size() - 1;

        if (defs.isEmpty()) {
            int y = this.py + this.ph / 2 - 10;
            for (OrderedText line : this.textRenderer.wrapLines(Text.translatable("gui.learningbook.empty_section"), this.pw - 60)) {
                g.drawText(this.textRenderer, line, this.width / 2 - this.textRenderer.getWidth(line) / 2, y, 0xBBBBBB, false);
                y += 10;
            }
            super.render(g, mouseX, mouseY, partialTick);
            return;
        }
        for (StudyDef d : defs) {
            for (String r : d.requires) {
                StudyDef from = StudyRegistry.get(r);
                if (from != null && from.branch == d.branch) {
                    this.edge(g, this.nodeCenter(from), this.nodeCenter(d), ClientResearch.level(r) >= 1, pg);
                }
            }
        }
        StudyDef hovered = this.nodeAt(mouseX, mouseY);
        for (StudyDef d : defs) {
            int[] c = this.nodeCenter(d);
            int x = c[0] - 20;
            int y = c[1] - 20;
            boolean open = isOpen(d);
            boolean hot = open && d == hovered;
            int level = ClientResearch.level(d.id);
            g.fill(x - 2, y - 2, x + NODE + 2, y + NODE + 2, 0xFF140A00);
            g.fill(x - 1, y - 1, x + NODE + 1, y + NODE + 1, !open ? 0xFF6B6B6B : (hot ? 0xFFFFE87A : pg.edgeOn()));
            g.fill(x + 1, y + 1, x + NODE - 1, y + NODE - 1, !open ? 0xFF0F0F1A : (hot ? 0xFF2A1A32 : 0xFF1A0F22));
            if (!open) {
                g.drawCenteredTextWithShadow(this.textRenderer, "?", c[0], c[1] - 4, 0x6F6F6F);
                continue;
            }
            g.drawItem(new ItemStack(d.icon.get()), c[0] - 8, c[1] - 8);
            if (d.maxLevel() > 1) {
                g.drawText(this.textRenderer, level + "/" + d.maxLevel(), x + 4, y + NODE - 11, level >= d.maxLevel() ? 0x7CFF7C : 0xFFE87A, true);
            } else if (level >= 1) {
                g.drawText(this.textRenderer, "\u2714", x + 4, y + 4, 0x7CFF7C, true);
            }
        }
        if (hovered != null) {
            Text tip = isOpen(hovered) ? Text.translatable("study.learningbook." + hovered.id + ".title") : Text.translatable("gui.learningbook.locked");
            g.drawTooltip(this.textRenderer, tip, mouseX, mouseY);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}
