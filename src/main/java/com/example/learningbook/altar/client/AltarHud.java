package com.example.learningbook.altar.client;

import com.example.learningbook.altar.altar.SacrificeAltarBlockEntity;
import com.example.learningbook.altar.soul.SoulType;
import com.example.learningbook.altar.soul.SoulTypes;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Small panel next to the crosshair while looking at an altar: site quality, energy bar, stored souls, influence state. */
public final class AltarHud {
    private AltarHud() {}

    public static void init() {
        HudRenderCallback.EVENT.register(AltarHud::render);
    }

    private static void render(DrawContext ctx, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockEntity be = mc.world.getBlockEntity(hit.getBlockPos());
        if (!(be instanceof SacrificeAltarBlockEntity altar)) return;

        TextRenderer tr = mc.textRenderer;
        List<Text> lines = new ArrayList<>();
        lines.add(Text.translatable("altar.learningbook.hud.title"));
        lines.add(Text.translatable("altar.learningbook.hud.place", Text.translatable(altar.getTier().translationKey()), altar.getEnvScore()));
        lines.add(Text.translatable("altar.learningbook.hud.energy", altar.getEnergy(), altar.getEnergyCapacity()));
        int barLine = lines.size();
        lines.add(Text.empty());
        Map<Identifier, Integer> souls = altar.getSouls().view();
        lines.add(Text.translatable(souls.isEmpty() ? "altar.learningbook.hud.no_souls" : "altar.learningbook.hud.souls"));
        int soulStart = lines.size();
        for (Map.Entry<Identifier, Integer> e : souls.entrySet()) {
            lines.add(Text.translatable(SoulTypes.getOrUnknown(e.getKey()).translationKey()).append(" x" + e.getValue() + "/" + altar.getSoulCapacity()));
        }
        lines.add(altar.isInfluenceSaturated() ? Text.translatable("altar.learningbook.hud.saturated")
                : Text.translatable("altar.learningbook.hud.influence", altar.getConverted(), com.example.learningbook.altar.AltarConfig.get().maxConvertedPerAltar));

        int w = 0;
        for (Text t : lines) w = Math.max(w, tr.getWidth(t));
        w = Math.max(w, 110);
        int h = lines.size() * 11;
        int x = ctx.getScaledWindowWidth() / 2 + 18, y = ctx.getScaledWindowHeight() / 2 - h / 2;
        ctx.fill(x - 4, y - 4, x + w + 4, y + h + 2, 0xA0140C22);
        ctx.fill(x - 4, y - 4, x - 3, y + h + 2, 0xFF7A4FD0);
        int i = 0;
        List<Map.Entry<Identifier, Integer>> entries = new ArrayList<>(souls.entrySet());
        for (Text t : lines) {
            int color = 0xE8E0FF;
            if (i == 0) color = 0xFF8FA8;
            else if (i >= soulStart && i < soulStart + entries.size()) {
                SoulType st = SoulTypes.getOrUnknown(entries.get(i - soulStart).getKey());
                color = st.color();
            }
            ctx.drawTextWithShadow(tr, t, x, y + i * 11, color);
            i++;
        }
        float f = altar.getEnergyCapacity() == 0 ? 0 : (float) altar.getEnergy() / altar.getEnergyCapacity();
        int by = y + barLine * 11 + 2;
        ctx.fill(x, by, x + w, by + 5, 0xFF1A1030);
        int fw = Math.round(w * f);
        ctx.fill(x, by, x + fw / 2, by + 5, 0xFF3A6DF0);
        ctx.fill(x + fw / 2, by, x + fw, by + 5, 0xFFE0305A);
    }
}
