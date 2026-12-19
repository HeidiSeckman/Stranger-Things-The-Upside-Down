package io.github.heidi.strangerthings.client.sky;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.heidi.strangerthings.entity.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import org.joml.Matrix4f;
import java.util.List;
import java.util.Random;

public class UpsideDownAtmosphere {
    private static int lightningTimer = 0;
    private static float lightningAlpha = 0.0f;
    private static float boltYaw = 0.0f;
    private static long boltSeed = 42L;

    public static void register() {
        DimensionRenderingRegistry.registerSkyRenderer(World.OVERWORLD, UpsideDownAtmosphere::renderSky);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(UpsideDownAtmosphere::renderBossBeacons);

        DimensionRenderingRegistry.registerDimensionEffects(World.OVERWORLD.getValue(),
            new DimensionEffects(192.0f, true, DimensionEffects.SkyType.NORMAL, false, false) {
                @Override public Vec3d adjustFogColor(Vec3d color, float sunHeight) {
                    return new Vec3d(MathHelper.clamp(0.11 + lightningAlpha * 0.55, 0.0, 1.0), 0.12, 0.21);
                }
                @Override public boolean useThickFog(int camX, int camY) { return false; }
            }
        );

        ClientTickEvents.END_CLIENT_TICK.register(UpsideDownAtmosphere::onClientTick);
    }

    private static void onClientTick(MinecraftClient client) {
        if (client.world == null || client.player == null || client.isPaused()) return;
        ClientWorld world = client.world;
        if (lightningTimer > 0) {
            lightningTimer--;
            lightningAlpha = Math.max(0.0f, lightningTimer / 16.0f);
        } else if (world.random.nextInt(32) == 0) {
            lightningTimer = 16;
            lightningAlpha = 1.0f;
            boltYaw = world.random.nextFloat() * 360.0f;
            boltSeed = world.random.nextLong();
            world.playSound(client.player.getX(), client.player.getY() + 24.0, client.player.getZ(),
                SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, 0.55f, 0.65f, false);
        }
        BlockPos pPos = client.player.getBlockPos();
        for (int i = 0; i != 40; i++) {
            BlockPos check = pPos.add(world.random.nextInt(36) - 18, world.random.nextInt(12) - 6, world.random.nextInt(36) - 18);
            if (world.getBlockState(check).isOf(io.github.heidi.strangerthings.block.ModBlocks.RIFT_EMBER_BLOCK)) {
                world.addParticle(ParticleTypes.FLAME, check.getX() + world.random.nextDouble(), check.getY() + 1.05, check.getZ() + world.random.nextDouble(), 0.0, 0.04, 0.0);
                world.addParticle(ParticleTypes.LAVA, check.getX() + 0.5, check.getY() + 1.05, check.getZ() + 0.5, 0.0, 0.06, 0.0);
                world.addParticle(ParticleTypes.LARGE_SMOKE, check.getX() + 0.5, check.getY() + 1.2, check.getZ() + 0.5, 0.0, 0.05, 0.0);
            }
        }
        Vec3d pos = client.player.getPos();
        for (int i = 0; i != 18; i++) {
            double ox = (world.random.nextDouble() - 0.5) * 36.0;
            double oy = (world.random.nextDouble() - 0.3) * 20.0;
            double oz = (world.random.nextDouble() - 0.5) * 36.0;
            world.addParticle(ParticleTypes.WHITE_ASH, pos.x + ox, pos.y + oy, pos.z + oz, 0.01, -0.015, 0.01);
            if (i % 2 == 0) world.addParticle(ParticleTypes.CRIMSON_SPORE, pos.x - ox, pos.y + oy, pos.z - oz, -0.01, 0.012, -0.01);
        }
    }

    private static void renderBossBeacons(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        List<LivingEntity> bosses = mc.world.getEntitiesByClass(LivingEntity.class,
            mc.player.getBoundingBox().expand(220.0),
            e -> e.isAlive() && (e instanceof DemogorgonBossEntity || e instanceof VecnaBossEntity || e instanceof MeatFlayerBossEntity));
        if (bosses.isEmpty()) return;

        Vec3d cam = context.camera().getPos();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float pulse = 0.55f + 0.25f * MathHelper.sin((mc.player.age + context.tickCounter().getTickDelta(false)) * 0.15f);

        for (LivingEntity boss : bosses) {
            float bx = (float) (boss.getX() - cam.x);
            float by = (float) (boss.getY() - cam.y);
            float bz = (float) (boss.getZ() - cam.z);
            float top = by + 180.0f;
            drawBeamCol(buf, mat, bx, by, bz, 1.6f, top, 0.94f, 0.16f, 0.22f, 0.35f * pulse);
            drawBeamCol(buf, mat, bx, by, bz, 0.55f, top, 1.0f, 0.85f, 0.75f, 0.75f * pulse);
        }

        BufferRenderer.drawWithGlobalProgram(buf.end());
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void drawBeamCol(BufferBuilder buf, Matrix4f m, float x, float y1, float z, float r, float y2, float cr, float cg, float cb, float a) {
        buf.vertex(m, x - r, y1, z - r).color(cr, cg, cb, a);
        buf.vertex(m, x + r, y1, z - r).color(cr, cg, cb, a);
        buf.vertex(m, x + r, y2, z - r).color(cr, cg, cb, 0.0f);
        buf.vertex(m, x - r, y2, z - r).color(cr, cg, cb, 0.0f);

        buf.vertex(m, x - r, y1, z + r).color(cr, cg, cb, a);
        buf.vertex(m, x + r, y1, z + r).color(cr, cg, cb, a);
        buf.vertex(m, x + r, y2, z + r).color(cr, cg, cb, 0.0f);
        buf.vertex(m, x - r, y2, z + r).color(cr, cg, cb, 0.0f);

        buf.vertex(m, x - r, y1, z - r).color(cr, cg, cb, a);
        buf.vertex(m, x - r, y1, z + r).color(cr, cg, cb, a);
        buf.vertex(m, x - r, y2, z + r).color(cr, cg, cb, 0.0f);
        buf.vertex(m, x - r, y2, z - r).color(cr, cg, cb, 0.0f);

        buf.vertex(m, x + r, y1, z - r).color(cr, cg, cb, a);
        buf.vertex(m, x + r, y1, z + r).color(cr, cg, cb, a);
        buf.vertex(m, x + r, y2, z + r).color(cr, cg, cb, 0.0f);
        buf.vertex(m, x + r, y2, z - r).color(cr, cg, cb, 0.0f);
    }

    private static void renderSky(WorldRenderContext context) {
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        Tessellator tess = Tessellator.getInstance();
        Matrix4f mat = matrices.peek().getPositionMatrix();
        BufferBuilder sky = tess.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        float d = 100.0f;
        float rTop = MathHelper.clamp(0.45f + lightningAlpha * 0.5f, 0f, 1f), gTop = 0.06f, bTop = 0.11f;
        float rBot = 0.05f, gBot = 0.11f, bBot = 0.19f;

        sky.vertex(mat, -d, d, -d).color(rTop, gTop, bTop, 1f);
        sky.vertex(mat, d, d, -d).color(rTop, gTop, bTop, 1f);
        sky.vertex(mat, d, d, d).color(rTop, gTop, bTop, 1f);
        sky.vertex(mat, -d, d, d).color(rTop, gTop, bTop, 1f);

        float[][] walls = {{-d, -d, d, -d}, {d, -d, d, d}, {d, d, -d, d}, {-d, d, -d, -d}};
        for (float[] w : walls) {
            sky.vertex(mat, w[0], d, w[1]).color(rTop, gTop, bTop, 1f);
            sky.vertex(mat, w[2], d, w[3]).color(rTop, gTop, bTop, 1f);
            sky.vertex(mat, w[2], -d, w[3]).color(rBot, gBot, bBot, 1f);
            sky.vertex(mat, w[0], -d, w[1]).color(rBot, gBot, bBot, 1f);
        }

        // High-Altitude Upside-Down City Skyline (strictly Y=74..98 in sky space so it NEVER touches ground buildings!)
        Random cityRand = new Random(1983L);
        for (int side = 0; side != 4; side++) {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 90.0f));
            Matrix4f cm = matrices.peek().getPositionMatrix();
            for (int b = -94; b <= 88; b += 9) {
                int style = cityRand.nextInt(3);
                if (style == 0) {
                    // Wide Stepped Upside-Down Skyscraper + Spire
                    float bw = 7.5f + cityRand.nextFloat() * 2.5f;
                    float bh = 16.0f + cityRand.nextFloat() * 8.0f; // Max drop to Y=74, far above ground!
                    sky.vertex(cm, b, 98f, -96f).color(0.04f, 0.01f, 0.03f, 0.95f);
                    sky.vertex(cm, b + bw, 98f, -96f).color(0.04f, 0.01f, 0.03f, 0.95f);
                    sky.vertex(cm, b + bw, 98f - bh, -96f).color(0.14f, 0.03f, 0.06f, 0.92f);
                    sky.vertex(cm, b, 98f - bh, -96f).color(0.14f, 0.03f, 0.06f, 0.92f);
                    // Hanging spire
                    float mid = b + bw * 0.5f;
                    sky.vertex(cm, mid - 0.35f, 98f - bh, -95.8f).color(0.20f, 0.04f, 0.07f, 0.95f);
                    sky.vertex(cm, mid + 0.35f, 98f - bh, -95.8f).color(0.20f, 0.04f, 0.07f, 0.95f);
                    sky.vertex(cm, mid + 0.10f, 98f - bh - 4.0f, -95.8f).color(0.90f, 0.20f, 0.22f, 0.95f);
                    sky.vertex(cm, mid - 0.10f, 98f - bh - 4.0f, -95.8f).color(0.90f, 0.20f, 0.22f, 0.95f);
                    // Lit skyscraper windows
                    for (float wy = 95f; wy > 98f - bh + 2f; wy -= 3.2f) {
                        sky.vertex(cm, b + 1.4f, wy, -95.7f).color(0.92f, 0.24f, 0.20f, 0.85f);
                        sky.vertex(cm, b + bw - 1.4f, wy, -95.7f).color(0.92f, 0.24f, 0.20f, 0.85f);
                        sky.vertex(cm, b + bw - 1.4f, wy - 1.1f, -95.7f).color(0.92f, 0.24f, 0.20f, 0.85f);
                        sky.vertex(cm, b + 1.4f, wy - 1.1f, -95.7f).color(0.92f, 0.24f, 0.20f, 0.85f);
                    }
                } else if (style == 1) {
                    // Mid-rise Upside-Down Office Building
                    float bw = 6.2f + cityRand.nextFloat() * 2.0f;
                    float bh = 11.0f + cityRand.nextFloat() * 6.0f;
                    sky.vertex(cm, b, 98f, -96f).color(0.05f, 0.02f, 0.04f, 0.94f);
                    sky.vertex(cm, b + bw, 98f, -96f).color(0.05f, 0.02f, 0.04f, 0.94f);
                    sky.vertex(cm, b + bw, 98f - bh, -96f).color(0.16f, 0.03f, 0.06f, 0.90f);
                    sky.vertex(cm, b, 98f - bh, -96f).color(0.16f, 0.03f, 0.06f, 0.90f);
                } else {
                    // Upside-Down Peaked-Roof House
                    float hw = 5.5f, hh = 6.5f;
                    sky.vertex(cm, b, 98f, -96f).color(0.07f, 0.02f, 0.04f, 0.94f);
                    sky.vertex(cm, b + hw, 98f, -96f).color(0.07f, 0.02f, 0.04f, 0.94f);
                    sky.vertex(cm, b + hw, 98f - hh, -96f).color(0.18f, 0.04f, 0.07f, 0.92f);
                    sky.vertex(cm, b, 98f - hh, -96f).color(0.18f, 0.04f, 0.07f, 0.92f);
                    float mid = b + hw * 0.5f;
                    sky.vertex(cm, b - 0.5f, 98f - hh, -95.9f).color(0.04f, 0.01f, 0.02f, 0.95f);
                    sky.vertex(cm, b + hw + 0.5f, 98f - hh, -95.9f).color(0.04f, 0.01f, 0.02f, 0.95f);
                    sky.vertex(cm, mid, 98f - hh - 3.0f, -95.9f).color(0.22f, 0.03f, 0.05f, 0.95f);
                    sky.vertex(cm, mid, 98f - hh - 3.0f, -95.9f).color(0.22f, 0.03f, 0.05f, 0.95f);
                }
            }
            matrices.pop();
        }
        BufferRenderer.drawWithGlobalProgram(sky.end());

        if (lightningAlpha >= 0.02f) {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(boltYaw));
            Matrix4f bm = matrices.peek().getPositionMatrix();
            BufferBuilder bolts = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            Random r = new Random(boltSeed);
            drawBolt(bolts, bm, -28f, 88f, -65f, 24f, 22f, -58f, 16.0f, r, lightningAlpha);
            drawBolt(bolts, bm, 12f, 76f, -60f, 38f, 18f, -52f, 11.0f, r, lightningAlpha * 0.9f);
            BufferRenderer.drawWithGlobalProgram(bolts.end());
            matrices.pop();
        }
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void drawBolt(BufferBuilder buf, Matrix4f mat, float x1, float y1, float z1, float x2, float y2, float z2, float disp, Random r, float a) {
        if (disp <= 0.9f) {
            buf.vertex(mat, x1, y1, z1).color(0.996f, 0.792f, 0.792f, a);
            buf.vertex(mat, x2, y2, z2).color(0.937f, 0.267f, 0.267f, a);
            return;
        }
        float mx = (x1 + x2) * 0.5f + (r.nextFloat() - 0.5f) * disp;
        float my = (y1 + y2) * 0.5f + (r.nextFloat() - 0.5f) * disp;
        float mz = (z1 + z2) * 0.5f + (r.nextFloat() - 0.5f) * disp;
        drawBolt(buf, mat, x1, y1, z1, mx, my, mz, disp * 0.5f, r, a);
        drawBolt(buf, mat, mx, my, mz, x2, y2, z2, disp * 0.5f, r, a);
    }
}
