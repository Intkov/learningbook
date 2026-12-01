package com.example.learningbook.client;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.PortalPedestalBlockEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;


public class PedestalRenderer
implements BlockEntityRenderer<PortalPedestalBlockEntity> {
    private final ItemRenderer itemRenderer;

    public PedestalRenderer(BlockEntityRendererFactory.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    public void render(PortalPedestalBlockEntity be, float partialTick, MatrixStack pose, VertexConsumerProvider buffers, int light, int overlay) {
        int placed = be.getPlaced();
        if (placed <= 0 || be.getWorld() == null) {
            return;
        }
        float time = (float)be.getWorld().getTime() + partialTick;
        for (int i = 0; i < placed; ++i) {
            double angle = Math.toRadians((double)i * 60.0 + (double)time * 1.5);
            float bob = (float)Math.sin((double)time * 0.08 + (double)i) * 0.04f;
            pose.push();
            pose.translate(0.5 + Math.cos(angle) * 0.27, 1.12 + (double)bob, 0.5 + Math.sin(angle) * 0.27);
            pose.scale(0.5f, 0.5f, 0.5f);
            pose.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 3.0f + (float)i * 60.0f));
            this.itemRenderer.renderItem(new ItemStack((ItemConvertible)LearningBookMod.ASTRAL_SHARDS[i]), ModelTransformationMode.GROUND, light, OverlayTexture.DEFAULT_UV, pose, buffers, be.getWorld(), 0);
            pose.pop();
        }
    }
}

