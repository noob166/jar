package com.bloxfruits.client;

import com.bloxfruits.FruitType;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.EntityModelLoader;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class FormsFeature extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(new Identifier("bloxfruits", "forms"), "main");
    private static final Identifier K_TEX = new Identifier("bloxfruits", "textures/entity/forms/kitsune.png");
    private static final Identifier K_GLOW = new Identifier("bloxfruits", "textures/entity/forms/kitsune_glow.png");
    private static final Identifier D_TEX = new Identifier("bloxfruits", "textures/entity/forms/dragon.png");
    private static final Identifier D_GLOW = new Identifier("bloxfruits", "textures/entity/forms/dragon_glow.png");

    private final ModelPart root;

    public FormsFeature(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> ctx, EntityModelLoader loader) {
        super(ctx);
        this.root = loader.getModelPart(LAYER);
    }

    public static TexturedModelData createModelData() {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot();

        // ---- Kitsune: 9 tails (3 segments each) + ears ----
        for (int i = 0; i < 9; i++) {
            ModelPartData t = r.addChild("tail" + i,
                    ModelPartBuilder.create().uv(0, 0).cuboid(-2f, -2f, 0f, 4f, 4f, 6f), ModelTransform.pivot(0f, 10f, 2f));
            ModelPartData s1 = t.addChild("s1",
                    ModelPartBuilder.create().uv(0, 16).cuboid(-2.5f, -2.5f, 0f, 5f, 5f, 6f), ModelTransform.pivot(0f, 0f, 6f));
            ModelPartData s2 = s1.addChild("s2",
                    ModelPartBuilder.create().uv(0, 32).cuboid(-2f, -2f, 0f, 4f, 4f, 6f), ModelTransform.pivot(0f, 0f, 6f));
            s2.addChild("s3",
                    ModelPartBuilder.create().uv(0, 48).cuboid(-1.5f, -1.5f, 0f, 3f, 3f, 5f), ModelTransform.pivot(0f, 0f, 6f));
        }
        r.addChild("ear_l", ModelPartBuilder.create().uv(40, 0).cuboid(-1.5f, -4f, -0.5f, 3f, 4f, 1f), ModelTransform.of(2.6f, -8f, 0f, 0f, 0f, 0.2f));
        r.addChild("ear_r", ModelPartBuilder.create().uv(40, 0).cuboid(-1.5f, -4f, -0.5f, 3f, 4f, 1f), ModelTransform.of(-2.6f, -8f, 0f, 0f, 0f, -0.2f));

        // ---- Dragon: wings, tail, horns ----
        ModelPartData wl = r.addChild("wing_l", ModelPartBuilder.create().uv(0, 0).cuboid(0f, -1f, -1f, 12f, 2f, 2f), ModelTransform.pivot(2.5f, 1.5f, 2.5f));
        wl.addChild("mem", ModelPartBuilder.create().uv(0, 8).cuboid(1f, 0f, 0f, 16f, 0.6f, 14f), ModelTransform.NONE);
        ModelPartData wr = r.addChild("wing_r", ModelPartBuilder.create().uv(0, 0).cuboid(-12f, -1f, -1f, 12f, 2f, 2f), ModelTransform.pivot(-2.5f, 1.5f, 2.5f));
        wr.addChild("mem", ModelPartBuilder.create().uv(0, 8).cuboid(-17f, 0f, 0f, 16f, 0.6f, 14f), ModelTransform.NONE);

        ModelPartData d0 = r.addChild("d0", ModelPartBuilder.create().uv(0, 24).cuboid(-2.5f, -2.5f, 0f, 5f, 5f, 6f), ModelTransform.pivot(0f, 10f, 2f));
        ModelPartData d1 = d0.addChild("d1", ModelPartBuilder.create().uv(0, 36).cuboid(-2f, -2f, 0f, 4f, 4f, 6f), ModelTransform.pivot(0f, 0f, 6f));
        ModelPartData d2 = d1.addChild("d2", ModelPartBuilder.create().uv(0, 47).cuboid(-1.5f, -1.5f, 0f, 3f, 3f, 6f), ModelTransform.pivot(0f, 0f, 6f));
        d2.addChild("d3", ModelPartBuilder.create().uv(0, 56).cuboid(-1f, -1f, 0f, 2f, 2f, 6f), ModelTransform.pivot(0f, 0f, 6f));

        r.addChild("horn_l", ModelPartBuilder.create().uv(40, 36).cuboid(-0.5f, -5f, -0.5f, 1f, 5f, 1f), ModelTransform.of(2.2f, -8f, -1.5f, -0.5f, 0f, 0.25f));
        r.addChild("horn_r", ModelPartBuilder.create().uv(40, 36).cuboid(-0.5f, -5f, -0.5f, 1f, 5f, 1f), ModelTransform.of(-2.2f, -8f, -1.5f, -0.5f, 0f, -0.25f));
        return TexturedModelData.of(md, 64, 64);
    }

    private void draw(ModelPart part, MatrixStack m, VertexConsumer base, VertexConsumer glow, int light) {
        part.render(m, base, light, OverlayTexture.DEFAULT_UV);
        part.render(m, glow, 0xF000F0, OverlayTexture.DEFAULT_UV);
    }

    @Override
    public void render(MatrixStack m, VertexConsumerProvider vcp, int light, AbstractClientPlayerEntity pl,
                       float limbAngle, float limbDistance, float tickDelta, float anim, float headYaw, float headPitch) {
        UUID id = pl.getUuid();
        if (!ClientState.TF.contains(id) || pl.isInvisible()) return;
        FruitType f = ClientState.fruit(id);
        PlayerEntityModel<AbstractClientPlayerEntity> model = getContextModel();

        if (f == FruitType.KITSUNE) {
            VertexConsumer base = vcp.getBuffer(RenderLayer.getEntityTranslucent(K_TEX));
            VertexConsumer glow = vcp.getBuffer(RenderLayer.getEyes(K_GLOW));
            m.push();
            model.body.rotate(m);
            for (int i = 0; i < 9; i++) {
                ModelPart t = root.getChild("tail" + i);
                float k = i - 4;
                t.yaw = k * 0.26f + MathHelper.sin(anim * 0.07f + i * 0.8f) * 0.06f;
                t.pitch = 0.45f + (4 - Math.abs(k)) * 0.05f + MathHelper.sin(anim * 0.09f + i) * 0.04f;
                ModelPart s1 = t.getChild("s1");
                s1.pitch = 0.28f + MathHelper.sin(anim * 0.1f + i * 0.6f + 0.8f) * 0.1f;
                s1.yaw = MathHelper.sin(anim * 0.08f + i) * 0.12f;
                ModelPart s2 = s1.getChild("s2");
                s2.pitch = 0.22f + MathHelper.sin(anim * 0.1f + i * 0.6f + 1.6f) * 0.12f;
                s2.yaw = MathHelper.sin(anim * 0.08f + i + 1f) * 0.14f;
                ModelPart s3 = s2.getChild("s3");
                s3.pitch = 0.2f + MathHelper.sin(anim * 0.1f + i * 0.6f + 2.4f) * 0.14f;
                s3.yaw = MathHelper.sin(anim * 0.08f + i + 2f) * 0.16f;
                draw(t, m, base, glow, light);
            }
            m.pop();
            m.push();
            model.head.rotate(m);
            draw(root.getChild("ear_l"), m, base, glow, light);
            draw(root.getChild("ear_r"), m, base, glow, light);
            m.pop();
        } else if (f == FruitType.DRAGON) {
            VertexConsumer base = vcp.getBuffer(RenderLayer.getEntityTranslucent(D_TEX));
            VertexConsumer glow = vcp.getBuffer(RenderLayer.getEyes(D_GLOW));
            m.push();
            model.body.rotate(m);
            float flap = MathHelper.sin(anim * 0.18f) * 0.25f;
            ModelPart wl = root.getChild("wing_l");
            ModelPart wr = root.getChild("wing_r");
            wl.roll = -0.5f + flap; wl.yaw = -0.55f;
            wr.roll = 0.5f - flap; wr.yaw = 0.55f;
            draw(wl, m, base, glow, light);
            draw(wr, m, base, glow, light);
            ModelPart d0 = root.getChild("d0");
            d0.pitch = -0.1f; d0.yaw = MathHelper.sin(anim * 0.08f) * 0.2f;
            ModelPart d1 = d0.getChild("d1");
            d1.pitch = 0.05f; d1.yaw = MathHelper.sin(anim * 0.08f + 1f) * 0.2f;
            ModelPart d2 = d1.getChild("d2");
            d2.pitch = 0.08f; d2.yaw = MathHelper.sin(anim * 0.08f + 2f) * 0.2f;
            ModelPart d3 = d2.getChild("d3");
            d3.pitch = 0.1f; d3.yaw = MathHelper.sin(anim * 0.08f + 3f) * 0.2f;
            draw(d0, m, base, glow, light);
            m.pop();
            m.push();
            model.head.rotate(m);
            draw(root.getChild("horn_l"), m, base, glow, light);
            draw(root.getChild("horn_r"), m, base, glow, light);
            m.pop();
        }
    }
}
