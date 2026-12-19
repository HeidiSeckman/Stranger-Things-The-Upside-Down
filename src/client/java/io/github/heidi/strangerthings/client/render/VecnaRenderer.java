package io.github.heidi.strangerthings.client.render;

import io.github.heidi.strangerthings.entity.VecnaBossEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class VecnaRenderer extends EntityRenderer<VecnaBossEntity> {
    private static final Identifier WHITE_TEX = Identifier.ofVanilla("textures/misc/white.png");

    public VecnaRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.65f;
    }

    @Override public Identifier getTexture(VecnaBossEntity entity) { return WHITE_TEX; }

    @Override
    public void render(VecnaBossEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, entity.prevBodyYaw, entity.bodyYaw);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - bodyYaw));
        float t = entity.age + tickDelta;
        float walk = MathHelper.sin(entity.limbAnimator.getPos(tickDelta) * 0.6f) * entity.limbAnimator.getSpeed(tickDelta);
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;

        // Gaunt Vine-Wrapped Legs (Normal Human-Boss Scale ~2.3 blocks)
        for (int side : new int[]{-1, 1}) {
            matrices.push();
            matrices.translate(side * 0.16f, 1.05f, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((side == -1 ? walk : -walk) * 24.0f));
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.08f, -1.05f, -0.08f, 0.16f, 1.05f, 0.16f, 68, 42, 48, light);
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX)), -0.09f, -0.85f, -0.09f, 0.18f, 0.65f, 0.18f, 145, 22, 34, full);
            matrices.pop();
        }

        // Exposed Ribcage, Sinew Torso & Back Tentacles
        drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.22f, 1.05f, -0.12f, 0.44f, 0.78f, 0.24f, 78, 46, 54, light);
        for (int r = 0; r < 5; r++) {
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.25f, 1.18f + r * 0.11f, -0.14f, 0.50f, 0.04f, 0.28f, 112, 66, 74, light);
        }
        // Writhing Mind-Flayer Vine Tendrils on Shoulders & Back
        for (int v = -2; v <= 2; v++) {
            matrices.push();
            matrices.translate(v * 0.10f, 1.75f, 0.12f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(28.0f + MathHelper.sin(t * 0.18f + v) * 14.0f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(v * 16.0f));
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.03f, 0.0f, -0.03f, 0.06f, 0.68f, 0.06f, 52, 24, 32, light);
            matrices.pop();
        }

        // Right Arm + Iconic Oversized Clawed Left Psychic Hand
        for (int side : new int[]{-1, 1}) {
            matrices.push();
            matrices.translate(side * 0.30f, 1.74f, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(side == 1 ? -35.0f + MathHelper.sin(t * 0.15f) * 10.0f : walk * 22.0f));
            float w = (side == 1) ? 0.14f : 0.11f;
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -w * 0.5f, -0.78f, -w * 0.5f, w, 0.78f, w, 74, 42, 50, light);
            if (side == 1) {
                for (int f = -2; f <= 1; f++) {
                    drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX)), f * 0.035f, -0.98f, -0.04f, 0.022f, 0.22f, 0.03f, 195, 32, 46, full);
                }
            }
            matrices.pop();
        }

        // Sculpted Cranium, Sunken Nose & Piercing White-Blue Psychic Eyes
        drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.17f, 1.84f, -0.17f, 0.34f, 0.38f, 0.34f, 88, 54, 62, light);
        drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX)), -0.11f, 2.02f, -0.18f, 0.07f, 0.04f, 0.03f, 210, 235, 255, full);
        drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX)), 0.04f, 2.02f, -0.18f, 0.07f, 0.04f, 0.03f, 210, 235, 255, full);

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
