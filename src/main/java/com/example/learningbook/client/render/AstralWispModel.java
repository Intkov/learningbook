package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.AstralWispEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;

/** Модель духа-светлячка. UV совпадают с tools/gen_wisp_texture.py. Перёд модели — -Z, хвост — +Z. */
public class AstralWispModel extends EntityModel<AstralWispEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(LearningBookMod.id("astral_wisp"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart eyes;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;

    public AstralWispModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.eyes = this.head.getChild("eyes");
        this.tail1 = root.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-2.5f, -2.5f, -2.5f, 5.0f, 5.0f, 5.0f),
            ModelTransform.pivot(0.0f, 20.0f, 0.0f));
        head.addChild("eyes", ModelPartBuilder.create()
            .uv(0, 10).cuboid(-2.0f, -1.0f, -3.0f, 1.0f, 2.0f, 1.0f)
            .uv(0, 10).cuboid(1.0f, -1.0f, -3.0f, 1.0f, 2.0f, 1.0f), ModelTransform.NONE);
        ModelPartData t1 = root.addChild("tail1", ModelPartBuilder.create().uv(0, 14).cuboid(-2.0f, -2.0f, 0.0f, 4.0f, 4.0f, 4.0f),
            ModelTransform.pivot(0.0f, 20.0f, 2.5f));
        ModelPartData t2 = t1.addChild("tail2", ModelPartBuilder.create().uv(0, 22).cuboid(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 3.0f),
            ModelTransform.pivot(0.0f, 0.0f, 4.0f));
        t2.addChild("tail3", ModelPartBuilder.create().uv(0, 28).cuboid(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 2.0f),
            ModelTransform.pivot(0.0f, 0.0f, 3.0f));
        return TexturedModelData.of(data, 32, 32);
    }

    @Override
    public void setAngles(AstralWispEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        // «Восьмёрка»: x на половинной частоте относительно y.
        this.root.pivotX = (float) Math.sin(age * 0.07f) * 1.2f;
        this.root.pivotY = (float) Math.sin(age * 0.14f) * 0.8f;
        this.head.yaw = headYaw * ((float) Math.PI / 180.0f);
        this.head.pitch = headPitch * ((float) Math.PI / 180.0f);
        // Моргание: ~4 c цикл, закрыто 3 тика.
        this.eyes.yScale = (age % 80.0f) < 3.0f ? 0.1f : 1.0f;
        // Хвост запаздывает: фазовый сдвиг по сегментам.
        this.tail1.yaw = (float) Math.sin(age * 0.25f) * 0.3f;
        this.tail2.yaw = (float) Math.sin(age * 0.25f - 0.9f) * 0.4f;
        this.tail3.yaw = (float) Math.sin(age * 0.25f - 1.8f) * 0.5f;
        this.tail1.pitch = (float) Math.sin(age * 0.2f) * 0.1f - Math.min(limbDistance, 1.0f) * 0.2f;
        this.tail2.pitch = (float) Math.sin(age * 0.2f - 0.9f) * 0.12f;
        this.tail3.pitch = (float) Math.sin(age * 0.2f - 1.8f) * 0.15f;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
