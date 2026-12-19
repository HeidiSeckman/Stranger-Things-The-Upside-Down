package io.github.heidi.strangerthings.client.render;

import io.github.heidi.strangerthings.entity.MeatFlayerBossEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class MeatFlayerRenderer extends EntityRenderer<MeatFlayerBossEntity> {
    private static final Identifier WHITE_TEX = Identifier.ofVanilla("textures/misc/white.png");

    public MeatFlayerRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.shadowRadius = 1.1f;
    }

    @Override public Identifier getTexture(MeatFlayerBossEntity entity) { return WHITE_TEX; }

    @Override
    public void render(MeatFlayerBossEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, entity.prevBodyYaw, entity.bodyYaw);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - bodyYaw));
        float t = entity.age + tickDelta;
        float walk = MathHelper.sin(entity.limbAnimator.getPos(tickDelta) * 0.8f) * entity.limbAnimator.getSpeed(tickDelta);
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;

        // Sinewy Crimson-Flesh Thorax & Horned Skull (~2.4 blocks tall, normal boss scale)
        drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.55f, 0.95f, -0.75f, 1.10f, 0.72f, 1.50f, 118, 22, 32, light);
        drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.40f, 1.48f, -0.55f, 0.80f, 0.36f, 1.10f, 88, 16, 26, light);
        // Glowing Maw & Fang Mandibles
        drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX)), -0.34f, 1.05f, -0.84f, 0.68f, 0.42f, 0.14f, 245, 42, 52, full);
        for (int f = -2; f <= 2; f++) {
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX)), f * 0.13f - 0.02f, 1.32f, -0.88f, 0.04f, 0.14f, 0.05f, 250, 235, 225, full);
        }

        // 6 Jointed Arachnid Flesh-Limbs
        float[] zOff = {-0.52f, 0.0f, 0.52f};
        for (int side : new int[]{-1, 1}) {
            for (int i = 0; i < 3; i++) {
                float swing = ((i % 2 == 0 ? walk : -walk) * 24.0f) + MathHelper.sin(t * 0.2f + i) * 5.0f;
                matrices.push();
                matrices.translate(side * 0.50f, 1.25f, zOff[i]);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -38.0f));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(swing));
                drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.09f, -0.75f, -0.09f, 0.18f, 0.78f, 0.18f, 96, 18, 28, light);
                matrices.translate(0.0f, -0.72f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 44.0f));
                drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.07f, -0.85f, -0.07f, 0.14f, 0.88f, 0.14f, 72, 14, 22, light);
                matrices.pop();
            }
        }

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
