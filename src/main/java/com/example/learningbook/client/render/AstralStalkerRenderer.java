package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.AstralStalkerEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.ZombieEntityModel;
import net.minecraft.util.Identifier;

public class AstralStalkerRenderer extends BipedEntityRenderer<AstralStalkerEntity, ZombieEntityModel<AstralStalkerEntity>> {
    private static final Identifier TEXTURE = LearningBookMod.id("textures/entity/astral_stalker.png");

    public AstralStalkerRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new ZombieEntityModel<>(ctx.getPart(EntityModelLayers.ZOMBIE)), 0.5f);
    }

    @Override
    public Identifier getTexture(AstralStalkerEntity entity) {
        return TEXTURE;
    }
}
