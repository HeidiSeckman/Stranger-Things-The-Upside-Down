package io.github.heidi.strangerthings.client;

import io.github.heidi.strangerthings.client.hud.UpsideDownBossHud;
import io.github.heidi.strangerthings.client.render.*;
import io.github.heidi.strangerthings.client.sky.UpsideDownAtmosphere;
import io.github.heidi.strangerthings.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class StrangerThingsTheUpsideDownClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		UpsideDownAtmosphere.register();
		UpsideDownBossHud.register();
		EntityRendererRegistry.register(ModEntities.RIFT_PORTAL, RiftPortalRenderer::new);
		EntityRendererRegistry.register(ModEntities.DEMOGORGON_BOSS, DemogorgonRenderer::new);
		EntityRendererRegistry.register(ModEntities.VECNA_BOSS, VecnaRenderer::new);
		EntityRendererRegistry.register(ModEntities.MEAT_FLAYER, MeatFlayerRenderer::new);
		EntityRendererRegistry.register(ModEntities.DEMOBAT_ALPHA, DemobatAlphaRenderer::new);
		EntityRendererRegistry.register(ModEntities.DEMODOG, DemodogRenderer::new);
		EntityRendererRegistry.register(ModEntities.MIND_FLAYER, MindFlayerRenderer::new);
	}
}
