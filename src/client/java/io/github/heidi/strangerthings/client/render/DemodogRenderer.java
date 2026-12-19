package io.github.heidi.strangerthings.client.render;

import io.github.heidi.strangerthings.entity.DemodogEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class DemodogRenderer extends EntityRenderer<DemodogEntity> {
    private static final Identifier WHITE_TEX = Identifier.ofVanilla("textures/misc/white.png");

    public DemodogRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.5f;
    }

    @Override
    public Identifier getTexture(DemodogEntity entity) {
        return WHITE_TEX;
    }

    @Override
    public void render(DemodogEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, entity.prevBodyYaw, entity.bodyYaw);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - bodyYaw));
        
        int full = LightmapTextureManager.MAX_LIGHT_COORDINATE;

        float t = entity.age + tickDelta;
        float walk = MathHelper.sin(entity.limbAnimator.getPos(tickDelta) * 0.8f) * entity.limbAnimator.getSpeed(tickDelta);

        // Muscular Hound Torso, Spine Ridges & Whip Tail
        drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.22f, 0.34f, -0.46f, 0.44f, 0.38f, 0.92f, 84, 72, 82, light);
        drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.18f, 0.72f, -0.36f, 0.36f, 0.08f, 0.72f, 105, 88, 102, light);
        matrices.push();
        matrices.translate(0.0f, 0.56f, 0.46f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.sin(t * 0.25f) * 18.0f));
        drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.05f, -0.05f, 0.0f, 0.10f, 0.10f, 0.52f, 72, 62, 70, light);
        matrices.pop();

        // 4 Stalking Hound Legs
        float[][] legPos = {{-0.20f, -0.32f}, {0.20f, -0.32f}, {-0.20f, 0.32f}, {0.20f, 0.32f}};
        for (int i = 0; i < 4; i++) {
            float swing = ((i == 0 || i == 3) ? walk : -walk) * 32.0f;
            matrices.push();
            matrices.translate(legPos[i][0], 0.38f, legPos[i][1]);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(swing));
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.065f, -0.38f, -0.065f, 0.13f, 0.40f, 0.13f, 70, 60, 68, light);
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.07f, -0.38f, -0.13f, 0.14f, 0.06f, 0.18f, 46, 38, 46, light);
            matrices.pop();
        }

        // 5 Blooming Petal Jaws on Head
        matrices.translate(0.0f, 0.52f, -0.48f);
        drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX)), -0.11f, -0.11f, -0.10f, 0.22f, 0.22f, 0.10f, 225, 32, 46, full);
        float flare = 34.0f + 22.0f * MathHelper.sin(t * 0.3f);
        for (int p = 0; p < 5; p++) {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(p * 72.0f));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-flare));
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE_TEX)), -0.09f, 0.0f, 0.0f, 0.18f, 0.34f, 0.06f, 88, 74, 86, light);
            drawBox(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX)), -0.07f, 0.02f, -0.03f, 0.14f, 0.30f, 0.03f, 195, 28, 42, full);
            matrices.pop();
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
