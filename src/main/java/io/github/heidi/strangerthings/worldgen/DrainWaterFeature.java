package io.github.heidi.strangerthings.worldgen;

import com.mojang.serialization.Codec;
import io.github.heidi.strangerthings.StrangerThingsTheUpsideDown;
import io.github.heidi.strangerthings.block.ModBlocks;
import net.fabricmc.fabric.api.biome.v1.*;
import net.minecraft.block.*;
import net.minecraft.registry.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.*;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.*;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class DrainWaterFeature extends Feature<DefaultFeatureConfig> {
    public static final Feature<DefaultFeatureConfig> DRAIN_WATER = Registry.register(
        Registries.FEATURE, StrangerThingsTheUpsideDown.id("drain_water"), new DrainWaterFeature(DefaultFeatureConfig.CODEC));
    public static final RegistryKey<PlacedFeature> DRAIN_WATER_PLACED = RegistryKey.of(
        RegistryKeys.PLACED_FEATURE, StrangerThingsTheUpsideDown.id("drain_water"));

    public DrainWaterFeature(Codec<DefaultFeatureConfig> c) { super(c); }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> ctx) {
        StructureWorldAccess world = ctx.getWorld();
        Random rand = ctx.getRandom();
        int ox = (ctx.getOrigin().getX() >> 4) << 4;
        int oz = (ctx.getOrigin().getZ() >> 4) << 4;
        BlockPos.Mutable pos = new BlockPos.Mutable();

        for (int dx = 0; dx != 16; dx++) {
            for (int dz = 0; dz != 16; dz++) {
                int wx = ox + dx;
                int wz = oz + dz;

                // 1. Drain surface water and convert ground into dark Upside-Down crust
                boolean drained = false;
                for (int y = 0; y != 128; y++) {
                    pos.set(wx, y, wz);
                    BlockState s = world.getBlockState(pos);
                    if (s.isOf(Blocks.WATER) || s.isOf(Blocks.SEAGRASS) || s.isOf(Blocks.TALL_SEAGRASS)
                        || s.isOf(Blocks.KELP) || s.isOf(Blocks.KELP_PLANT) || s.isOf(Blocks.ICE)) {
                        world.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
                        drained = true;
                    }
                }
                int topY = world.getTopY(Heightmap.Type.OCEAN_FLOOR_WG, wx, wz) - 1;
                if (topY > 10 && (drained || rand.nextInt(3) == 0)) {
                    pos.set(wx, topY, wz);
                    BlockState crust = (rand.nextInt(14) == 0) ? ModBlocks.RIFT_EMBER_BLOCK.getDefaultState()
                        : ((rand.nextInt(4) == 0) ? Blocks.BLACKSTONE.getDefaultState() : Blocks.DEEPSLATE.getDefaultState());
                    world.setBlockState(pos, crust, 2);
                }

                // 2. Solid Mirrored Sky World Crust at Y = 146..184 (with light gaps so sky lightning shines through)
                double wave = Math.sin(wx * 0.045) * Math.cos(wz * 0.045);
                if (wave > -0.62) {
                    int skyFloorY = 146 + MathHelper.floor(wave * 3.0);
                    int thickness = 3 + rand.nextInt(3);
                    for (int sy = 0; sy != thickness; sy++) {
                        pos.set(wx, skyFloorY + sy, wz);
                        BlockState skyBlock = (sy == 0 && rand.nextInt(18) == 0)
                            ? ModBlocks.RIFT_EMBER_BLOCK.getDefaultState()
                            : ((sy == 0) ? Blocks.BLACKSTONE.getDefaultState() : Blocks.BASALT.getDefaultState());
                        world.setBlockState(pos, skyBlock, 2);
                    }
                    if (rand.nextInt(14) == 0) {
                        world.setBlockState(new BlockPos(wx, skyFloorY - 1, wz), ModBlocks.BIOLUMINESCENT_SPORE_POD.getDefaultState(), 2);
                    }
                }
            }
        }

        // 3. Dense Ground Crimson Trees & Hanging Vines (5 per chunk)
        for (int t = 0; t != 5; t++) {
            int tx = ox + 3 + rand.nextInt(10);
            int tz = oz + 3 + rand.nextInt(10);
            int ty = world.getTopY(Heightmap.Type.OCEAN_FLOOR_WG, tx, tz);
            if (ty > 62 && ty < 135) {
                growTree(world, rand, tx, ty, tz, 1);
            }
        }

        // 4. Inverted Hanging Crimson Trees on the Sky World Ceiling (4 per chunk)
        for (int t = 0; t != 4; t++) {
            int tx = ox + 3 + rand.nextInt(10);
            int tz = oz + 3 + rand.nextInt(10);
            double wave = Math.sin(tx * 0.045) * Math.cos(tz * 0.045);
            if (wave > -0.45) {
                int skyY = 145 + MathHelper.floor(wave * 3.0);
                growTree(world, rand, tx, skyY, tz, -1);
            }
        }

        // 5. Giant Curving Ribcage Bones (Both Ground & Inverted Sky World)
        if (rand.nextInt(3) == 0) {
            int bx = ox + 8;
            int bz = oz + 8;
            int by = world.getTopY(Heightmap.Type.OCEAN_FLOOR_WG, bx, bz);
            if (by > 62 && by < 130) {
                buildBoneRibcage(world, bx, by, bz, 1);
            }
            buildBoneRibcage(world, bx, 145, bz, -1);
        }

        return true;
    }

    private void growTree(StructureWorldAccess world, Random rand, int tx, int ty, int tz, int dir) {
        int h = 6 + rand.nextInt(5);
        BlockState stem = (rand.nextInt(4) != 0) ? Blocks.CRIMSON_STEM.getDefaultState() : Blocks.WARPED_STEM.getDefaultState();
        BlockState cap = (rand.nextInt(4) != 0) ? Blocks.NETHER_WART_BLOCK.getDefaultState() : Blocks.WARPED_WART_BLOCK.getDefaultState();
        for (int y = 0; y != h; y++) {
            world.setBlockState(new BlockPos(tx, ty + dir * y, tz), stem, 2);
        }
        for (int lx = -2; lx != 3; lx++) {
            for (int lz = -2; lz != 3; lz++) {
                if (3 >= Math.abs(lx) + Math.abs(lz)) {
                    world.setBlockState(new BlockPos(tx + lx, ty + dir * h, tz + lz), cap, 2);
                    if (rand.nextInt(2) == 0) {
                        world.setBlockState(new BlockPos(tx + lx, ty + dir * (h - 1), tz + lz), Blocks.SHROOMLIGHT.getDefaultState(), 2);
                    }
                    if (dir == 1 && rand.nextInt(2) == 0) {
                        world.setBlockState(new BlockPos(tx + lx, ty + h - 1, tz + lz), Blocks.WEEPING_VINES_PLANT.getDefaultState(), 2);
                    }
                }
            }
        }
    }

    private void buildBoneRibcage(StructureWorldAccess world, int cx, int baseY, int cz, int dir) {
        for (int rib = -4; rib <= 4; rib += 2) {
            world.setBlockState(new BlockPos(cx, baseY + dir * 1, cz + rib), Blocks.BONE_BLOCK.getDefaultState(), 2);
            for (int step = 1; step <= 4; step++) {
                int yOff = (step == 4) ? 4 : step + 1;
                world.setBlockState(new BlockPos(cx - step, baseY + dir * yOff, cz + rib), Blocks.BONE_BLOCK.getDefaultState(), 2);
                world.setBlockState(new BlockPos(cx + step, baseY + dir * yOff, cz + rib), Blocks.BONE_BLOCK.getDefaultState(), 2);
            }
        }
    }

    public static void register() {
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.RAW_GENERATION, DRAIN_WATER_PLACED);
    }
}
