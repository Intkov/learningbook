package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.CrystalKingEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.util.Identifier;

public class CrystalKingRenderer extends MobEntityRenderer<CrystalKingEntity, CrystalKingModel> {
    private static final Identifier TEXTURE = LearningBookMod.id("textures/entity/crystal_king.png");
    private static final Identifier GLOW = LearningBookMod.id("textures/entity/crystal_king_glow.png");

    public CrystalKingRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new CrystalKingModel(ctx.getPart(CrystalKingModel.LAYER)), 0.6f);
        this.addFeature(new GlowFeature(this));
    }

    @Override
    public Identifier getTexture(CrystalKingEntity entity) {
        return TEXTURE;
    }

    /** Слой свечения: глаза, розовые камни, кристаллы-крылья. Остальное остаётся тёмным. */
    private static class GlowFeature extends EyesFeatureRenderer<CrystalKingEntity, CrystalKingModel> {
        GlowFeature(FeatureRendererContext<CrystalKingEntity, CrystalKingModel> context) {
            super(context);
        }

        @Override
        public RenderLayer getEyesTexture() {
            return RenderLayer.getEyes(GLOW);
        }
    }
}
