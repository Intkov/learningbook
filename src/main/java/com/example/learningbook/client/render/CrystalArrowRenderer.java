package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.CrystalArrowEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.ProjectileEntityRenderer;
import net.minecraft.util.Identifier;

public class CrystalArrowRenderer extends ProjectileEntityRenderer<CrystalArrowEntity> {
    private static final Identifier TEXTURE = LearningBookMod.id("textures/entity/crystal_arrow.png");

    public CrystalArrowRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public Identifier getTexture(CrystalArrowEntity entity) {
        return TEXTURE;
    }
}
