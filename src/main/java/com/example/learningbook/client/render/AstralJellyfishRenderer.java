package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.AstralJellyfishEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class AstralJellyfishRenderer extends MobEntityRenderer<AstralJellyfishEntity, AstralJellyfishModel> {
    private static final Identifier TEXTURE = LearningBookMod.id("textures/entity/astral_jellyfish.png");

    public AstralJellyfishRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new AstralJellyfishModel(ctx.getPart(AstralJellyfishModel.LAYER)), 0.0f);
    }

    @Override
    public Identifier getTexture(AstralJellyfishEntity entity) {
        return TEXTURE;
    }

    @Override
    protected RenderLayer getRenderLayer(AstralJellyfishEntity entity, boolean showBody, boolean translucent, boolean showOutline) {
        if (showBody) {
            return RenderLayer.getEntityTranslucent(TEXTURE);
        }
        return super.getRenderLayer(entity, showBody, translucent, showOutline);
    }

    /** Светится: полная яркость блочного света. */
    @Override
    protected int getBlockLight(AstralJellyfishEntity entity, BlockPos pos) {
        return 15;
    }
}
