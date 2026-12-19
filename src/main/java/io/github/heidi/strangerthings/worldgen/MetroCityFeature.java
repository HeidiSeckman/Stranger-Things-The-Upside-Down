package io.github.heidi.strangerthings.worldgen;

import com.mojang.serialization.Codec;
import io.github.heidi.strangerthings.StrangerThingsTheUpsideDown;
import io.github.heidi.strangerthings.block.ModBlocks;
import io.github.heidi.strangerthings.entity.*;
import net.fabricmc.fabric.api.biome.v1.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.*;
import net.minecraft.registry.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.*;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.*;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.*;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class MetroCityFeature extends Feature<DefaultFeatureConfig> {
    public static final Feature<DefaultFeatureConfig> METRO_CITY = Registry.register(
        Registries.FEATURE, StrangerThingsTheUpsideDown.id("metro_city"), new MetroCityFeature(DefaultFeatureConfig.CODEC));
    public static final RegistryKey<PlacedFeature> METRO_CITY_PLACED = RegistryKey.of(
        RegistryKeys.PLACED_FEATURE, StrangerThingsTheUpsideDown.id("metro_city"));

    public MetroCityFeature(Codec<DefaultFeatureConfig> c) { super(c); }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> ctx) {
        StructureWorldAccess world = ctx.getWorld();
        Random rand = ctx.getRandom();
        int cx = ctx.getOrigin().getX();
        int cz = ctx.getOrigin().getZ();
        int baseY = world.getTopY(Heightmap.Type.OCEAN_FLOOR_WG, cx, cz);
        if (baseY <= 58 || baseY >= 135) return false;

        for (int s = -14; s != 15; s++) {
            for (int w = -3; w != 4; w++) {
                int rx = cx + s, rz = cz + 9 + w;
                int ry = world.getTopY(Heightmap.Type.OCEAN_FLOOR_WG, rx, rz) - 1;
                if (ry <= 58 || ry >= 135) continue;
                BlockPos roadPos = new BlockPos(rx, ry, rz);
                if (!world.isValidForSetBlock(roadPos)) continue;
                if (w == 0 && (s % 4 != 0)) {
                    world.setBlockState(roadPos, ModBlocks.RIFT_EMBER_BLOCK.getDefaultState(), 2);
                    if (world.isValidForSetBlock(roadPos.down())) world.setBlockState(roadPos.down(), ModBlocks.RIFT_CRUST_BLOCK.getDefaultState(), 2);
                } else if (rand.nextInt(5) != 0) {
                    world.setBlockState(roadPos, (rand.nextInt(3) == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.POLISHED_BLACKSTONE).getDefaultState(), 2);
                }
            }
        }

        boolean isMetroTower = Math.abs((cx >> 6) + (cz >> 6)) % 2 == 0;
        int height = isMetroTower ? (24 + rand.nextInt(24)) : (6 + rand.nextInt(4));
        int rx = isMetroTower ? 5 : 4, rz = isMetroTower ? 5 : 4;

        for (int x = -rx; x != rx + 1; x++) {
            for (int z = -rz; z != rz + 1; z++) {
                for (int d = 0; d != 8; d++) {
                    BlockPos fp = new BlockPos(cx + x, baseY - d, cz + z);
                    if (world.isValidForSetBlock(fp) && (!world.getBlockState(fp).isOpaqueFullCube(world, fp) || d == 0)) {
                        world.setBlockState(fp, Blocks.DEEPSLATE_BRICKS.getDefaultState(), 2);
                    }
                }
                for (int y = 1; y != height + 1; y++) {
                    boolean wall = Math.abs(x) == rx || Math.abs(z) == rz;
                    BlockPos p = new BlockPos(cx + x, baseY + y, cz + z);
                    if (!world.isValidForSetBlock(p)) continue;
                    if (y == height || (isMetroTower && y % 6 == 0)) {
                        world.setBlockState(p, Blocks.POLISHED_BLACKSTONE.getDefaultState(), 2);
                    } else if (wall) {
                        boolean riftCrack = (x == 0 && y % 3 != 0);
                        boolean neonWindow = (y % 3 == 1 && (x % 2 == 0 || z % 2 == 0));
                        BlockState s = riftCrack ? ModBlocks.RIFT_EMBER_BLOCK.getDefaultState() :
                            (neonWindow ? (rand.nextInt(3) == 0 ? ModBlocks.LAB_ALARM_LIGHT.getDefaultState() : ModBlocks.CREEL_WARM_WINDOW.getDefaultState()) :
                            (isMetroTower ? Blocks.GRAY_CONCRETE.getDefaultState() : Blocks.CRIMSON_PLANKS.getDefaultState()));
                        world.setBlockState(p, s, 2);
                    } else {
                        world.setBlockState(p, Blocks.AIR.getDefaultState(), 2);
                    }
                }
            }
        }
        BlockPos door1 = new BlockPos(cx, baseY + 1, cz - rz);
        BlockPos door2 = new BlockPos(cx, baseY + 2, cz - rz);
        if (world.isValidForSetBlock(door1)) world.setBlockState(door1, Blocks.AIR.getDefaultState(), 2);
        if (world.isValidForSetBlock(door2)) world.setBlockState(door2, Blocks.AIR.getDefaultState(), 2);

        if (isMetroTower) {
            for (int y = 1; y != height; y++) {
                int vx = MathHelper.floor(Math.cos(y * 0.35) * (rx + 1));
                int vz = MathHelper.floor(Math.sin(y * 0.35) * (rz + 1));
                BlockPos vp = new BlockPos(cx + vx, baseY + y, cz + vz);
                if (world.isValidForSetBlock(vp)) world.setBlockState(vp, Blocks.BLACKSTONE.getDefaultState(), 2);
            }
        }
        return true;
    }

    private static int findGroundSpawnY(ServerWorld world, int x, int z) {
        for (int offset = 0; offset <= 24; offset += 4) {
            for (int[] dir : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
                int cx = x + dir[0] * offset;
                int cz = z + dir[1] * offset;
                int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, cx, cz);
                if (y >= 60 && y <= 82) {
                    Block b = world.getBlockState(new BlockPos(cx, y - 1, cz)).getBlock();
                    if (b != Blocks.POLISHED_BLACKSTONE && b != Blocks.GRAY_CONCRETE && b != Blocks.CRIMSON_PLANKS && b != Blocks.QUARTZ_BLOCK && b != Blocks.SMOOTH_STONE) {
                        return y;
                    }
                }
            }
        }
        return 64;
    }

    public static void register() {
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.SURFACE_STRUCTURES, METRO_CITY_PLACED);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity p = handler.getPlayer();
            ServerWorld w = p.getServerWorld();
            int gy = w.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getBlockX(), p.getBlockZ());
            if (p.getY() > gy + 15 || p.getY() < gy - 5) p.teleport(w, p.getX(), gy + 1.0, p.getZ(), java.util.Set.of(), p.getYaw(), p.getPitch());
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 80 != 10) return;
            ServerWorld world = server.getOverworld();
            if (world == null) return;
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                if (world.getEntitiesByClass(MindFlayerColossusEntity.class, p.getBoundingBox().expand(220.0), e -> e.isAlive()).isEmpty()) {
                    int sx = p.getBlockX() + 95, sz = p.getBlockZ() - 95;
                    int sy = findGroundSpawnY(world, sx, sz);
                    MindFlayerColossusEntity mf = new MindFlayerColossusEntity(ModEntities.MIND_FLAYER, world);
                    mf.refreshPositionAndAngles(sx + 0.5, sy, sz + 0.5, 0f, 0f);
                    world.spawnEntity(mf);
                }
                int regionX = Math.floorDiv(p.getBlockX(), 256), regionZ = Math.floorDiv(p.getBlockZ(), 256);
                int bossType = Math.abs(regionX * 31 + regionZ * 17) % 3;
                boolean hasActiveBoss = !world.getEntitiesByClass(net.minecraft.entity.mob.HostileEntity.class, p.getBoundingBox().expand(190.0),
                    e -> e.isAlive() && (e instanceof DemogorgonBossEntity || e instanceof VecnaBossEntity || e instanceof MeatFlayerBossEntity)).isEmpty();
                if (!hasActiveBoss) {
                    int bx = regionX * 256 + 128, bz = regionZ * 256 + 128;
                    if (Math.hypot(bx - p.getBlockX(), bz - p.getBlockZ()) <= 96.0) {
                        int by = findGroundSpawnY(world, bx, bz);
                        var boss = switch (bossType) {
                            case 0 -> new DemogorgonBossEntity(ModEntities.DEMOGORGON_BOSS, world);
                            case 1 -> new VecnaBossEntity(ModEntities.VECNA_BOSS, world);
                            default -> new MeatFlayerBossEntity(ModEntities.MEAT_FLAYER, world);
                        };
                        boss.refreshPositionAndAngles(bx + 0.5, by, bz + 0.5, 0f, 0f);
                        world.spawnEntity(boss);
                    }
                }
                if (world.getEntitiesByClass(RiftPortalEntity.class, p.getBoundingBox().expand(96.0), e -> e.isAlive()).size() < 4) {
                    int px = p.getBlockX() + (world.random.nextBoolean() ? 22 : -22), pz = p.getBlockZ() + (world.random.nextBoolean() ? 22 : -22);
                    int py = findGroundSpawnY(world, px, pz);
                    RiftPortalEntity gp = new RiftPortalEntity(ModEntities.RIFT_PORTAL, world);
                    gp.refreshPositionAndAngles(px + 0.5, py, pz + 0.5, 0f, 0f);
                    world.spawnEntity(gp);
                    RiftPortalEntity sp = new RiftPortalEntity(ModEntities.RIFT_PORTAL, world);
                    sp.refreshPositionAndAngles(px + 14.5, 173.0, pz + 14.5, 0f, 0f);
                    world.spawnEntity(sp);
                }
            }
        });
    }
}
