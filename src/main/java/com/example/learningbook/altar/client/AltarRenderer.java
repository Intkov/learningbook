package com.example.learningbook.altar.client;

import com.example.learningbook.altar.AltarItems;
import com.example.learningbook.altar.altar.SacrificeAltarBlockEntity;
import com.example.learningbook.altar.soul.SoulEssenceItem;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Floating resonance crystal above the basin plus orbiting, colour-tinted soul orbs (1 orb per ~12 stored souls, max 8). */
public class AltarRenderer implements BlockEntityRenderer<SacrificeAltarBlockEntity> {
    private static final Map<Identifier, ItemStack> ORBS = new HashMap<>();
    private static ItemStack heart;
    private final ItemRenderer items;

    public AltarRenderer(BlockEntityRendererFactory.Context ctx) {
        this.items = ctx.getItemRenderer();
    }

    @Override
    public void render(SacrificeAltarBlockEntity be, float tickDelta, MatrixStack m, VertexConsumerProvider vcp, int light, int overlay) {
        World w = be.getWorld();
        if (w == null) return;
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        float time = w.getTime() + tickDelta;
        float energy = be.getEnergyCapacity() == 0 ? 0 : (float) be.getEnergy() / be.getEnergyCapacity();
        if (heart == null) heart = new ItemStack(AltarItems.RESONANCE_CRYSTAL);

        m.push();
        m.translate(0.5, 1.12 + 0.06 * Math.sin(time * 0.07), 0.5);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * (1.5f + 3f * energy)));
        float s = 0.45f + 0.2f * energy;
        m.scale(s, s, s);
        items.renderItem(heart, ModelTransformationMode.GROUND, full, overlay, m, vcp, w, 0);
        m.pop();

        int total = be.getSouls().total();
        if (total <= 0) return;
        List<Identifier> types = new ArrayList<>(be.getSouls().view().keySet());
        int orbs = Math.min(8, (total + 11) / 12);
        for (int i = 0; i < orbs; i++) {
            double a = Math.toRadians(i * (360.0 / orbs) + time * 2.0);
            Identifier t = types.get(i % types.size());
            ItemStack stack = ORBS.computeIfAbsent(t, id -> SoulEssenceItem.create(id, 1));
            m.push();
            m.translate(0.5 + Math.cos(a) * 0.34, 1.0 + 0.05 * Math.sin(time * 0.1 + i), 0.5 + Math.sin(a) * 0.34);
            m.scale(0.3f, 0.3f, 0.3f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-time * 4f));
            items.renderItem(stack, ModelTransformationMode.GROUND, full, overlay, m, vcp, w, i);
            m.pop();
        }
    }
}
