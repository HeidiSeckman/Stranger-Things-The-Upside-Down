package io.github.heidi.strangerthings.worldgen;

import com.mojang.serialization.Codec;
import io.github.heidi.strangerthings.StrangerThingsTheUpsideDown;
import io.github.heidi.strangerthings.block.ModBlocks;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.block.BlockState;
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

public class CreelHouseFeature extends Feature<DefaultFeatureConfig> {
    public static final Feature<DefaultFeatureConfig> CREEL_HOUSE = Registry.register(
        Registries.FEATURE, StrangerThingsTheUpsideDown.id("creel_house"),
        new CreelHouseFeature(DefaultFeatureConfig.CODEC));

    public static final RegistryKey<PlacedFeature> CREEL_HOUSE_PLACED = RegistryKey.of(
        RegistryKeys.PLACED_FEATURE, StrangerThingsTheUpsideDown.id("creel_house"));

    public CreelHouseFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        Random random = context.getRandom();
        int cx = context.getOrigin().getX();
        int cz = context.getOrigin().getZ();

        // Find lowest solid surface across footprint so house never hangs off cliffs
        int baseY = Integer.MAX_VALUE;
        for (int x = -10; x <= 10; x += 2) {
            for (int z = -9; z <= 9; z += 2) {
                int y = world.getTopY(Heightmap.Type.OCEAN_FLOOR_WG, cx + x, cz + z);
                if (y < baseY) baseY = y;
            }
        }
        if (baseY <= 58 || baseY > 130) return false;

        // Build both normal ground Creel House (dir = +1) AND inverted Sky Creel House hanging at Y = 146 (dir = -1)
        buildManor(world, random, cx, baseY, cz, 1);
        buildManor(world, random, cx, 146, cz, -1);
        return true;
    }

    private void buildManor(StructureWorldAccess world, Random random, int cx, int baseY, int cz, int dir) {
        // 1. Solid Foundation Platform + Deep Cliff Support Skirt
        for (int x = -10; x <= 10; x++) {
            for (int z = -9; z <= 9; z++) {
                boolean isIsland = (x * x) / 100.0 + (z * z) / 81.0 <= 1.05;
                if (dir == -1 && !isIsland) continue;

                BlockState ground = (dir == -1 && random.nextInt(9) == 0)
                    ? ModBlocks.RIFT_EMBER_BLOCK.getDefaultState()
                    : (dir == -1 ? Blocks.BLACKSTONE.getDefaultState() : Blocks.DARK_OAK_PLANKS.getDefaultState());
                world.setBlockState(new BlockPos(cx + x, baseY, cz + z), ground, 2);

                // Extend support skirt down into cliffs (or upward into sky island)
                for (int d = 1; d <= 14; d++) {
                    BlockPos supportPos = new BlockPos(cx + x, baseY - dir * d, cz + z);
                    if (dir == 1) {
                        if (!world.getBlockState(supportPos).isOpaqueFullCube(world, supportPos)) {
                            world.setBlockState(supportPos, Blocks.DEEPSLATE_BRICKS.getDefaultState(), 2);
                        } else {
                            break;
                        }
                    } else if (d <= 4 && (x * x + z * z) < (10 - d) * (10 - d)) {
                        world.setBlockState(supportPos, Blocks.BASALT.getDefaultState(), 2);
                    }
                }

                // Clear interior/exterior air volume
                for (int y = 1; y <= 16; y++) {
                    world.setBlockState(new BlockPos(cx + x, baseY + dir * y, cz + z), Blocks.AIR.getDefaultState(), 2);
                }
            }
        }

        // 2. Wrap-Around Porch Columns & Overhang
        for (int x = -9; x <= 9; x += 3) {
            for (int y = 1; y <= 4; y++) {
                world.setBlockState(new BlockPos(cx + x, baseY + dir * y, cz - 8), Blocks.SPRUCE_FENCE.getDefaultState(), 2);
                world.setBlockState(new BlockPos(cx + x, baseY + dir * y, cz + 8), Blocks.SPRUCE_FENCE.getDefaultState(), 2);
            }
        }
        for (int x = -9; x <= 9; x++) {
            for (int z = -8; z <= 8; z++) {
                if (Math.abs(x) >= 7 || Math.abs(z) >= 6) {
                    world.setBlockState(new BlockPos(cx + x, baseY + dir * 5, cz + z), Blocks.DARK_OAK_PLANKS.getDefaultState(), 2);
                }
            }
        }

        // 3. Two-Story Victorian Manor Walls + Glowing Amber Windows
        for (int y = 1; y <= 10; y++) {
            boolean floorDivider = (y == 5 || y == 10);
            for (int x = -6; x <= 6; x++) {
                for (int z = -5; z <= 5; z++) {
                    boolean isWall = (Math.abs(x) == 6 || Math.abs(z) == 5);
                    BlockPos pos = new BlockPos(cx + x, baseY + dir * y, cz + z);
                    if (floorDivider) {
                        world.setBlockState(pos, Blocks.DARK_OAK_PLANKS.getDefaultState(), 2);
                    } else if (isWall) {
                        boolean isCorner = (Math.abs(x) == 6 && Math.abs(z) == 5);
                        boolean isWindow = !isCorner && (y == 2 || y == 3 || y == 7 || y == 8) && (x % 3 == 0 || z % 3 == 0);
                        if (isWindow) {
                            world.setBlockState(pos, ModBlocks.CREEL_WARM_WINDOW.getDefaultState(), 2);
                        } else {
                            world.setBlockState(pos, isCorner ? Blocks.STRIPPED_DARK_OAK_LOG.getDefaultState() : Blocks.CRIMSON_PLANKS.getDefaultState(), 2);
                        }
                    }
                }
            }
        }

        // Front Entrance Doorway
        world.setBlockState(new BlockPos(cx, baseY + dir * 1, cz - 5), Blocks.AIR.getDefaultState(), 2);
        world.setBlockState(new BlockPos(cx, baseY + dir * 2, cz - 5), Blocks.AIR.getDefaultState(), 2);

        // 4. Mansard Roof & Rose Window
        for (int tier = 0; tier < 5; tier++) {
            int rx = 7 - tier, rz = 6 - tier;
            int ry = baseY + dir * (11 + tier);
            for (int x = -rx; x <= rx; x++) {
                for (int z = -rz; z <= rz; z++) {
                    if (Math.abs(x) == rx || Math.abs(z) == rz || tier == 4) {
                        world.setBlockState(new BlockPos(cx + x, ry, cz + z), Blocks.DEEPSLATE_TILES.getDefaultState(), 2);
                    }
                }
            }
        }
        world.setBlockState(new BlockPos(cx, baseY + dir * 12, cz - 5), Blocks.RED_STAINED_GLASS.getDefaultState(), 2);
        world.setBlockState(new BlockPos(cx, baseY + dir * 13, cz - 5), Blocks.MAGENTA_STAINED_GLASS.getDefaultState(), 2);

        // 5. Grandfather Clock Centerpiece
        world.setBlockState(new BlockPos(cx, baseY + dir * 1, cz + 3), Blocks.DARK_OAK_PLANKS.getDefaultState(), 2);
        world.setBlockState(new BlockPos(cx, baseY + dir * 2, cz + 3), Blocks.CHISELED_BOOKSHELF.getDefaultState(), 2);
        world.setBlockState(new BlockPos(cx, baseY + dir * 3, cz + 3), ModBlocks.CREEL_WARM_WINDOW.getDefaultState(), 2);

        // Hanging Spore Pods on the Sky-Ceiling Manor
        if (dir == -1) {
            for (int i = 0; i < 12; i++) {
                int sx = cx + random.nextInt(19) - 9;
                int sz = cz + random.nextInt(17) - 8;
                world.setBlockState(new BlockPos(sx, baseY - 1, sz), ModBlocks.BIOLUMINESCENT_SPORE_POD.getDefaultState(), 2);
            }
        }
    }

    public static void register() {
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.SURFACE_STRUCTURES, CREEL_HOUSE_PLACED);
    }
}
