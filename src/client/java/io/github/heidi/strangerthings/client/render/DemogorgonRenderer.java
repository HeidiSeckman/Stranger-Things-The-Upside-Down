package io.github.heidi.strangerthings.client.render;

import io.github.heidi.strangerthings.entity.DemogorgonBossEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class DemogorgonRenderer extends EntityRenderer<DemogorgonBossEntity> {
    private static final Identifier WHITE_TEX = Identifier.ofVanilla("textures/misc/white.png");

    public DemogorgonRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.75f;
    }

    @Override
    public Identifier getTexture(DemogorgonBossEntity entity) {
        return WHITE_TEX;
    }

    @Override
    public void render(DemogorgonBossEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, entity.prevBodyYaw, entity.bodyYaw);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - bodyYaw));
        
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;

        float t = entity.age + tickDelta;
        float speed = entity.limbAnimator.getSpeed(tickDelta);
        float walk = MathHelper.sin(entity.limbAnimator.getPos(tickDelta) * 0.65f) * speed;
        float crouch = 0.08f * MathHelper.sin(t * 0.14f);

        // Digitigrade Predator Legs + Taloned Feet
        for (int side : new int[]{-1, 1}) {
            float legSwing = (side == -1 ? walk : -walk) * 28.0f;
            matrices.push();
            matrices.translate(side * 0.19f, 1.25f - crouch, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(legSwing - 14.0f));
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.09f, -0.58f, -0.10f, 0.18f, 0.60f, 0.22f, 82, 74, 88, light);
            matrices.translate(0.0f, -0.56f, 0.04f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(26.0f - legSwing * 0.6f));
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.07f, -0.66f, -0.08f, 0.14f, 0.68f, 0.16f, 70, 63, 76, light);
            for (int c = -1; c <= 1; c++) {
                drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), c * 0.045f - 0.015f, -0.68f, -0.22f, 0.03f, 0.05f, 0.16f, 42, 34, 46, light);
            }
            matrices.pop();
        }

        // Sculpted Torso, Ribcage Ridges & Spine
        matrices.push();
        matrices.translate(0.0f, 1.22f - crouch, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(10.0f));
        drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.26f, 0.0f, -0.15f, 0.52f, 0.96f, 0.30f, 94, 84, 98, light);
        for (int r = 0; r < 4; r++) {
            float ry = 0.22f + r * 0.17f;
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.29f, ry, -0.18f, 0.58f, 0.07f, 0.35f, 114, 102, 118, light);
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.05f, ry, 0.14f, 0.10f, 0.09f, 0.09f, 66, 58, 70, light);
        }

        // Elongated Predator Arms + 3 Razor Claws
        for (int side : new int[]{-1, 1}) {
            float armSwing = (side == 1 ? walk : -walk) * 32.0f;
            matrices.push();
            matrices.translate(side * 0.34f, 0.86f, -0.02f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 12.0f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(armSwing - 18.0f));
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.07f, -0.54f, -0.07f, 0.14f, 0.56f, 0.14f, 86, 76, 90, light);
            matrices.translate(0.0f, -0.52f, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-24.0f));
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.06f, -0.58f, -0.06f, 0.12f, 0.60f, 0.12f, 76, 68, 80, light);
            for (int f = -1; f <= 1; f++) {
                drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), f * 0.035f - 0.01f, -0.74f, -0.04f, 0.02f, 0.18f, 0.03f, 35, 28, 38, light);
            }
            matrices.pop();
        }

        // Glowing Crimson Gullet + 5 Blooming Petal Jaws with White Teeth
        matrices.translate(0.0f, 1.06f, -0.10f);
        drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX)), -0.13f, -0.13f, -0.14f, 0.26f, 0.26f, 0.12f, 225, 30, 45, full);
        float flare = 36.0f + 24.0f * MathHelper.sin(t * 0.24f);
        for (int p = 0; p < 5; p++) {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(p * 72.0f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-flare));
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.11f, 0.0f, 0.0f, 0.22f, 0.46f, 0.08f, 92, 78, 92, light);
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX)), -0.09f, 0.02f, -0.03f, 0.18f, 0.42f, 0.03f, 195, 28, 42, full);
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX)), -0.06f, 0.10f, -0.05f, 0.03f, 0.26f, 0.02f, 250, 240, 240, full);
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX)), 0.03f, 0.10f, -0.05f, 0.03f, 0.26f, 0.02f, 250, 240, 240, full);
            matrices.pop();
        }
        matrices.pop();

        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private void drawBox(MatrixStack matrices, VertexConsumer vc, float x, float y, float z,
                         float w, float h, float d, int r, int g, int b, int light) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        float x2 = x + w, y2 = y + h, z2 = z + d;
        quad(vc, m, x, y, z2, x2, y, z2, x2, y2, z2, x, y2, z2, r, g, b, light);
        quad(vc, m, x2, y, z, x, y, z, x, y2, z, x2, y2, z, r, g, b, light);
        quad(vc, m, x, y, z, x, y, z2, x, y2, z2, x, y2, z, r, g, b, light);
        quad(vc, m, x2, y, z2, x2, y, z, x2, y2, z, x2, y2, z2, r, g, b, light);
        quad(vc, m, x, y2, z2, x2, y2, z2, x2, y2, z, x, y2, z, r, g, b, light);
        quad(vc, m, x, y, z, x2, y, z, x2, y, z2, x, y, z2, r, g, b, light);
    }

    private void quad(VertexConsumer vc, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2,
                      float x3, float y3, float z3, float x4, float y4, float z4, int r, int g, int b, int light) {
        vc.vertex(m, x1, y1, z1).color(r, g, b, 255).texture(0f, 0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 1f, 0f);
        vc.vertex(m, x2, y2, z2).color(r, g, b, 255).texture(1f, 0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 1f, 0f);
        vc.vertex(m, x3, y3, z3).color(r, g, b, 255).texture(1f, 1f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 1f, 0f);
        vc.vertex(m, x4, y4, z4).color(r, g, b, 255).texture(0f, 1f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 1f, 0f);
    }
}
