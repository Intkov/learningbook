package com.example.learningbook.client;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.Research;
import com.example.learningbook.client.ClientResearch;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;


public class ResearchDetailScreen
extends Screen {
    private static final Identifier BG = LearningBookMod.id("textures/gui/bg_astral.png");
    private static final String BRANCH = "astral_shards";
    private final Screen parent;
    private final int number;
    private int px;
    private int py;
    private int pw;
    private int ph;
    private ButtonWidget studyButton;

    public ResearchDetailScreen(Screen parent, int number) {
        super(ResearchDetailScreen.titleOf(number));
        this.parent = parent;
        this.number = number;
    }

    public static Text titleOf(int number) {
        String key = "research.learningbook.astral_shards." + number + ".title";
        if (!ClientResearch.studied(number)) {
            key = key + "_locked";
        }
        return Text.translatable((String)key);
    }

    private static ItemStack[] pedestalRecipe() {
        ItemStack none = ItemStack.EMPTY;
        ItemStack iron = new ItemStack((ItemConvertible)Items.IRON_INGOT);
        ItemStack dust = new ItemStack((ItemConvertible)LearningBookMod.ASTRAL_DUST);
        ItemStack stone = new ItemStack((ItemConvertible)Items.STONE);
        ItemStack pearl = new ItemStack((ItemConvertible)Items.ENDER_PEARL);
        return new ItemStack[]{none, iron, none, dust, stone, dust, stone, pearl, stone};
    }

    private Item requiredItem() {
        return this.number == 1 ? LearningBookMod.ASTRAL_DUST : LearningBookMod.ASTRAL_SHARDS[this.number - 2];
    }

    private int countRequired() {
        int n = 0;
        if (this.client != null && this.client.player != null) {
            PlayerInventory inv = this.client.player.getInventory();
            Item item = this.requiredItem();
            for (int i = 0; i < inv.size(); ++i) {
                ItemStack st = inv.getStack(i);
                if (!st.isOf(item)) continue;
                n += st.getCount();
            }
        }
        return n;
    }

    protected void init() {
        this.pw = Math.min(this.width - 20, 400);
        this.ph = Math.min(this.height - 20, 240);
        this.px = (this.width - this.pw) / 2;
        this.py = (this.height - this.ph) / 2;
        this.studyButton = (ButtonWidget)this.addDrawableChild((Element)ButtonWidget.builder((Text)Text.translatable((String)"gui.learningbook.study"), b -> {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeInt(this.number);
            ClientPlayNetworking.send((Identifier)Research.STUDY, (PacketByteBuf)buf);
        }).dimensions(this.px + 14, this.py + this.ph - 48, 110, 20).build());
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

    private static void slot(DrawContext gg, int x, int y) {
        gg.fill(x, y, x + 18, y + 18, -13158601);
        gg.fill(x + 1, y + 1, x + 18, y + 18, -1);
        gg.fill(x + 1, y + 1, x + 17, y + 17, -7631989);
    }

    private int paragraph(DrawContext gg, Text text, int x, int y, int width, int color) {
        for (OrderedText line : this.textRenderer.wrapLines((StringVisitable)text, width)) {
            gg.drawText(this.textRenderer, line, x, y, color, false);
            y += 10;
        }
        return y;
    }

    public void render(DrawContext gg, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gg);
        gg.fill(this.px - 3, this.py - 3, this.px + this.pw + 3, this.py + this.ph + 3, -12965376);
        gg.fill(this.px - 2, this.py - 2, this.px + this.pw + 2, this.py + this.ph + 2, -1790958);
        gg.drawTexture(BG, this.px, this.py, this.pw, this.ph, 0.0f, 0.0f, 256, 256, 256, 256);
        gg.fill(this.px, this.py, this.px + this.pw, this.py + this.ph, -1342177280);
        gg.drawCenteredTextWithShadow(this.textRenderer, ResearchDetailScreen.titleOf(this.number), this.width / 2, this.py + 12, 16769658);
        gg.drawCenteredTextWithShadow(this.textRenderer, (Text)Text.translatable((String)"gui.learningbook.back"), this.width / 2, this.py + this.ph - 12, 0x888888);
        boolean first = this.number == 1;
        boolean studied = ClientResearch.studied(this.number);
        boolean found = first && ClientResearch.found();
        boolean canStudy = first ? found : true;
        int textWidth = this.pw - 28 - 104;
        String base = "research.learningbook.astral_shards." + this.number;
        int ty = this.py + 32;
        ty = this.paragraph(gg, (Text)Text.translatable((String)(base + ".desc")), this.px + 14, ty, textWidth, 0xDDDDDD);
        if (found) {
            ty = this.paragraph(gg, (Text)Text.translatable((String)(base + ".desc_found")), this.px + 14, ty + 4, textWidth, 13220095);
        }
        if (studied) {
            ty = this.paragraph(gg, (Text)Text.translatable((String)(base + ".desc_done")), this.px + 14, ty + 4, textWidth, 10940582);
        }
        int have = this.countRequired();
        this.studyButton.visible = canStudy && !studied;
        this.studyButton.active = have >= 1;
        int sy = this.py + this.ph - 70;
        if (first && !found) {
            gg.drawText(this.textRenderer, (Text)Text.translatable((String)"gui.learningbook.not_found"), this.px + 14, this.py + this.ph - 42, 0x999999, false);
        } else if (!studied) {
            MutableText label = Text.translatable((String)(first ? "gui.learningbook.requires" : "gui.learningbook.requires_shard"));
            gg.drawText(this.textRenderer, (Text)label, this.px + 14, sy, 16769658, false);
            int rx = this.px + 14 + this.textRenderer.getWidth((StringVisitable)label) + 6;
            gg.drawItem(new ItemStack((ItemConvertible)this.requiredItem()), rx, sy - 4);
            gg.drawText(this.textRenderer, "x1  (" + have + ")", rx + 20, sy, have >= 1 ? 0x7CFF7C : 0xFF6B6B, false);
        } else {
            gg.drawText(this.textRenderer, (Text)Text.translatable((String)"gui.learningbook.studied"), this.px + 14, this.py + this.ph - 42, 0x7CFF7C, false);
        }
        int colX = this.px + this.pw - 86;
        int colY = this.py + 48;
        if (first) {
            gg.drawCenteredTextWithShadow(this.textRenderer, (Text)Text.translatable((String)"gui.learningbook.recipe"), colX + 27, colY - 13, 16769658);
            ItemStack[] recipe = ResearchDetailScreen.pedestalRecipe();
            ItemStack hoveredStack = ItemStack.EMPTY;
            for (int i = 0; i < 9; ++i) {
                int sx = colX + i % 3 * 18;
                int syy = colY + i / 3 * 18;
                ResearchDetailScreen.slot(gg, sx, syy);
                if (!studied || recipe[i].isEmpty()) continue;
                gg.drawItem(recipe[i], sx + 1, syy + 1);
                if (mouseX < sx || mouseX >= sx + 18 || mouseY < syy || mouseY >= syy + 18) continue;
                hoveredStack = recipe[i];
            }
            int ox = colX + 18;
            int oy = colY + 70;
            gg.drawCenteredTextWithShadow(this.textRenderer, "\u2193", colX + 27, colY + 58, 0xFFFFFF);
            ResearchDetailScreen.slot(gg, ox, oy);
            if (studied) {
                ItemStack out = new ItemStack((ItemConvertible)LearningBookMod.PORTAL_PEDESTAL_ITEM);
                gg.drawItem(out, ox + 1, oy + 1);
                if (mouseX >= ox && mouseX < ox + 18 && mouseY >= oy && mouseY < oy + 18) {
                    hoveredStack = out;
                }
            } else {
                gg.drawCenteredTextWithShadow(this.textRenderer, "?", colX + 27, colY + 22, 16769658);
                gg.drawCenteredTextWithShadow(this.textRenderer, "?", ox + 9, oy + 5, 16769658);
                int hy = oy + 24;
                for (OrderedText line : this.textRenderer.wrapLines((StringVisitable)Text.translatable((String)"gui.learningbook.recipe_locked"), 96)) {
                    gg.drawText(this.textRenderer, line, colX + 27 - this.textRenderer.getWidth(line) / 2, hy, 0x999999, false);
                    hy += 10;
                }
            }
            if (!hoveredStack.isEmpty()) {
                gg.drawItemTooltip(this.textRenderer, hoveredStack, mouseX, mouseY);
            }
        } else {
            int cxm = colX + 27;
            int cym = colY + 36;
            gg.fill(cxm - 30, cym - 30, cxm + 30, cym + 30, -12835328);
            gg.fill(cxm - 29, cym - 29, cxm + 29, cym + 29, -15397842);
            if (studied) {
                gg.getMatrices().push();
                gg.getMatrices().translate((float)(cxm - 24), (float)(cym - 24), 0.0f);
                gg.getMatrices().scale(3.0f, 3.0f, 1.0f);
                gg.drawItem(new ItemStack((ItemConvertible)this.requiredItem()), 0, 0);
                gg.getMatrices().pop();
                gg.drawCenteredTextWithShadow(this.textRenderer, (Text)Text.translatable((String)"gui.learningbook.place_hint"), cxm, cym + 36, 10940582);
            } else {
                gg.getMatrices().push();
                gg.getMatrices().translate((float)cxm, (float)(cym - 8), 0.0f);
                gg.getMatrices().scale(3.0f, 3.0f, 1.0f);
                gg.drawCenteredTextWithShadow(this.textRenderer, "?", 0, 0, 16769658);
                gg.getMatrices().pop();
            }
        }
        super.render(gg, mouseX, mouseY, partialTick);
    }
}

