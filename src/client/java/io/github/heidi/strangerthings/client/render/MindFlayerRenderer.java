package io.github.heidi.strangerthings.client.render;

import io.github.heidi.strangerthings.entity.MindFlayerColossusEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class MindFlayerRenderer extends EntityRenderer<MindFlayerColossusEntity> {
    private static final Identifier WHITE_TEX = Identifier.ofVanilla("textures/misc/white.png");

    public MindFlayerRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.shadowRadius = 12.0f;
    }

    @Override
    public Identifier getTexture(MindFlayerColossusEntity entity) {
        return WHITE_TEX;
    }

    @Override
    public void render(MindFlayerColossusEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, entity.prevBodyYaw, entity.bodyYaw);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - bodyYaw));

        float t = entity.age + tickDelta;
        float sway = MathHelper.sin(t * 0.045f) * 2.2f;
        float breathe = MathHelper.sin(t * 0.09f) * 0.28f;
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX));

        matrices.push();
        float walkBob = Math.abs(MathHelper.sin(t * 0.14f)) * 0.55f;
        matrices.translate(0.0f, 21.5f - walkBob, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(sway));

        drawTapered(matrices, vc, -3.6f, -2.4f, -6.0f, 7.2f, 5.8f, 6.5f, 0.85f, 11, 5, 10, full);
        drawTapered(matrices, vc, -3.1f, -2.0f, 0.0f, 6.2f, 5.2f, 6.5f, 0.72f, 14, 6, 13, full);
        drawTapered(matrices, vc, -2.2f, -1.4f, 6.0f, 4.4f, 3.8f, 6.5f, 0.45f, 10, 4, 10, full);
        drawBox(matrices, vc, -2.1f, -1.3f, -4.8f, 4.2f, 3.6f, 9.0f, 88, 12, 22, full);

        for (int r = 0; r != 6; r++) {
            float rz = -4.8f + r * 2.1f;
            float rw = 3.9f - r * 0.25f;
            drawBox(matrices, vc, -rw, -2.2f, rz, 0.55f, 4.8f, 0.75f, 22, 9, 19, full);
            drawBox(matrices, vc, rw - 0.55f, -2.2f, rz, 0.55f, 4.8f, 0.75f, 22, 9, 19, full);
            float finH = 2.8f + (r % 2) * 1.6f;
            drawTapered(matrices, vc, -0.45f, 2.8f, rz, 0.9f, finH, 1.1f, 0.25f, 26, 9, 21, full);
        }

        matrices.push();
        matrices.translate(0.0f, 1.8f, -6.4f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(10.0f + MathHelper.sin(t * 0.06f) * 3.0f));
        drawTapered(matrices, vc, -2.3f, -1.8f, -3.8f, 4.6f, 5.2f, 4.4f, 0.76f, 12, 5, 11, full);
        drawBox(matrices, vc, -2.55f, 0.2f, -3.95f, 5.1f, 0.65f, 1.4f, 20, 8, 17, full);

        for (int side : new int[]{-1, 1}) {
            matrices.push();
            matrices.translate(side * 1.15f, 0.65f, -3.92f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -14.0f));
            drawBox(matrices, vc, -0.78f, -0.42f, -0.10f, 1.56f, 0.84f, 0.25f, 4, 1, 4, full);
            drawBox(matrices, vc, -0.66f, -0.32f, -0.16f, 1.32f, 0.64f, 0.16f, 185, 18, 32, full);
            drawBox(matrices, vc, -0.42f, -0.24f, -0.20f, 0.84f, 0.48f, 0.12f, 255, 85, 30, full);
            drawBox(matrices, vc, -0.10f, -0.26f, -0.23f, 0.20f, 0.52f, 0.10f, 8, 2, 5, full);
            drawBox(matrices, vc, side * 0.14f, 0.08f, -0.25f, 0.12f, 0.12f, 0.08f, 255, 235, 220, full);
            matrices.pop();
        }

        drawBox(matrices, vc, -1.35f, -1.65f, -3.88f, 2.7f, 1.25f, 1.2f, 65, 8, 16, full);
        for (int f = -2; f != 3; f++) {
            float fx = f * 0.52f;
            drawTapered(matrices, vc, fx - 0.10f, -0.85f, -3.94f, 0.20f, 0.48f, 0.20f, 0.15f, 210, 185, 175, full);
            drawTapered(matrices, vc, fx - 0.10f, -1.62f, -3.94f, 0.20f, 0.44f, 0.20f, 0.15f, 210, 185, 175, full);
        }

        float[] crownZ = {-64f, -44f, -24f, -8f, 8f, 24f, 44f, 64f};
        for (int c = 0; c != 8; c++) {
            matrices.push();
            matrices.translate(0.0f, 3.0f, -1.6f);
            float wave = MathHelper.sin(t * 0.09f + c * 0.9f) * 6.0f;
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(crownZ[c] + wave));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-18.0f));
            drawTapered(matrices, vc, -0.48f, 0.0f, -0.48f, 0.96f, 6.8f, 0.96f, 0.65f, 14, 5, 13, full);
            matrices.translate(0.0f, 6.6f, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-24.0f + wave * 0.6f));
            drawTapered(matrices, vc, -0.32f, 0.0f, -0.32f, 0.64f, 6.2f, 0.64f, 0.20f, 28, 8, 22, full);
            matrices.pop();
        }
        matrices.pop();

        for (int side : new int[]{-1, 1}) {
            for (int w = 0; w != 4; w++) {
                matrices.push();
                matrices.translate(side * 3.1f, -0.6f + (w % 2) * 1.4f, -3.0f + w * 2.6f);
                float whip = MathHelper.sin(t * 0.11f + w * 1.4f + side) * 14.0f;
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (65.0f + whip)));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (-25.0f + whip)));
                drawTapered(matrices, vc, -0.35f, 0.0f, -0.35f, 0.70f, 7.5f, 0.70f, 0.18f, 20, 6, 17, full);
                matrices.pop();
            }
        }

        float[] zHooks = {-4.5f, 0.4f, 5.2f};
        float[] splayAngles = {-28.0f, 0.0f, 28.0f};
        for (int side : new int[]{-1, 1}) {
            for (int i = 0; i != 3; i++) {
                float phase = t * 0.14f + i * 2.09f + (side == 1 ? 3.14f : 0.0f);
                float stride = MathHelper.sin(phase) * 18.0f;
                float lift = Math.max(0.0f, MathHelper.cos(phase)) * 14.0f;
                matrices.push();
                matrices.translate(side * 3.1f, 0.8f, zHooks[i]);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * splayAngles[i] + stride));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (38.0f + lift)));
                drawTapered(matrices, vc, -0.95f, 0.0f, -0.95f, 1.9f, 13.0f, 1.9f, 0.72f, 12, 5, 11, full);
                matrices.translate(0.0f, 12.7f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (-108.0f - lift * 0.7f)));
                drawTapered(matrices, vc, -0.68f, 0.0f, -0.68f, 1.36f, 17.5f, 1.36f, 0.58f, 15, 6, 14, full);
                matrices.translate(0.0f, 17.2f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -24.0f));
                drawTapered(matrices, vc, -0.40f, 0.0f, -0.40f, 0.80f, 17.5f, 0.80f, 0.12f, 24, 7, 19, full);
                matrices.pop();
            }
        }

        matrices.pop();
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private void drawTapered(MatrixStack matrices, VertexConsumer vc, float x, float y, float z,
                             float w, float h, float d, float topScale, int r, int g, int b, int light) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        float x2 = x + w, y2 = y + h, z2 = z + d;
        float cx = x + w * 0.5f, cz = z + d * 0.5f;
        float tw = w * topScale * 0.5f, td = d * topScale * 0.5f;
        float tx1 = cx - tw, tx2 = cx + tw, tz1 = cz - td, tz2 = cz + td;

        quad(vc, m, x, y, z2, x2, y, z2, tx2, y2, tz2, tx1, y2, tz2, r, g, b, light);
        quad(vc, m, x2, y, z, x, y, z, tx1, y2, tz1, tx2, y2, tz1, r, g, b, light);
        quad(vc, m, x, y, z, x, y, z2, tx1, y2, tz2, tx1, y2, tz1, r, g, b, light);
        quad(vc, m, x2, y, z2, x2, y, z, tx2, y2, tz1, tx2, y2, tz2, r, g, b, light);
        quad(vc, m, tx1, y2, tz2, tx2, y2, tz2, tx2, y2, tz1, tx1, y2, tz1, r, g, b, light);
        quad(vc, m, x, y, z, x2, y, z, x2, y, z2, x, y, z2, r, g, b, light);
    }

    private void drawBox(MatrixStack matrices, VertexConsumer vc, float x, float y, float z,
                         float w, float h, float d, int r, int g, int b, int light) {
        drawTapered(matrices, vc, x, y, z, w, h, d, 1.0f, r, g, b, light);
    }

    private void quad(VertexConsumer vc, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2,
                      float x3, float y3, float z3, float x4, float y4, float z4, int r, int g, int b, int light) {
        vc.vertex(m, x1, y1, z1).color(r, g, b, 255).texture(0f, 0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 1f, 0f);
        vc.vertex(m, x2, y2, z2).color(r, g, b, 255).texture(1f, 0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 1f, 0f);
        vc.vertex(m, x3, y3, z3).color(r, g, b, 255).texture(1f, 1f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 1f, 0f);
        vc.vertex(m, x4, y4, z4).color(r, g, b, 255).texture(0f, 1f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 1f, 0f);
    }
}
