package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.AstralRayEntity;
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
 * Модель астрального ската, текстура 128x64. UV совпадают с tools/gen_ray_texture.py.
 * Перёд — -Z, хвост — +Z. Размах 48 px = 3 блока: тело 16 + два крыла по 16.
 * Анимации: взмахи крыльев, волна по хвосту (4 звена), покачивание фонаря, наклон по вертикальной скорости.
 */
public class AstralRayModel extends EntityModel<AstralRayEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(LearningBookMod.id("astral_ray"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart wingR;
    private final ModelPart wingL;
    private final ModelPart[] tail = new ModelPart[4];
    private final ModelPart stalk;

    public AstralRayModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.wingR = this.body.getChild("wing_r");
        this.wingL = this.body.getChild("wing_l");
        ModelPart seg = this.body.getChild("tail0");
        for (int i = 0; i < 4; i++) {
            this.tail[i] = seg;
            if (i < 3) {
                seg = seg.getChild("tail" + (i + 1));
            }
        }
        this.stalk = this.body.getChild("stalk");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData body = root.addChild("body",
            ModelPartBuilder.create().uv(0, 0).cuboid(-8.0f, -1.5f, -10.0f, 16.0f, 3.0f, 20.0f),
            ModelTransform.pivot(0.0f, 18.0f, 0.0f));
        // Крылья: тонкие пластины 16x1x14, общий UV (левое — зеркальное).
        body.addChild("wing_r", ModelPartBuilder.create().uv(0, 24).cuboid(0.0f, -0.5f, -7.0f, 16.0f, 1.0f, 14.0f),
            ModelTransform.pivot(8.0f, -0.5f, 0.0f));
        body.addChild("wing_l", ModelPartBuilder.create().uv(0, 24).mirrored().cuboid(-16.0f, -0.5f, -7.0f, 16.0f, 1.0f, 14.0f),
            ModelTransform.pivot(-8.0f, -0.5f, 0.0f));
        // Хвост: 4 звена, последнее — лопасть-«лист».
        ModelPartData t0 = body.addChild("tail0", ModelPartBuilder.create().uv(72, 0).cuboid(-1.5f, -0.5f, 0.0f, 3.0f, 1.0f, 6.0f),
            ModelTransform.pivot(0.0f, 0.0f, 10.0f));
        ModelPartData t1 = t0.addChild("tail1", ModelPartBuilder.create().uv(90, 0).cuboid(-1.0f, -0.5f, 0.0f, 2.0f, 1.0f, 6.0f),
            ModelTransform.pivot(0.0f, 0.0f, 6.0f));
        ModelPartData t2 = t1.addChild("tail2", ModelPartBuilder.create().uv(72, 8).cuboid(-1.0f, -0.5f, 0.0f, 2.0f, 1.0f, 6.0f),
            ModelTransform.pivot(0.0f, 0.0f, 6.0f));
        t2.addChild("tail3", ModelPartBuilder.create().uv(0, 40).cuboid(-3.0f, -0.5f, 0.0f, 6.0f, 1.0f, 8.0f),
            ModelTransform.pivot(0.0f, 0.0f, 6.0f));
        // Фонарь удильщика: стебель 1x1x6 вперёд-вниз и светящийся шар 4x4x4 на конце.
        ModelPartData stalk = body.addChild("stalk", ModelPartBuilder.create().uv(106, 0).cuboid(-0.5f, -0.5f, -6.0f, 1.0f, 1.0f, 6.0f),
            ModelTransform.of(0.0f, -1.0f, -10.0f, 0.35f, 0.0f, 0.0f));
        stalk.addChild("lantern", ModelPartBuilder.create().uv(88, 8).cuboid(-2.0f, -2.0f, -4.0f, 4.0f, 4.0f, 4.0f),
            ModelTransform.pivot(0.0f, 0.0f, -5.0f));
        return TexturedModelData.of(data, 128, 64);
    }

    @Override
    public void setAngles(AstralRayEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        float w = age * 0.09f;
        float flap = MathHelper.sin(w) * 0.32f;
        this.wingR.roll = 0.08f + flap;
        this.wingL.roll = -0.08f - flap;
        this.wingR.pitch = 0.10f * MathHelper.sin(w - 1.0f);   // края запаздывают по фазе
        this.wingL.pitch = 0.10f * MathHelper.sin(w - 1.0f);
        for (int i = 0; i < 4; i++) {
            float ph = w * 1.4f - i * 0.7f;
            this.tail[i].yaw = 0.22f * MathHelper.sin(ph);
            this.tail[i].pitch = 0.10f * MathHelper.sin(ph + 1.2f);
        }
        this.stalk.pitch = 0.35f + 0.08f * MathHelper.sin(w * 1.3f);
        this.body.pitch = MathHelper.clamp((float) -entity.getVelocity().y * 1.2f, -0.35f, 0.35f);
        this.body.pivotY = 18.0f + 0.6f * MathHelper.sin(w);       // лёгкое покачивание
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
