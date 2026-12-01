package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.ShardWraithEntity;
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

/** Модель осколочного призрака (64x64). UV совпадают с tools/gen_wraith_texture.py. Перёд — -Z. */
public class ShardWraithModel extends EntityModel<ShardWraithEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(LearningBookMod.id("shard_wraith"), "main");
    private static final int SHARDS = 6;

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart armL;
    private final ModelPart armR;
    private final ModelPart[] shards = new ModelPart[SHARDS];

    public ShardWraithModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.armL = root.getChild("arm_l");
        this.armR = root.getChild("arm_r");
        for (int i = 0; i < SHARDS; i++) {
            this.shards[i] = root.getChild("shard" + i);
        }
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f),
            ModelTransform.pivot(0.0f, 6.0f, 0.0f));
        head.addChild("horn_l", ModelPartBuilder.create().uv(8, 48).cuboid(-1.0f, -4.0f, -0.5f, 2.0f, 4.0f, 1.0f),
            ModelTransform.of(-2.5f, -8.0f, 0.0f, 0.0f, 0.0f, -0.35f));
        head.addChild("horn_r", ModelPartBuilder.create().uv(8, 48).cuboid(-1.0f, -4.0f, -0.5f, 2.0f, 4.0f, 1.0f),
            ModelTransform.of(2.5f, -8.0f, 0.0f, 0.0f, 0.0f, 0.35f));
        root.addChild("torso", ModelPartBuilder.create().uv(0, 16).cuboid(-4.0f, 0.0f, -2.0f, 8.0f, 10.0f, 4.0f),
            ModelTransform.pivot(0.0f, 6.0f, 0.0f));
        root.addChild("robe", ModelPartBuilder.create().uv(0, 32).cuboid(-3.0f, 0.0f, -2.0f, 6.0f, 8.0f, 4.0f),
            ModelTransform.pivot(0.0f, 16.0f, 0.0f));
        root.addChild("arm_l", ModelPartBuilder.create().uv(32, 16).mirrored().cuboid(-1.5f, -1.0f, -1.5f, 3.0f, 10.0f, 3.0f),
            ModelTransform.pivot(5.5f, 7.0f, 0.0f));
        ModelPartData armR = root.addChild("arm_r", ModelPartBuilder.create().uv(32, 16).cuboid(-1.5f, -1.0f, -1.5f, 3.0f, 10.0f, 3.0f),
            ModelTransform.pivot(-5.5f, 7.0f, 0.0f));
        armR.addChild("blade", ModelPartBuilder.create().uv(32, 32).cuboid(-0.5f, -1.5f, -10.0f, 1.0f, 3.0f, 10.0f),
            ModelTransform.pivot(0.0f, 9.0f, 0.0f));
        for (int i = 0; i < SHARDS; i++) {
            root.addChild("shard" + i, ModelPartBuilder.create().uv(0, 48).cuboid(-1.0f, -1.5f, -0.5f, 2.0f, 3.0f, 1.0f),
                ModelTransform.NONE);
        }
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(ShardWraithEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        this.head.yaw = headYaw * ((float) Math.PI / 180.0f);
        this.head.pitch = headPitch * ((float) Math.PI / 180.0f);
        float sway = (float) Math.sin(age * 0.08f) * 0.05f;
        this.armL.pitch = (float) Math.cos(limbAngle * 0.6f) * 0.5f * limbDistance + sway;
        this.armL.roll = -0.08f;
        if (entity.isAttacking()) {
            this.armR.pitch = -1.45f + (float) Math.sin(age * 0.5f) * 0.25f;   // замах клинком
        } else {
            this.armR.pitch = -(float) Math.cos(limbAngle * 0.6f) * 0.5f * limbDistance - sway;
        }
        this.armR.roll = 0.08f;
        // Осколки-орбита вокруг торса.
        for (int i = 0; i < SHARDS; i++) {
            float a = age * 0.08f + i * ((float) Math.PI * 2.0f / SHARDS);
            ModelPart s = this.shards[i];
            s.pivotX = (float) Math.cos(a) * 10.0f;
            s.pivotZ = (float) Math.sin(a) * 10.0f;
            s.pivotY = 11.0f + (float) Math.sin(age * 0.1f + i * 1.7f) * 3.0f;
            s.yaw = -a;
            s.roll = 0.3f * (float) Math.sin(age * 0.07f + i);
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
