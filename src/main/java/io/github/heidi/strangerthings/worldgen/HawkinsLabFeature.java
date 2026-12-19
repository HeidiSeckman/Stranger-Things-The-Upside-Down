package io.github.heidi.strangerthings.worldgen;

import com.mojang.serialization.Codec;
import io.github.heidi.strangerthings.StrangerThingsTheUpsideDown;
import io.github.heidi.strangerthings.block.ModBlocks;
import io.github.heidi.strangerthings.entity.ModEntities;
import io.github.heidi.strangerthings.entity.RiftPortalEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.PlacedFeature;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class HawkinsLabFeature extends Feature<DefaultFeatureConfig> {
    public static final Feature<DefaultFeatureConfig> HAWKINS_LAB = Registry.register(
        Registries.FEATURE, StrangerThingsTheUpsideDown.id("hawkins_lab"),
        new HawkinsLabFeature(DefaultFeatureConfig.CODEC));

    public static final RegistryKey<PlacedFeature> HAWKINS_LAB_PLACED = RegistryKey.of(
        RegistryKeys.PLACED_FEATURE, StrangerThingsTheUpsideDown.id("hawkins_lab"));

    public HawkinsLabFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        Random random = context.getRandom();
        int cx = context.getOrigin().getX();
        int cz = context.getOrigin().getZ();

        int baseY = Integer.MAX_VALUE;
        for (int x = -15; x <= 15; x += 3) {
            for (int z = -15; z <= 15; z += 3) {
                int y = world.getTopY(Heightmap.Type.OCEAN_FLOOR_WG, cx + x, cz + z);
                if (y < baseY) baseY = y;
            }
        }
        if (baseY <= 58 || baseY > 125) return false;

        buildCompound(world, random, cx, baseY, cz, 1);
        buildCompound(world, random, cx, 148, cz, -1);
        return true;
    }

    private void buildCompound(StructureWorldAccess world, Random random, int cx, int baseY, int cz, int dir) {
        for (int x = -15; x <= 15; x++) {
            for (int z = -15; z <= 15; z++) {
                world.setBlockState(new BlockPos(cx + x, baseY, cz + z),
                    dir == 1 ? Blocks.POLISHED_ANDESITE.getDefaultState() : Blocks.BLACKSTONE.getDefaultState(), 2);
                for (int d = 1; d <= 16; d++) {
                    BlockPos p = new BlockPos(cx + x, baseY - dir * d, cz + z);
                    if (dir == 1) {
                        if (!world.getBlockState(p).isOpaqueFullCube(world, p)) {
                            world.setBlockState(p, Blocks.STONE_BRICKS.getDefaultState(), 2);
                        } else {
                            break;
                        }
                    } else if (d <= 3) {
                        world.setBlockState(p, Blocks.BASALT.getDefaultState(), 2);
                    }
                }
                for (int y = 1; y <= 14; y++) {
                    world.setBlockState(new BlockPos(cx + x, baseY + dir * y, cz + z), Blocks.AIR.getDefaultState(), 2);
                }
                if (Math.abs(x) == 15 || Math.abs(z) == 15) {
                    if (z == -15 && Math.abs(x) <= 2) continue;
                    for (int y = 1; y <= 4; y++) {
                        world.setBlockState(new BlockPos(cx + x, baseY + dir * y, cz + z),
                            y == 4 ? Blocks.SMOOTH_STONE.getDefaultState() : Blocks.IRON_BARS.getDefaultState(), 2);
                    }
                }
            }
        }

        for (int y = 1; y <= 10; y++) {
            boolean ceiling = (y == 5 || y == 10);
            for (int x = -11; x <= 11; x++) {
                for (int z = -9; z <= 9; z++) {
                    boolean outerWall = (Math.abs(x) == 11 || Math.abs(z) == 9);
                    BlockPos pos = new BlockPos(cx + x, baseY + dir * y, cz + z);
                    if (ceiling) {
                        boolean alarm = (x % 5 == 0 && z % 5 == 0);
                        world.setBlockState(pos, alarm ? ModBlocks.LAB_ALARM_LIGHT.getDefaultState() : Blocks.GRAY_CONCRETE.getDefaultState(), 2);
                    } else if (outerWall) {
                        boolean slitWindow = (y == 3 || y == 8) && (x % 4 == 0 || z % 4 == 0);
                        world.setBlockState(pos, slitWindow ? Blocks.TINTED_GLASS.getDefaultState() : Blocks.LIGHT_GRAY_CONCRETE.getDefaultState(), 2);
                    }
                }
            }
        }

        for (int x = -1; x <= 1; x++) {
            world.setBlockState(new BlockPos(cx + x, baseY + dir * 1, cz - 9), Blocks.AIR.getDefaultState(), 2);
            world.setBlockState(new BlockPos(cx + x, baseY + dir * 2, cz - 9), Blocks.AIR.getDefaultState(), 2);
        }

        for (int ty = 11; ty <= 20; ty++) {
            world.setBlockState(new BlockPos(cx + 7, baseY + dir * ty, cz + 5),
                ty == 20 ? ModBlocks.LAB_ALARM_LIGHT.getDefaultState() : Blocks.IRON_BARS.getDefaultState(), 2);
        }

        if (dir == 1) {
            RiftPortalEntity labPortal = new RiftPortalEntity(ModEntities.RIFT_PORTAL, world.toServerWorld());
            labPortal.refreshPositionAndAngles(cx + 0.5, baseY + 1.0, cz + 4.5, 0f, 0f);
        }
    }

    public static void register() {
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.SURFACE_STRUCTURES, HAWKINS_LAB_PLACED);
    }
}
