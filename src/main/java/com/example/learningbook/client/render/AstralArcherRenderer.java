package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.AstralArcherEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.SkeletonEntityModel;
import net.minecraft.util.Identifier;

public class AstralArcherRenderer extends BipedEntityRenderer<AstralArcherEntity, SkeletonEntityModel<AstralArcherEntity>> {
    private static final Identifier TEXTURE = LearningBookMod.id("textures/entity/astral_archer.png");

    public AstralArcherRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new SkeletonEntityModel<>(ctx.getPart(EntityModelLayers.SKELETON)), 0.5f);
    }

    @Override
    public Identifier getTexture(AstralArcherEntity entity) {
        return TEXTURE;
    }
}
