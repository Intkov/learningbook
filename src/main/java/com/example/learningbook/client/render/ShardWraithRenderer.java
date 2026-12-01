package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.ShardWraithEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.util.Identifier;

public class ShardWraithRenderer extends MobEntityRenderer<ShardWraithEntity, ShardWraithModel> {
    private static final Identifier TEXTURE = LearningBookMod.id("textures/entity/shard_wraith.png");
    private static final Identifier GLOW = LearningBookMod.id("textures/entity/shard_wraith_glow.png");

    public ShardWraithRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new ShardWraithModel(ctx.getPart(ShardWraithModel.LAYER)), 0.4f);
        this.addFeature(new GlowFeature(this));
    }

    @Override
    public Identifier getTexture(ShardWraithEntity entity) {
        return TEXTURE;
    }

    /** Слой свечения: глаза, ядро, осколки и клинок светятся, тело остаётся тёмным. */
    private static class GlowFeature extends EyesFeatureRenderer<ShardWraithEntity, ShardWraithModel> {
        GlowFeature(FeatureRendererContext<ShardWraithEntity, ShardWraithModel> context) {
            super(context);
        }

        @Override
        public RenderLayer getEyesTexture() {
            return RenderLayer.getEyes(GLOW);
        }
    }
}
