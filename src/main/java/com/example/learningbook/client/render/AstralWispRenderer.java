package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.AstralWispEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class AstralWispRenderer extends MobEntityRenderer<AstralWispEntity, AstralWispModel> {
    private static final Identifier TEXTURE = LearningBookMod.id("textures/entity/astral_wisp.png");

    public AstralWispRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new AstralWispModel(ctx.getPart(AstralWispModel.LAYER)), 0.0f);
    }

    @Override
    public Identifier getTexture(AstralWispEntity entity) {
        return TEXTURE;
    }

    @Override
    protected RenderLayer getRenderLayer(AstralWispEntity entity, boolean showBody, boolean translucent, boolean showOutline) {
        if (showBody) {
            return RenderLayer.getEntityTranslucent(TEXTURE);
        }
        return super.getRenderLayer(entity, showBody, translucent, showOutline);
    }

    /** Светится: полная яркость блочного света. */
    @Override
    protected int getBlockLight(AstralWispEntity entity, BlockPos pos) {
        return 15;
    }
}
