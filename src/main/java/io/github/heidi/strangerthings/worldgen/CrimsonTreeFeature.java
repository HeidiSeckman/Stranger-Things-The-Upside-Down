package io.github.heidi.strangerthings.worldgen;

import com.mojang.serialization.Codec;
import io.github.heidi.strangerthings.StrangerThingsTheUpsideDown;
import io.github.heidi.strangerthings.block.ModBlocks;
import io.github.heidi.strangerthings.entity.ModEntities;
import io.github.heidi.strangerthings.entity.RiftPortalEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.block.*;
import net.minecraft.registry.*;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.*;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class CrimsonTreeFeature extends Feature<DefaultFeatureConfig> {
    public static final Feature<DefaultFeatureConfig> CRIMSON_TREE = Registry.register(
        Registries.FEATURE, StrangerThingsTheUpsideDown.id("crimson_tree"),
        new CrimsonTreeFeature(DefaultFeatureConfig.CODEC));

    public static final RegistryKey<PlacedFeature> CRIMSON_TREE_PLACED = RegistryKey.of(
        RegistryKeys.PLACED_FEATURE, StrangerThingsTheUpsideDown.id("crimson_tree"));

    public CrimsonTreeFeature(Codec<DefaultFeatureConfig> codec) { super(codec); }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        BlockPos origin = context.getOrigin();
        Random random = context.getRandom();

        int x = origin.getX() + random.nextInt(8);
        int z = origin.getZ() + random.nextInt(8);
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (y <= 62 || y >= 220) return false;

        BlockPos base = new BlockPos(x, y, z);
        if (!world.isValidForSetBlock(base) || !world.isValidForSetBlock(base.down())) return false;
        BlockState ground = world.getBlockState(base.down());

        boolean naturalGround = ground.isIn(BlockTags.DIRT)
            || ground.isIn(BlockTags.SAND)
            || ground.isIn(BlockTags.BASE_STONE_OVERWORLD)
            || ground.isOf(ModBlocks.RIFT_CRUST_BLOCK);

        // On building rooftops: add overgrown green moss/bushes + spawn rooftop Rift Portals
        if (!naturalGround) {
            if (ground.isAir() || ground.isOf(Blocks.WATER) || ground.isOf(Blocks.LAVA) || ground.isIn(BlockTags.LEAVES)) {
                return false;
            }
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (dx * dx + dz * dz > 10 || random.nextInt(3) == 0) continue;
                    int ry = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz);
                    if (Math.abs(ry - y) > 2) continue;
                    BlockPos roofTop = new BlockPos(x + dx, ry, z + dz);
                    if (!world.isValidForSetBlock(roofTop) || !world.getBlockState(roofTop).isAir()) continue;
                    BlockState below = world.getBlockState(roofTop.down());
                    if (below.isAir() || below.isIn(BlockTags.LEAVES)) continue;

                    int pick = random.nextInt(5);
                    if (pick == 0) {
                        world.setBlockState(roofTop, Blocks.MOSS_BLOCK.getDefaultState(), 2);
                        if (world.isValidForSetBlock(roofTop.up()) && random.nextBoolean()) {
                            world.setBlockState(roofTop.up(), Blocks.AZALEA_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true), 2);
                        }
                    } else if (pick == 1) {
                        world.setBlockState(roofTop, Blocks.OAK_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true), 2);
                    } else {
                        world.setBlockState(roofTop, Blocks.MOSS_CARPET.getDefaultState(), 2);
                    }
                }
            }

            if (random.nextInt(3) == 0) {
                final BlockPos portalSpot = base.toImmutable();
                final float portalYaw = random.nextFloat() * 360f;
                ServerWorld sw = world.toServerWorld();
                sw.getServer().execute(() -> {
                    boolean nearbyPortal = !sw.getEntitiesByClass(
                        RiftPortalEntity.class, new Box(portalSpot).expand(24.0), e -> e.isAlive()).isEmpty();
                    if (!nearbyPortal) {
                        RiftPortalEntity portal = new RiftPortalEntity(ModEntities.RIFT_PORTAL, sw);
                        portal.refreshPositionAndAngles(portalSpot.getX() + 0.5, portalSpot.getY(), portalSpot.getZ() + 0.5, portalYaw, 0f);
                        sw.spawnEntity(portal);
                    }
                });
            }
            return true;
        }

        // On natural terrain: spawn all-red crimson trees with hanging weeping vines
        if (random.nextInt(4) != 0) return false;
        int height = 6 + random.nextInt(4);
        BlockState stem = Blocks.CRIMSON_STEM.getDefaultState();
        BlockState hyphae = Blocks.CRIMSON_HYPHAE.getDefaultState();
        BlockState wartLeaves = Blocks.NETHER_WART_BLOCK.getDefaultState();
        BlockState vineBody = Blocks.WEEPING_VINES_PLANT.getDefaultState();
        BlockState vineTip = Blocks.WEEPING_VINES.getDefaultState();

        for (int dy = 0; dy < height; dy++) {
            BlockPos p = base.up(dy);
            if (world.isValidForSetBlock(p)) world.setBlockState(p, dy == height - 1 ? hyphae : stem, 2);
        }

        int canopyBase = height - 2;
        for (int dy = canopyBase; dy <= height + 1; dy++) {
            int radius = (dy == height + 1) ? 1 : (dy == height ? 2 : 3);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) == radius && Math.abs(dz) == radius && random.nextBoolean()) continue;
                    BlockPos leafPos = base.add(dx, dy, dz);
                    if (!world.isValidForSetBlock(leafPos)) continue;
                    if (world.getBlockState(leafPos).isAir()) world.setBlockState(leafPos, wartLeaves, 2);

                    if (dy == canopyBase && (dx != 0 || dz != 0) && random.nextInt(3) == 0) {
                        int vineLen = 2 + random.nextInt(4);
                        for (int v = 1; v <= vineLen; v++) {
                            BlockPos vinePos = leafPos.down(v);
                            if (!world.isValidForSetBlock(vinePos) || !world.getBlockState(vinePos).isAir()) break;
                            world.setBlockState(vinePos, (v == vineLen) ? vineTip : vineBody, 2);
                        }
                    }
                }
            }
        }
        return true;
    }

    public static void register() {
        BiomeModifications.addFeature(
            BiomeSelectors.foundInOverworld(), GenerationStep.Feature.VEGETAL_DECORATION, CRIMSON_TREE_PLACED);
    }
}
