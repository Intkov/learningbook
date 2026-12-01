package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.StarCarpEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class StarCarpRenderer extends MobEntityRenderer<StarCarpEntity, StarCarpModel> {
    private static final Identifier TEXTURE = LearningBookMod.id("textures/entity/star_carp.png");

    public StarCarpRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new StarCarpModel(ctx.getPart(StarCarpModel.LAYER)), 0.2f);
    }

    @Override
    public Identifier getTexture(StarCarpEntity entity) {
        return TEXTURE;
    }

    /** Как у ванильных рыб: покачивание, на суше — лежит на боку. */
    @Override
    protected void setupTransforms(StarCarpEntity entity, MatrixStack matrices, float animationProgress, float bodyYaw, float tickDelta) {
        super.setupTransforms(entity, matrices, animationProgress, bodyYaw, tickDelta);
        float f = 4.3f * MathHelper.sin(0.6f * animationProgress);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f));
        if (!entity.isTouchingWater()) {
            matrices.translate(0.1f, 0.1f, -0.1f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90.0f));
        }
    }

    /** Светится (звёздчатый узел): полная яркость блочного света. */
    @Override
    protected int getBlockLight(StarCarpEntity entity, BlockPos pos) {
        return 15;
    }
}
