package io.github.heidi.strangerthings.worldgen;

import com.mojang.serialization.Codec;
import io.github.heidi.strangerthings.StrangerThingsTheUpsideDown;
import io.github.heidi.strangerthings.block.ModBlocks;
import io.github.heidi.strangerthings.entity.ModEntities;
import io.github.heidi.strangerthings.entity.RiftPortalEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.*;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class RiftCrackFeature extends Feature<DefaultFeatureConfig> {
    public static final Feature<DefaultFeatureConfig> RIFT_CRACK = Registry.register(
        Registries.FEATURE, StrangerThingsTheUpsideDown.id("rift_crack"),
        new RiftCrackFeature(DefaultFeatureConfig.CODEC));

    public static final RegistryKey<PlacedFeature> RIFT_CRACK_PLACED = RegistryKey.of(
        RegistryKeys.PLACED_FEATURE, StrangerThingsTheUpsideDown.id("rift_crack"));

    public RiftCrackFeature(Codec<DefaultFeatureConfig> configCodec) { super(configCodec); }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        BlockPos origin = context.getOrigin();
        Random random = context.getRandom();
        int length = 10 + random.nextInt(10);
        float angle = random.nextFloat() * MathHelper.TAU;
        double x = origin.getX() + 0.5, z = origin.getZ() + 0.5;
        BlockPos portalSpot = null;

        for (int step = 0; step != length; step++) {
            angle += (random.nextFloat() - 0.5f) * 0.5f;
            x += Math.cos(angle) * 1.1;
            z += Math.sin(angle) * 1.1;
            int bx = MathHelper.floor(x), bz = MathHelper.floor(z);
            int topY = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, bx, bz) - 1;
            if (topY <= 62) continue;

            for (int dx = -2; dx != 3; dx++) {
                for (int dz = -2; dz != 3; dz++) {
                    int distSq = dx * dx + dz * dz;
                    if (distSq > 4) continue;
                    BlockPos target = new BlockPos(bx + dx, topY, bz + dz);
                    if (!world.isValidForSetBlock(target)) continue;
                    BlockState existing = world.getBlockState(target);
                    if (existing.isAir() || existing.isOf(Blocks.WATER)) continue;
                    if (distSq == 0) {
                        world.setBlockState(target, ModBlocks.RIFT_EMBER_BLOCK.getDefaultState(), 2);
                        if (world.isValidForSetBlock(target.down())) {
                            world.setBlockState(target.down(), ModBlocks.RIFT_EMBER_BLOCK.getDefaultState(), 2);
                        }
                    } else if (distSq <= 2) {
                        world.setBlockState(target, ModBlocks.RIFT_CRUST_BLOCK.getDefaultState(), 2);
                    } else if (random.nextInt(4) == 0 && world.isValidForSetBlock(target.up())) {
                        world.setBlockState(target.up(), ModBlocks.BIOLUMINESCENT_SPORE_POD.getDefaultState(), 2);
                    }
                }
            }
            if (step == length / 2) portalSpot = new BlockPos(bx, topY + 1, bz);
        }

        if (portalSpot != null && random.nextInt(3) == 0) {
            final BlockPos spawnPos = portalSpot.toImmutable();
            final float portalYaw = random.nextFloat() * 360f;
            world.toServerWorld().getServer().execute(() -> {
                RiftPortalEntity portal = new RiftPortalEntity(ModEntities.RIFT_PORTAL, world.toServerWorld());
                portal.refreshPositionAndAngles(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, portalYaw, 0f);
                world.toServerWorld().spawnEntity(portal);
            });
        }
        return true;
    }

    public static void register() {
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.TOP_LAYER_MODIFICATION, RIFT_CRACK_PLACED);
    }
}
