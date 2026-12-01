package com.example.learningbook.client;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.Research;
import com.example.learningbook.progress.Branch;
import com.example.learningbook.progress.StudyDef;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Универсальная страница изучения: описание, задания с прогрессом, стоимость, кнопка «Изучить». */
public class StudyDetailScreen extends Screen {
    private final Screen parent;
    private final StudyDef def;
    private int px, py, pw, ph;
    private ButtonWidget studyButton;
    private ButtonWidget bookButton;

    public StudyDetailScreen(Screen parent, StudyDef def) {
        super(Text.translatable("study.learningbook." + def.id + ".title"));
        this.parent = parent;
        this.def = def;
    }

    private Identifier bg() {
        return LearningBookMod.id("textures/gui/bg_" + this.def.branch.id + ".png");
    }

    private int accent() {
        return this.def.branch == Branch.SACRIFICE ? 0xFFE0405A : 0xFFE4C84A;
    }

    @Override
    protected void init() {
        this.pw = Math.min(this.width - 20, 400);
        this.ph = Math.min(this.height - 20, 240);
        this.px = (this.width - this.pw) / 2;
        this.py = (this.height - this.ph) / 2;
        this.studyButton = this.addDrawableChild(ButtonWidget.builder(Text.translatable("gui.learningbook.study"), b -> {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeString(this.def.id);
            ClientPlayNetworking.send(Research.STUDY_NODE, buf);
        }).dimensions(this.px + 14, this.py + this.ph - 34, 110, 20).build());
        this.bookButton = this.addDrawableChild(ButtonWidget.builder(Text.translatable("gui.learningbook.claim_book", this.def.bookCost), b -> {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeString(this.def.id);
            ClientPlayNetworking.send(Research.CLAIM_BOOK, buf);
        }).dimensions(this.px + 130, this.py + this.ph - 34, 150, 20).build());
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
        if (this.client.options.inventoryKey.matchesKey(keyCode, scanCode)) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private int have(Item item) {
        int n = 0;
        if (this.client != null && this.client.player != null) {
            PlayerInventory inv = this.client.player.getInventory();
            for (int i = 0; i < inv.size(); ++i) {
                ItemStack st = inv.getStack(i);
                if (st.isOf(item)) {
                    n += st.getCount();
                }
            }
        }
        return n;
    }

    private int paragraph(DrawContext g, Text text, int x, int y, int width, int color) {
        for (OrderedText line : this.textRenderer.wrapLines(text, width)) {
            g.drawText(this.textRenderer, line, x, y, color, false);
            y += 10;
        }
        return y;
    }

    @Override
    public void render(DrawContext g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        g.fill(this.px - 3, this.py - 3, this.px + this.pw + 3, this.py + this.ph + 3, 0xFF140A00);
        g.fill(this.px - 2, this.py - 2, this.px + this.pw + 2, this.py + this.ph + 2, this.accent());
        g.drawTexture(this.bg(), this.px, this.py, this.pw, this.ph, 0.0f, 0.0f, 256, 256, 256, 256);
        g.fill(this.px, this.py, this.px + this.pw, this.py + this.ph, 0xAA000000);
        AnimatedBackground.draw(g, this.bg(), this.px, this.py, this.pw, this.ph);
        g.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.py + 12, 0xFFE87A);
        g.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("gui.learningbook.back"), this.width / 2, this.py + this.ph - 10, 0x888888);

        int level = ClientResearch.level(this.def.id);
        int max = this.def.maxLevel();
        boolean done = level >= max;
        int x = this.px + 14;
        int w = this.pw - 28;
        int y = this.py + 30;
        y = this.paragraph(g, Text.translatable("study.learningbook." + this.def.id + ".desc"), x, y, w, 0xDDDDDD);
        if (max > 1) {
            y += 4;
            g.drawText(this.textRenderer, Text.translatable("gui.learningbook.level", level, max), x, y, done ? 0x7CFF7C : 0xFFE87A, false);
            y += 12;
        }
        if (done) {
            this.paragraph(g, Text.translatable("gui.learningbook.studied"), x, this.py + this.ph - 56, w, 0x7CFF7C);
        } else {
            StudyDef.Level lv = this.def.levels.get(level);
            y += 4;
            g.drawText(this.textRenderer, Text.translatable("gui.learningbook.tasks"), x, y, 0xFFE87A, false);
            y += 11;
            for (StudyDef.Task t : lv.tasks()) {
                int cur = Math.min(ClientResearch.counter(t.counter()), t.needed());
                boolean ok = cur >= t.needed();
                g.drawText(this.textRenderer, Text.translatable("task.learningbook." + t.counter()).append(" " + cur + "/" + t.needed()), x + 4, y, ok ? 0x7CFF7C : 0xFF9B9B, false);
                y += 11;
            }
            y += 4;
            g.drawText(this.textRenderer, Text.translatable("gui.learningbook.requires"), x, y, 0xFFE87A, false);
            y += 12;
            boolean costsOk = true;
            int cx = x + 4;
            for (StudyDef.Cost c : lv.costs()) {
                Item it = c.item().get();
                int have = this.have(it);
                boolean ok = have >= c.count();
                costsOk &= ok;
                g.drawItem(new ItemStack(it), cx, y - 4);
                g.drawText(this.textRenderer, "x" + c.count() + " (" + have + ")", cx + 20, y, ok ? 0x7CFF7C : 0xFF6B6B, false);
                cx += 78;
            }
            boolean tasksOk = true;
            for (StudyDef.Task t : lv.tasks()) {
                tasksOk &= ClientResearch.counter(t.counter()) >= t.needed();
            }
            this.studyButton.active = tasksOk && costsOk;
        }
        this.studyButton.visible = !done;
        this.bookButton.visible = this.def.book != null && level >= 1;
        this.bookButton.active = this.have(LearningBookMod.ASTRAL_DUST) >= this.def.bookCost;
        super.render(g, mouseX, mouseY, partialTick);
    }
}
