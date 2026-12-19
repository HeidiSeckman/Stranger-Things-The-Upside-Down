package io.github.heidi.strangerthings.client.render;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public final class SafeBoxRenderer {
    public static void drawBox(MatrixStack matrices, VertexConsumer vc, float x, float y, float z,
                               float w, float h, float d, int r, int g, int b, int a, int light) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        float x2 = x + w, y2 = y + h, z2 = z + d;
        quad(vc, m, x, y, z2, x2, y, z2, x2, y2, z2, x, y2, z2, r, g, b, a, light);
        quad(vc, m, x2, y, z, x, y, z, x, y2, z, x2, y2, z, r, g, b, a, light);
        quad(vc, m, x, y, z, x, y, z2, x, y2, z2, x, y2, z, r, g, b, a, light);
        quad(vc, m, x2, y, z2, x2, y, z, x2, y2, z, x2, y2, z2, r, g, b, a, light);
        quad(vc, m, x, y2, z2, x2, y2, z2, x2, y2, z, x, y2, z, r, g, b, a, light);
        quad(vc, m, x, y, z, x2, y, z, x2, y, z2, x, y, z2, r, g, b, a, light);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2,
                             float x3, float y3, float z3, float x4, float y4, float z4, int r, int g, int b, int a, int light) {
        vc.vertex(m, x1, y1, z1).color(r, g, b, a).texture(0f, 0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 1f, 0f);
        vc.vertex(m, x2, y2, z2).color(r, g, b, a).texture(1f, 0f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 1f, 0f);
        vc.vertex(m, x3, y3, z3).color(r, g, b, a).texture(1f, 1f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 1f, 0f);
        vc.vertex(m, x4, y4, z4).color(r, g, b, a).texture(0f, 1f).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 1f, 0f);
    }
}
