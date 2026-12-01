package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.StarCarpEntity;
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

/** Модель звёздного карпа. UV совпадают с tools/gen_carp_texture.py. Перёд — -Z, хвост — +Z. */
public class StarCarpModel extends EntityModel<StarCarpEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(LearningBookMod.id("star_carp"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart tailBase;
    private final ModelPart tailFin;
    private final ModelPart dorsal;
    private final ModelPart finL;
    private final ModelPart finR;

    public StarCarpModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        ModelPart body = root.getChild("body");
        this.tailBase = body.getChild("tail_base");
        this.tailFin = this.tailBase.getChild("tail_fin");
        this.dorsal = body.getChild("dorsal");
        this.finL = body.getChild("fin_l");
        this.finR = body.getChild("fin_r");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-1.5f, -2.0f, -4.0f, 3.0f, 4.0f, 8.0f),
            ModelTransform.pivot(0.0f, 21.0f, 0.0f));
        root.addChild("head", ModelPartBuilder.create().uv(24, 0).cuboid(-1.5f, -1.5f, -3.0f, 3.0f, 3.0f, 3.0f),
            ModelTransform.pivot(0.0f, 21.0f, -4.0f));
        ModelPartData base = body.addChild("tail_base", ModelPartBuilder.create().uv(38, 0).cuboid(-0.5f, -1.5f, 0.0f, 1.0f, 3.0f, 3.0f),
            ModelTransform.pivot(0.0f, 0.0f, 4.0f));
        base.addChild("tail_fin", ModelPartBuilder.create().uv(0, 14).cuboid(-0.5f, -3.0f, 0.0f, 1.0f, 6.0f, 4.0f),
            ModelTransform.pivot(0.0f, 0.0f, 3.0f));
        body.addChild("dorsal", ModelPartBuilder.create().uv(12, 14).cuboid(-0.5f, -4.0f, 0.0f, 1.0f, 4.0f, 5.0f),
            ModelTransform.of(0.0f, -2.0f, -2.0f, -0.25f, 0.0f, 0.0f));
        body.addChild("fin_r", ModelPartBuilder.create().uv(26, 14).cuboid(0.0f, -0.5f, 0.0f, 3.0f, 1.0f, 3.0f),
            ModelTransform.of(1.5f, 1.0f, -2.0f, 0.0f, 0.0f, 0.5f));
        body.addChild("fin_l", ModelPartBuilder.create().uv(26, 14).mirrored().cuboid(-3.0f, -0.5f, 0.0f, 3.0f, 1.0f, 3.0f),
            ModelTransform.of(-1.5f, 1.0f, -2.0f, 0.0f, 0.0f, -0.5f));
        return TexturedModelData.of(data, 64, 32);
    }

    @Override
    public void setAngles(StarCarpEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        float k = entity.isTouchingWater() ? 1.0f : 1.6f;
        float w = 0.6f * age;
        this.head.yaw = -k * 0.12f * (float) Math.sin(w - 0.4f);
        this.tailBase.yaw = -k * 0.3f * (float) Math.sin(w);
        this.tailFin.yaw = -k * 0.5f * (float) Math.sin(w - 0.7f);
        this.dorsal.yaw = -k * 0.15f * (float) Math.sin(w - 0.3f);
        float flap = (float) Math.sin(age * 0.3f) * 0.25f;     // взмахи плавников
        this.finR.roll = 0.5f + flap;
        this.finL.roll = -0.5f - flap;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
