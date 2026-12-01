package com.example.learningbook.client.render;

import com.example.learningbook.LearningBookMod;
import com.example.learningbook.entity.AstralJellyfishEntity;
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

/**
 * Модель астральной медузы. UV регионов совпадают с tools/gen_jellyfish_texture.py.
 * Анимации: пульсация купола, волна по щупальцам (3 звена, сдвиг фазы), покачивание.
 */
public class AstralJellyfishModel extends EntityModel<AstralJellyfishEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(LearningBookMod.id("astral_jellyfish"), "main");

    private static final float[][] TENTACLE_POS = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};

    private final ModelPart root;
    private final ModelPart bell;
    private final ModelPart[][] tentacles = new ModelPart[4][3];

    public AstralJellyfishModel(ModelPart root) {
        this.root = root;
        this.bell = root.getChild("bell");
        for (int i = 0; i < 4; i++) {
            ModelPart seg = root.getChild("t" + i);
            for (int j = 0; j < 3; j++) {
                this.tentacles[i][j] = seg;
                if (j < 2) {
                    seg = seg.getChild("s" + (j + 1));
                }
            }
        }
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData rootData = data.getRoot();

        rootData.addChild("bell", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-6.0f, -4.0f, -6.0f, 12.0f, 4.0f, 12.0f)
            .uv(0, 16).cuboid(-5.0f, -8.0f, -5.0f, 10.0f, 4.0f, 10.0f)
            .uv(0, 30).cuboid(-3.0f, -10.0f, -3.0f, 6.0f, 2.0f, 6.0f)
            .uv(0, 38).cuboid(-2.0f, -7.0f, -2.0f, 4.0f, 4.0f, 4.0f),
            ModelTransform.pivot(0.0f, 12.0f, 0.0f));

        // 4 коротких ротовых лопасти (на корне — не шевелятся отдельно, колышутся вместе с куполом).
        ModelPartBuilder arms = ModelPartBuilder.create();
        for (float[] p : new float[][]{{-3, -3}, {1, -3}, {-3, 1}, {1, 1}}) {
            arms.uv(0, 46).cuboid(p[0], 0.0f, p[1], 2.0f, 5.0f, 2.0f);
        }
        rootData.addChild("arms", arms, ModelTransform.pivot(0.0f, 12.0f, 0.0f));

        // 4 щупальца по 3 звена.
        for (int i = 0; i < 4; i++) {
            ModelPartBuilder seg = ModelPartBuilder.create().uv(16, 46).cuboid(-0.5f, 0.0f, -0.5f, 1.0f, 4.0f, 1.0f);
            ModelPartData t = rootData.addChild("t" + i, seg, ModelTransform.pivot(TENTACLE_POS[i][0], 12.0f, TENTACLE_POS[i][1]));
            ModelPartData s1 = t.addChild("s1", seg, ModelTransform.pivot(0.0f, 4.0f, 0.0f));
            s1.addChild("s2", seg, ModelTransform.pivot(0.0f, 4.0f, 0.0f));
        }
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(AstralJellyfishEntity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
        float pulse = (float) Math.sin(age * 0.3f);
        this.bell.xScale = 1.0f + 0.07f * pulse;
        this.bell.zScale = 1.0f + 0.07f * pulse;
        this.bell.yScale = 1.0f - 0.10f * pulse;
        this.root.pivotY = (float) Math.sin(age * 0.08f) * 1.0f;      // покачивание вверх-вниз
        this.root.pitch = Math.min(limbDistance, 1.0f) * 0.25f;        // наклон по ходу движения
        for (int i = 0; i < 4; i++) {
            float phase = i * 1.3f;
            for (int j = 0; j < 3; j++) {
                float w = age * 0.22f - j * 0.8f + phase;
                this.tentacles[i][j].pitch = (float) Math.sin(w) * (0.18f + 0.08f * j) - 0.1f * pulse;
                this.tentacles[i][j].roll = (float) Math.cos(w * 0.8f) * (0.14f + 0.06f * j);
            }
        }
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
