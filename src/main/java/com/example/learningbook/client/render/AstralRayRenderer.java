package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.AstralRayEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class AstralRayRenderer extends MobEntityRenderer<AstralRayEntity, AstralRayModel> {
    private static final Identifier TEXTURE = LearningBookMod.id("textures/entity/astral_ray.png");

    public AstralRayRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new AstralRayModel(ctx.getPart(AstralRayModel.LAYER)), 0.0f);
    }

    @Override
    public Identifier getTexture(AstralRayEntity entity) {
        return TEXTURE;
    }

    /** Полупрозрачные края крыльев. */
    @Override
    protected RenderLayer getRenderLayer(AstralRayEntity entity, boolean showBody, boolean translucent, boolean showOutline) {
        if (showBody) {
            return RenderLayer.getEntityTranslucent(TEXTURE);
        }
        return super.getRenderLayer(entity, showBody, translucent, showOutline);
    }

    /** Светится (фонарь): полная яркость блочного света. */
    @Override
    protected int getBlockLight(AstralRayEntity entity, BlockPos pos) {
        return 15;
    }
}
