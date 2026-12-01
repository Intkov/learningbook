package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.CrystalKingEntity;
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
import net.minecraft.util.math.MathHelper;

/**
 * Модель кристального короля, текстура 128x128. UV совпадают с tools/gen_king_texture.py. Перёд — -Z.
 * Все части — дети группы "main" (она парит и покачивается). Крылья: 4 призмы с каждой стороны, веер раскрывается.
 */
public class CrystalKingModel extends EntityModel<CrystalKingEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(LearningBookMod.id("crystal_king"), "main");
    private static final int[] BLADE_LEN = {16, 13, 10, 8};
    private static final int[] BLADE_U = {0, 6, 12, 18};

    private final ModelPart root;
    private final ModelPart main;
    private final ModelPart head;
    private final ModelPart armL;
    private final ModelPart armR;
    private final ModelPart skirt;
    private final ModelPart[] wingsL = new ModelPart[4];
    private final ModelPart[] wingsR = new ModelPart[4];

    public CrystalKingModel(ModelPart root) {
        this.root = root;
        this.main = root.getChild("main");
        this.head = this.main.getChild("head");
        this.armL = this.main.getChild("arm_l");
        this.armR = this.main.getChild("arm_r");
        this.skirt = this.main.getChild("skirt");
        ModelPart torso = this.main.getChild("torso");
        for (int i = 0; i < 4; i++) {
            this.wingsL[i] = torso.getChild("wing_l" + i);
            this.wingsR[i] = torso.getChild("wing_r" + i);
        }
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData main = data.getRoot().addChild("main", ModelPartBuilder.create(), ModelTransform.NONE);

        ModelPartData head = main.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f),
            ModelTransform.pivot(0.0f, 2.0f, 0.0f));
        // Корона: обод 9x2x9, 4 угловых зубца (наклонены наружу), высокий центральный, розовый камень спереди.
        head.addChild("crown", ModelPartBuilder.create().uv(32, 0).cuboid(-4.5f, -1.0f, -4.5f, 9.0f, 2.0f, 9.0f),
            ModelTransform.pivot(0.0f, -8.0f, 0.0f));
        float[][] prongs = {{-3.5f, -3.5f}, {3.5f, -3.5f}, {-3.5f, 3.5f}, {3.5f, 3.5f}};
        for (int i = 0; i < 4; i++) {
            float px = prongs[i][0];
            float pz = prongs[i][1];
            head.addChild("prong" + i, ModelPartBuilder.create().uv(68, 0).cuboid(-0.5f, -4.0f, -0.5f, 1.0f, 4.0f, 1.0f),
                ModelTransform.of(px, -9.0f, pz, pz > 0 ? -0.2f : 0.2f, 0.0f, px > 0 ? 0.2f : -0.2f));
        }
        head.addChild("prong_big", ModelPartBuilder.create().uv(72, 0).cuboid(-0.5f, -6.0f, -0.5f, 1.0f, 6.0f, 1.0f),
            ModelTransform.pivot(0.0f, -9.0f, 0.0f));
        head.addChild("crown_gem", ModelPartBuilder.create().uv(76, 0).cuboid(-1.0f, -1.0f, -1.0f, 2.0f, 2.0f, 1.0f),
            ModelTransform.pivot(0.0f, -8.0f, -4.5f));

        ModelPartData torso = main.addChild("torso", ModelPartBuilder.create().uv(0, 16).cuboid(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f),
            ModelTransform.pivot(0.0f, 2.0f, 0.0f));
        main.addChild("skirt", ModelPartBuilder.create().uv(24, 16).cuboid(-4.0f, 0.0f, -2.0f, 8.0f, 8.0f, 4.0f),
            ModelTransform.pivot(0.0f, 14.0f, 0.0f));

        ModelPartData armR = main.addChild("arm_r", ModelPartBuilder.create().uv(48, 16).cuboid(-1.5f, -1.0f, -1.5f, 3.0f, 10.0f, 3.0f),
            ModelTransform.pivot(-5.5f, 3.0f, 0.0f));
        armR.addChild("pad_r", ModelPartBuilder.create().uv(60, 16).cuboid(-2.0f, -1.0f, -2.0f, 4.0f, 2.0f, 4.0f),
            ModelTransform.pivot(-0.5f, -1.0f, 0.0f));
        ModelPartData armL = main.addChild("arm_l", ModelPartBuilder.create().uv(48, 16).mirrored().cuboid(-1.5f, -1.0f, -1.5f, 3.0f, 10.0f, 3.0f),
            ModelTransform.pivot(5.5f, 3.0f, 0.0f));
        armL.addChild("pad_l", ModelPartBuilder.create().uv(60, 16).mirrored().cuboid(-2.0f, -1.0f, -2.0f, 4.0f, 2.0f, 4.0f),
            ModelTransform.pivot(0.5f, -1.0f, 0.0f));

        // Крылья: призмы 2xLx1, острие вверх; общий UV для левой и правой сторон. Дети торса, за спиной (+Z).
        for (int i = 0; i < 4; i++) {
            int len = BLADE_LEN[i];
            float y = 1.0f + i * 2.5f;
            torso.addChild("wing_r" + i, ModelPartBuilder.create().uv(BLADE_U[i], 40).cuboid(-1.0f, -len, -0.5f, 2.0f, len, 1.0f),
                ModelTransform.pivot(-2.5f, y, 2.5f));
            torso.addChild("wing_l" + i, ModelPartBuilder.create().uv(BLADE_U[i], 40).mirrored().cuboid(-1.0f, -len, -0.5f, 2.0f, len, 1.0f),
                ModelTransform.pivot(2.5f, y, 2.5f));
        }
        return TexturedModelData.of(data, 128, 128);
    }

    @Override
    public void setAngles(CrystalKingEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        float open = entity.getWingProgress();
        this.main.pivotY = -1.0f + MathHelper.sin(age * 0.07f) * 1.0f;          // парение
        this.head.yaw = headYaw * ((float) Math.PI / 180.0f);
        this.head.pitch = headPitch * ((float) Math.PI / 180.0f);
        this.skirt.pitch = 0.05f * MathHelper.sin(age * 0.07f + 1.0f) + 0.4f * limbDistance;
        float sway = MathHelper.sin(age * 0.06f) * 0.05f;
        if (entity.isCharging()) {
            this.armL.pitch = -2.5f;
            this.armR.pitch = -2.5f;
        } else if (entity.isAttacking()) {
            this.armL.pitch = -1.2f + MathHelper.sin(age * 0.6f) * 0.25f;
            this.armR.pitch = -1.2f - MathHelper.sin(age * 0.6f) * 0.25f;
        } else {
            this.armL.pitch = MathHelper.cos(limbAngle * 0.6f) * 0.4f * limbDistance + sway;
            this.armR.pitch = -MathHelper.cos(limbAngle * 0.6f) * 0.4f * limbDistance - sway;
        }
        this.armL.roll = -0.1f;
        this.armR.roll = 0.1f;
        for (int i = 0; i < 4; i++) {
            // Закрытые: узкий веер почти вертикально; раскрытые: широкий веер до ~100°. Лёгкое «дыхание» крыльев.
            float closed = 0.15f + i * 0.12f;
            float opened = 0.5f + i * 0.4f;
            float a = MathHelper.lerp(open, closed, opened) + 0.04f * MathHelper.sin(age * 0.1f + i);
            this.wingsL[i].roll = a;
            this.wingsR[i].roll = -a;
            this.wingsL[i].pitch = -0.2f;
            this.wingsR[i].pitch = -0.2f;
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
