package io.github.heidi.strangerthings.client.hud;

import io.github.heidi.strangerthings.entity.*;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import java.util.*;

public class UpsideDownBossHud {
    public static void register() {
        HudRenderCallback.EVENT.register(UpsideDownBossHud::render);
    }

    private static void render(DrawContext ctx, RenderTickCounter tc) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        int sw = ctx.getScaledWindowWidth();
        int topY = 6;
        ctx.fill(sw / 2 - 96, 3, sw / 2 + 96, 29, 0x9909040C);

        List<MindFlayerColossusEntity> flayers = mc.world.getEntitiesByClass(MindFlayerColossusEntity.class,
            mc.player.getBoundingBox().expand(260.0), e -> e.isAlive());
        if (!flayers.isEmpty()) {
            boolean exposed = mc.world.isSkyVisible(mc.player.getBlockPos().up());
            String warn = exposed ? "MIND FLAYER OVERHEAD — HIDE INDOORS" : "HIDDEN FROM MIND FLAYER";
            ctx.drawCenteredTextWithShadow(mc.textRenderer, warn, sw / 2, topY, exposed ? 0xFFEF4444 : 0xFF38BDF8);
            topY += 10;
        }

        List<LivingEntity> bosses = mc.world.getEntitiesByClass(LivingEntity.class,
            mc.player.getBoundingBox().expand(260.0),
            e -> e.isAlive() && (e instanceof DemogorgonBossEntity || e instanceof VecnaBossEntity
                || e instanceof MeatFlayerBossEntity || e instanceof DemobatAlphaBossEntity));
        if (bosses.isEmpty()) return;

        LivingEntity boss = bosses.stream().min(Comparator.comparingDouble(e -> e.squaredDistanceTo(mc.player))).orElse(bosses.get(0));
        int barW = 150, barH = 4, x = (sw - barW) / 2;
        float pct = MathHelper.clamp(boss.getHealth() / boss.getMaxHealth(), 0f, 1f);
        String name = boss.hasCustomName() ? boss.getCustomName().getString() :
            ((boss instanceof VecnaBossEntity) ? "VECNA (001)" :
            ((boss instanceof MeatFlayerBossEntity) ? "MEAT FLAYER" :
            ((boss instanceof DemobatAlphaBossEntity) ? "DEMOBAT ALPHA" : "DEMOGORGON")));

        ctx.drawCenteredTextWithShadow(mc.textRenderer, name, sw / 2, topY, 0xFFFCA5A5);
        ctx.fill(x - 1, topY + 9, x + barW + 1, topY + 10 + barH, 0xBB09040C);
        int fillW = (int) (barW * pct);
        if (fillW > 0) ctx.fill(x, topY + 10, x + fillW, topY + 10 + barH, 0xFFEF4444);
    }
}
