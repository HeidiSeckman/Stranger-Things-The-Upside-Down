package io.github.heidi.strangerthings.client.render;

import io.github.heidi.strangerthings.entity.DemobatAlphaBossEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class DemobatAlphaRenderer extends EntityRenderer<DemobatAlphaBossEntity> {
    private static final Identifier WHITE_TEX = Identifier.ofVanilla("textures/misc/white.png");

    public DemobatAlphaRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.shadowRadius = 1.6f;
    }

    @Override
    public Identifier getTexture(DemobatAlphaBossEntity entity) {
        return WHITE_TEX;
    }

    @Override
    public void render(DemobatAlphaBossEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, entity.prevBodyYaw, entity.bodyYaw);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - bodyYaw));

        float t = entity.age + tickDelta;
        float hover = MathHelper.sin(t * 0.18f) * 0.25f;
        float flap = MathHelper.sin(t * 0.42f) * 32.0f;

        matrices.translate(0.0f, 1.35f + hover, 0.0f);
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX));

        drawBox(matrices, vc, -0.45f, -0.35f, -0.9f, 0.9f, 0.7f, 1.8f, 38, 12, 18, light);
        drawBox(matrices, vc, -0.38f, -0.30f, -1.45f, 0.76f, 0.65f, 0.6f, 45, 14, 22, light);
        drawBox(matrices, vc, -0.24f, -0.18f, -1.52f, 0.48f, 0.40f, 0.12f, 210, 28, 42, LightmapTextureManager.MAX_LIGHT_COORDINATE);
        drawBox(matrices, vc, -0.22f, 0.28f, -1.72f, 0.44f, 0.28f, 0.35f, 125, 22, 32, light);
        drawBox(matrices, vc, -0.22f, -0.48f, -1.72f, 0.44f, 0.28f, 0.35f, 125, 22, 32, light);
        drawBox(matrices, vc, -0.58f, -0.20f, -1.72f, 0.26f, 0.44f, 0.35f, 125, 22, 32, light);
        drawBox(matrices, vc, 0.32f, -0.20f, -1.72f, 0.26f, 0.44f, 0.35f, 125, 22, 32, light);

        for (int side : new int[]{-1, 1}) {
            matrices.push();
            matrices.translate(side * 0.42f, 0.15f, -0.3f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * flap));
            drawBox(matrices, vc, side == 1 ? 0f : -1.8f, -0.05f, -0.45f, 1.8f, 0.10f, 1.35f, 52, 14, 24, light);
            drawBox(matrices, vc, side == 1 ? 0f : -1.8f, 0.02f, -0.52f, 1.8f, 0.14f, 0.14f, 95, 24, 34, light);
            drawBox(matrices, vc, side == 1 ? 1.7f : -1.85f, 0.02f, -0.75f, 0.15f, 0.15f, 0.30f, 185, 165, 155, light);

            matrices.translate(side * 1.8f, 0.0f, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (flap * 0.65f - 12.0f)));
            drawBox(matrices, vc, side == 1 ? 0f : -1.65f, -0.04f, -0.35f, 1.65f, 0.08f, 1.10f, 36, 10, 18, light);
            matrices.pop();
        }

        matrices.push();
        matrices.translate(0.0f, 0.0f, 0.9f);
        for (int seg = 0; seg < 6; seg++) {
            float whip = MathHelper.sin(t * 0.28f - seg * 0.55f) * 14.0f;
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(whip));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-4.0f));
            float w = 0.26f - seg * 0.03f;
            drawBox(matrices, vc, -w / 2f, -w / 2f, 0.0f, w, w, 0.55f, 48, 12, 20, light);
            if (seg >= 3) {
                drawBox(matrices, vc, -w * 1.2f, 0.0f, 0.2f, w * 2.4f, 0.08f, 0.16f, 150, 26, 38, light);
            }
            matrices.translate(0.0f, 0.0f, 0.52f);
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
