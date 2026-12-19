package io.github.heidi.strangerthings.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import org.joml.Vector3f;
import java.util.List;
import java.util.Set;

public class RiftPortalEntity extends Entity {
    private static final DustParticleEffect CRIMSON_DUST =
        new DustParticleEffect(new Vector3f(0.94f, 0.27f, 0.27f), 1.45f);
    private static final DustParticleEffect WHITE_HOT_DUST =
        new DustParticleEffect(new Vector3f(0.996f, 0.792f, 0.792f), 1.05f);

    public RiftPortalEntity(EntityType<?> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setInvulnerable(true);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {}

    @Override
    public boolean isPushable() { return false; }

    @Override
    public boolean canHit() { return false; }

    @Override
    public void tick() {
        super.tick();
        World world = this.getWorld();
        if (world.isClient) {
            double cx = this.getX();
            double cy = this.getY() + this.getHeight() * 0.5;
            double cz = this.getZ();
            for (int i = 0; i < 6; i++) {
                double angle = (this.age * 0.14) + (i * Math.PI / 3.0) + world.random.nextDouble() * 0.4;
                double radius = 0.4 + world.random.nextDouble() * 1.45;
                double px = cx + Math.cos(angle) * radius;
                double py = cy + Math.sin(angle * 1.3) * 1.65;
                double pz = cz + Math.sin(angle) * radius;
                world.addParticle(CRIMSON_DUST, px, py, pz, -Math.sin(angle) * 0.04, 0.015, Math.cos(angle) * 0.04);
                if (i % 2 == 0) {
                    world.addParticle(ParticleTypes.CRIMSON_SPORE, px, py, pz, 0.0, 0.02, 0.0);
                    world.addParticle(ParticleTypes.WHITE_ASH, px, py, pz, 0.0, -0.015, 0.0);
                } else {
                    world.addParticle(WHITE_HOT_DUST, cx + (world.random.nextDouble() - 0.5) * 0.7,
                        cy + (world.random.nextDouble() - 0.5) * 1.8, cz + (world.random.nextDouble() - 0.5) * 0.7, 0.0, 0.01, 0.0);
                }
            }
        } else {
            if (this.age % 45 == 0) {
                world.playSound(null, this.getBlockPos(), SoundEvents.BLOCK_PORTAL_AMBIENT, SoundCategory.AMBIENT, 0.75f, 0.55f);
            }
            if (this.age % 10 == 0 && world instanceof ServerWorld serverWorld) {
                Box triggerBox = this.getBoundingBox().expand(-0.25, -0.25, -0.25);
                List<LivingEntity> entities = world.getEntitiesByClass(LivingEntity.class, triggerBox, e -> e.isAlive() && e.getPortalCooldown() <= 0);
                for (LivingEntity target : entities) {
                    target.setPortalCooldown(100);
                    Vec3d push = target.getPos().subtract(this.getPos()).normalize();
                    if (push.lengthSquared() < 0.01) push = new Vec3d(1, 0, 0);
                    double destX = target.getX() + (world.random.nextBoolean() ? 1 : -1) * (24 + world.random.nextInt(24));
                    double destZ = target.getZ() + (world.random.nextBoolean() ? 1 : -1) * (24 + world.random.nextInt(24));
                    int destY = serverWorld.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) destX, (int) destZ);
                    serverWorld.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.HOSTILE, 1.0f, 0.6f);
                    serverWorld.spawnParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 1.8, this.getZ(), 2, 0.3, 0.3, 0.3, 0.0);
                    target.teleport(serverWorld, destX, destY + 1.0, destZ, Set.of(), target.getYaw(), target.getPitch());
                    target.addVelocity(push.x * 0.6, 0.35, push.z * 0.6);
                    target.velocityModified = true;
                }
            }
        }
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {}

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {}
}
