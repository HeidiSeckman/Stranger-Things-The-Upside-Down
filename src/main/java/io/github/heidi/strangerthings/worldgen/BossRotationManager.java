package io.github.heidi.strangerthings.worldgen;

import io.github.heidi.strangerthings.block.ModBlocks;
import io.github.heidi.strangerthings.entity.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;
import org.joml.Vector3f;
import java.util.*;

public class BossRotationManager {
    public static final int ROTATION_TICKS = 288_000;
    private static final DustParticleEffect BEAM_RED = new DustParticleEffect(new Vector3f(0.96f, 0.08f, 0.18f), 3.2f);

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(BossRotationManager::tickServer);
    }

    private static BlockPos findDryGroundSpot(ServerWorld world, ServerPlayerEntity anchor) {
        for (int attempt = 0; attempt < 28; attempt++) {
            double angle = world.random.nextDouble() * Math.PI * 2.0;
            double dist = 52.0 + world.random.nextDouble() * 88.0;
            int sx = MathHelper.floor(anchor.getX() + Math.cos(angle) * dist);
            int sz = MathHelper.floor(anchor.getZ() + Math.sin(angle) * dist);
            world.getChunk(sx >> 4, sz >> 4);
            int sy = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, sx, sz);
            if (sy <= world.getSeaLevel()) continue;

            BlockPos feet = new BlockPos(sx, sy, sz);
            BlockPos below = feet.down();
            BlockState ground = world.getBlockState(below);
            if (ground.isAir() || ground.isOf(Blocks.WATER) || ground.isOf(Blocks.LAVA) || !ground.getFluidState().isEmpty()) {
                continue;
            }
            boolean isNaturalGround = ground.isIn(BlockTags.DIRT)
                || ground.isIn(BlockTags.SAND)
                || ground.isIn(BlockTags.BASE_STONE_OVERWORLD)
                || ground.isOf(ModBlocks.RIFT_CRUST_BLOCK)
                || ground.isOf(ModBlocks.RIFT_EMBER_BLOCK);
            if (!isNaturalGround) continue;
            if (!world.getBlockState(feet).isAir() || !world.getBlockState(feet.up()).isAir()) continue;
            return feet;
        }
        return null;
    }

    private static void tickServer(MinecraftServer server) {
        ServerWorld world = server.getWorld(World.OVERWORLD);
        if (world == null) return;
        List<ServerPlayerEntity> players = world.getPlayers();
        if (players.isEmpty()) return;

        RotationState state = RotationState.get(world);

        MindFlayerColossusEntity activeColossus = null;
        for (Entity e : world.iterateEntities()) {
            if (e instanceof MindFlayerColossusEntity m && m.isAlive()) {
                if (activeColossus == null) activeColossus = m;
                else m.discard();
            }
        }
        ServerPlayerEntity p0 = players.get(0);
        if (activeColossus != null && activeColossus.squaredDistanceTo(p0) > 220.0 * 220.0) {
            activeColossus.discard();
            activeColossus = null;
        }
        if (activeColossus == null) {
            double angle = world.random.nextDouble() * Math.PI * 2.0;
            int sx = MathHelper.floor(p0.getX() + Math.cos(angle) * 68.0);
            int sz = MathHelper.floor(p0.getZ() + Math.sin(angle) * 68.0);
            world.getChunk(sx >> 4, sz >> 4);
            int sy = Math.max(63, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, sx, sz));
            MindFlayerColossusEntity colossus = new MindFlayerColossusEntity(ModEntities.MIND_FLAYER, world);
            colossus.refreshPositionAndAngles(sx + 0.5, sy, sz + 0.5, 0f, 0f);
            world.spawnEntity(colossus);
        }

        for (Entity e : world.iterateEntities()) {
            if (isRotatingBoss(e) && e.isAlive()) {
                if (state.activeBossUuid == null || !e.getUuid().equals(state.activeBossUuid)) e.discard();
            }
        }

        state.remainingTicks--;
        Entity activeBoss = state.activeBossUuid != null ? world.getEntity(state.activeBossUuid) : null;

        if (state.remainingTicks <= 0) {
            if (activeBoss != null && activeBoss.isAlive()) activeBoss.discard();
            state.bossIndex = (state.bossIndex + 1) % 4;
            state.remainingTicks = ROTATION_TICKS;
            state.activeBossUuid = null;
            activeBoss = null;
            state.markDirty();
        }

        if (activeBoss == null || !activeBoss.isAlive()) {
            ServerPlayerEntity anchor = players.get(world.random.nextInt(players.size()));
            BlockPos spawnSpot = findDryGroundSpot(world, anchor);
            if (spawnSpot != null) {
                HostileEntity boss = createBossForIndex(state.bossIndex, world);
                boss.refreshPositionAndAngles(spawnSpot.getX() + 0.5, spawnSpot.getY(), spawnSpot.getZ() + 0.5, world.random.nextFloat() * 360f, 0f);
                boss.setPersistent();
                if (world.spawnEntity(boss)) {
                    state.activeBossUuid = boss.getUuid();
                    state.markDirty();
                    activeBoss = boss;
                    String bossName = getBossDisplayName(state.bossIndex);
                    for (ServerPlayerEntity p : players) {
                        p.sendMessage(Text.literal("\u00a74\u00a7l[UPSIDE DOWN] \u00a7c" + bossName + " has emerged on land for the next 4 hours!"), false);
                    }
                }
            }
        }

        if (activeBoss != null && activeBoss.isAlive()) {
            if (world.getTime() % 4 == 0) {
                double bx = activeBoss.getX(), bz = activeBoss.getZ(), startY = activeBoss.getY() + 2.5;
                for (double y = startY; y != startY + 94.5; y += 3.5) {
                    world.spawnParticles(BEAM_RED, bx, y, bz, 2, 0.15, 0.4, 0.15, 0.0);
                }
            }
            if (world.getTime() % 20 == 0) {
                int totalSec = Math.max(0, state.remainingTicks / 20);
                int hrs = totalSec / 3600, mins = (totalSec % 3600) / 60;
                String timeTag = hrs != 0 ? (hrs + "h " + mins + "m") : (mins + "m");
                activeBoss.setCustomName(Text.literal(getBossDisplayName(state.bossIndex) + " [" + timeTag + "]"));
                activeBoss.setCustomNameVisible(false);
            }
        }
        if (world.getTime() % 200 == 0) state.markDirty();
    }

    private static boolean isRotatingBoss(Entity e) {
        return e instanceof VecnaBossEntity || e instanceof DemogorgonBossEntity
            || e instanceof MeatFlayerBossEntity || e instanceof DemobatAlphaBossEntity;
    }

    @SuppressWarnings("unchecked")
    private static HostileEntity createBossForIndex(int idx, ServerWorld world) {
        return switch (idx % 4) {
            case 0 -> new VecnaBossEntity((EntityType) ModEntities.VECNA_BOSS, world);
            case 1 -> new DemogorgonBossEntity((EntityType) ModEntities.DEMOGORGON_BOSS, world);
            case 2 -> new MeatFlayerBossEntity((EntityType) ModEntities.MEAT_FLAYER, world);
            default -> new DemobatAlphaBossEntity((EntityType) ModEntities.DEMOBAT_ALPHA, world);
        };
    }

    private static String getBossDisplayName(int idx) {
        return switch (idx % 4) {
            case 0 -> "VECNA (001)";
            case 1 -> "DEMOGORGON";
            case 2 -> "MEAT FLAYER";
            default -> "DEMOBAT ALPHA";
        };
    }

    public static class RotationState extends PersistentState {
        public int bossIndex = 0;
        public int remainingTicks = ROTATION_TICKS;
        public UUID activeBossUuid = null;

        public static RotationState get(ServerWorld world) {
            return world.getPersistentStateManager().getOrCreate(
                new Type<>(RotationState::new, RotationState::fromNbt, null), "upside_down_boss_rotation");
        }

        public static RotationState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
            RotationState s = new RotationState();
            s.bossIndex = nbt.getInt("BossIndex");
            s.remainingTicks = nbt.contains("RemainingTicks") ? nbt.getInt("RemainingTicks") : ROTATION_TICKS;
            if (nbt.containsUuid("ActiveBossUuid")) s.activeBossUuid = nbt.getUuid("ActiveBossUuid");
            return s;
        }

        @Override
        public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
            nbt.putInt("BossIndex", bossIndex);
            nbt.putInt("RemainingTicks", remainingTicks);
            if (activeBossUuid != null) nbt.putUuid("ActiveBossUuid", activeBossUuid);
            return nbt;
        }
    }
}
