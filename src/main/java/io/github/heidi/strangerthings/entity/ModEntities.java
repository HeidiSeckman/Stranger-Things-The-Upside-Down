package io.github.heidi.strangerthings.entity;
import io.github.heidi.strangerthings.StrangerThingsTheUpsideDown;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.*;
import net.minecraft.registry.*;

@SuppressWarnings({"unchecked", "rawtypes"})
public class ModEntities {
    public static final EntityType RIFT_PORTAL = Registry.register(
        Registries.ENTITY_TYPE, StrangerThingsTheUpsideDown.id("rift_portal"),
        EntityType.Builder.create(RiftPortalEntity::new, SpawnGroup.MISC).dimensions(2.2f, 3.8f).maxTrackingRange(12).trackingTickInterval(2).build());
    public static final EntityType DEMOGORGON_BOSS = Registry.register(
        Registries.ENTITY_TYPE, StrangerThingsTheUpsideDown.id("demogorgon_boss"),
        EntityType.Builder.create(DemogorgonBossEntity::new, SpawnGroup.MONSTER).dimensions(0.95f, 2.75f).maxTrackingRange(12).build());
    public static final EntityType VECNA_BOSS = Registry.register(
        Registries.ENTITY_TYPE, StrangerThingsTheUpsideDown.id("vecna_boss"),
        EntityType.Builder.create(VecnaBossEntity::new, SpawnGroup.MONSTER).dimensions(0.9f, 2.5f).maxTrackingRange(12).build());
    public static final EntityType MEAT_FLAYER = Registry.register(
        Registries.ENTITY_TYPE, StrangerThingsTheUpsideDown.id("meat_flayer"),
        EntityType.Builder.create(MeatFlayerBossEntity::new, SpawnGroup.MONSTER).dimensions(1.8f, 3.2f).maxTrackingRange(14).build());
    public static final EntityType DEMOBAT_ALPHA = Registry.register(
        Registries.ENTITY_TYPE, StrangerThingsTheUpsideDown.id("demobat_alpha"),
        EntityType.Builder.create(DemobatAlphaBossEntity::new, SpawnGroup.MONSTER).dimensions(1.4f, 1.8f).maxTrackingRange(14).build());
    public static final EntityType DEMODOG = Registry.register(
        Registries.ENTITY_TYPE, StrangerThingsTheUpsideDown.id("demodog"),
        EntityType.Builder.create(DemodogEntity::new, SpawnGroup.MONSTER).dimensions(0.9f, 0.85f).maxTrackingRange(10).build());
    public static final EntityType MIND_FLAYER = Registry.register(
        Registries.ENTITY_TYPE, StrangerThingsTheUpsideDown.id("mind_flayer"),
        EntityType.Builder.create(MindFlayerColossusEntity::new, SpawnGroup.MISC).dimensions(4.0f, 32.0f).maxTrackingRange(32).build());

    public static void register() {
        FabricDefaultAttributeRegistry.register(DEMOGORGON_BOSS, DemogorgonBossEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(VECNA_BOSS, VecnaBossEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(MEAT_FLAYER, MeatFlayerBossEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(DEMOBAT_ALPHA, DemobatAlphaBossEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(DEMODOG, DemodogEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(MIND_FLAYER, MindFlayerColossusEntity.createAttributes());
    }
}
