package io.github.heidi.strangerthings.client.render;

import io.github.heidi.strangerthings.entity.RiftPortalEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import java.util.Random;

public class RiftPortalRenderer extends EntityRenderer<RiftPortalEntity> {
    private static final Identifier WHITE_TEX = Identifier.ofVanilla("textures/misc/white.png");

    public RiftPortalRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public Identifier getTexture(RiftPortalEntity entity) {
        return WHITE_TEX;
    }

    @Override
    public void render(RiftPortalEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.translate(0.0, entity.getHeight() * 0.5, 0.0);
        matrices.multiply(this.dispatcher.getRotation());
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f));
        matrices.scale(0.88f, 1.38f, 1.0f);

        float time = entity.age + tickDelta;
        VertexConsumer quadVc = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX));
        renderRingDisc(matrices, quadVc, 0.0f, 0.52f, 24, 8, 4, 12, 245, 0.0f);

        int[][] colors = {
            {254, 202, 202, 235}, {248, 113, 113, 215}, {239, 68, 68, 205},
            {185, 28, 28, 195}, {239, 68, 68, 175}, {248, 113, 113, 150}, {185, 28, 28, 125}
        };
        for (int i = 0; i < 7; i++) {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(time * ((i % 2 == 0) ? 1.3f : -1.7f) * 4.5f + i * 25.0f));
            float innerR = (0.48f + i * 0.16f) * (1.0f + 0.045f * MathHelper.sin(time * 0.18f + i));
            renderRingDisc(matrices, quadVc, innerR, innerR + 0.13f, 28, colors[i][0], colors[i][1], colors[i][2], colors[i][3], 0.005f * (i + 1));
            matrices.pop();
        }

        VertexConsumer lineVc = vertexConsumers.getBuffer(RenderLayer.getLines());
        Matrix4f mat = matrices.peek().getPositionMatrix();
        Random rand = new Random((entity.age / 3) * 9973L + entity.getId());
        for (int b = 0; b < 5; b++) {
            float angle = rand.nextFloat() * MathHelper.TAU;
            float reach = 1.35f + rand.nextFloat() * 0.85f;
            emitBolt(lineVc, mat, 0f, 0f, MathHelper.cos(angle) * reach, MathHelper.sin(angle) * reach, 0.55f, rand);
        }
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private void renderRingDisc(MatrixStack matrices, VertexConsumer vc, float innerR, float outerR,
                              int segs, int r, int g, int b, int a, float z) {
        Matrix4f mat = matrices.peek().getPositionMatrix();
        for (int s = 0; s < segs; s++) {
            float a0 = (float) s / segs * MathHelper.TAU, a1 = (float) (s + 1) / segs * MathHelper.TAU;
            float w0 = 1.0f + 0.07f * MathHelper.sin(a0 * 3.0f), w1 = 1.0f + 0.07f * MathHelper.sin(a1 * 3.0f);
            vc.vertex(mat, MathHelper.cos(a0) * innerR * w0, MathHelper.sin(a0) * innerR * w0, z).color(r, g, b, a).texture(0f, 0f).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0f, 0f, 1f);
            vc.vertex(mat, MathHelper.cos(a0) * outerR * w0, MathHelper.sin(a0) * outerR * w0, z).color(r, g, b, a).texture(1f, 0f).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0f, 0f, 1f);
            vc.vertex(mat, MathHelper.cos(a1) * outerR * w1, MathHelper.sin(a1) * outerR * w1, z).color(r, g, b, a).texture(1f, 1f).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0f, 0f, 1f);
            vc.vertex(mat, MathHelper.cos(a1) * innerR * w1, MathHelper.sin(a1) * innerR * w1, z).color(r, g, b, a).texture(0f, 1f).overlay(OverlayTexture.DEFAULT_UV).light(LightmapTextureManager.MAX_LIGHT_COORDINATE).normal(0f, 0f, 1f);
        }
    }

    private void emitBolt(VertexConsumer vc, Matrix4f mat, float x1, float y1, float x2, float y2, float disp, Random r) {
        if (disp < 0.08f) {
            vc.vertex(mat, x1, y1, 0.04f).color(254, 202, 202, 240).normal(0f, 1f, 0f);
            vc.vertex(mat, x2, y2, 0.04f).color(239, 68, 68, 225).normal(0f, 1f, 0f);
            return;
        }
        float mx = (x1 + x2) * 0.5f + (r.nextFloat() - 0.5f) * disp;
        float my = (y1 + y2) * 0.5f + (r.nextFloat() - 0.5f) * disp;
        emitBolt(vc, mat, x1, y1, mx, my, disp * 0.5f, r);
        emitBolt(vc, mat, mx, my, x2, y2, disp * 0.5f, r);
    }
}
