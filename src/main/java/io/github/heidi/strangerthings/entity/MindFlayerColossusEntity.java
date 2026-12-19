package io.github.heidi.strangerthings.entity;

import net.minecraft.entity.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.text.Text;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import org.joml.Vector3f;

public class MindFlayerColossusEntity extends PathAwareEntity {
    private static final DustParticleEffect SHADOW_RED = new DustParticleEffect(new Vector3f(0.95f, 0.12f, 0.22f), 3.6f);
    private static final DustParticleEffect ASH_TREMOR = new DustParticleEffect(new Vector3f(0.28f, 0.14f, 0.18f), 2.4f);
    private float roamAngle = 0.0f;
    private float turnRate = 0.008f;

    public MindFlayerColossusEntity(EntityType<? extends PathAwareEntity> t, World w) {
        super(t, w);
        this.ignoreCameraFrustum = true;
        this.noClip = true;
        this.setPersistent();
        this.roamAngle = w.random.nextFloat() * 6.283f;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return PathAwareEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 10000.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.35)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override public boolean isInvulnerableTo(DamageSource source) { return true; }
    @Override public boolean damage(DamageSource source, float amount) { return false; }
    @Override public boolean hasNoGravity() { return false; }
    @Override public boolean canImmediatelyDespawn(double distanceSquared) { return false; }

    @Override
    public void tick() {
        super.tick();
        this.setHealth(this.getMaxHealth());
        World w = this.getWorld();

        if (!w.isClient) {
            if (this.age % 200 == 0) {
                turnRate = (w.random.nextFloat() - 0.5f) * 0.020f;
            }
            roamAngle += turnRate;

            PlayerEntity nearest = w.getClosestPlayer(this, 300.0);
            if (nearest != null && this.squaredDistanceTo(nearest) > 160.0 * 160.0) {
                float toPlayer = (float) Math.atan2(nearest.getZ() - this.getZ(), nearest.getX() - this.getX());
                roamAngle = roamAngle + (float) Math.atan2(Math.sin(toPlayer - roamAngle), Math.cos(toPlayer - roamAngle)) * 0.06f;
            }

            double speed = 0.26;
            double vx = Math.cos(roamAngle) * speed;
            double vz = Math.sin(roamAngle) * speed;
            double nx = this.getX() + vx;
            double nz = this.getZ() + vz;

            int groundY = w.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MathHelper.floor(nx), MathHelper.floor(nz));
            double targetY = Math.max(63.0, groundY);
            // Smoothly step up/down terrain slopes without ever floating or jumping
            double ny = Math.abs(targetY - this.getY()) <= 3.0
                ? MathHelper.lerp(0.35, this.getY(), targetY)
                : targetY;

            float targetYaw = (float) Math.toDegrees(Math.atan2(-vx, vz));
            this.setYaw(targetYaw);
            this.bodyYaw = targetYaw;
            this.headYaw = targetYaw;
            this.setOnGround(true);
            this.setVelocity(vx, 0.0, vz);
            this.setPosition(nx, ny, nz);
        }

        if (w.isClient) {
            for (int i = 0; i != 14; i++) {
                double ox = (w.random.nextDouble() - 0.5) * 28.0;
                double oy = 6.0 + w.random.nextDouble() * 34.0;
                double oz = (w.random.nextDouble() - 0.5) * 28.0;
                w.addParticle(ParticleTypes.LARGE_SMOKE, this.getX() + ox, this.getY() + oy, this.getZ() + oz, 0.0, 0.04, 0.0);
                if (i % 2 == 0) w.addParticle(SHADOW_RED, this.getX() + ox, this.getY() + oy, this.getZ() + oz, 0.0, 0.02, 0.0);
            }
        } else if (w instanceof ServerWorld sw) {
            if (this.age % 22 == 0) {
                sw.spawnParticles(ASH_TREMOR, this.getX(), this.getY() + 0.3, this.getZ(), 35, 14.0, 0.2, 14.0, 0.08);
                for (ServerPlayerEntity p : sw.getPlayers()) {
                    double dist = p.distanceTo(this);
                    if (dist <= 95.0) {
                        float intensity = (float) Math.max(0.15, 1.0 - (dist / 95.0));
                        sw.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_WARDEN_STEP, SoundCategory.HOSTILE, 2.5f * intensity, 0.45f);
                        sw.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_RAVAGER_STEP, SoundCategory.HOSTILE, 1.8f * intensity, 0.5f);
                        p.addVelocity((sw.random.nextDouble() - 0.5) * 0.14 * intensity, 0.08 * intensity, (sw.random.nextDouble() - 0.5) * 0.14 * intensity);
                        p.velocityModified = true;
                        if (dist <= 60.0 && !p.isCreative() && !p.isSpectator()) {
                            if (!sw.isSkyVisible(p.getBlockPos().up())) {
                                p.sendMessage(Text.literal("\u00a77[The ground shakes... Stay hidden under cover until it passes]"), true);
                            } else {
                                p.sendMessage(Text.literal("\u00a7c\u00a7lTHE COLOSSUS SEES YOU! HIDE INDOORS OR UNDER TREES!"), true);
                            }
                        }
                    }
                }
            }
            if (this.age % 48 == 0) {
                for (PlayerEntity p : sw.getEntitiesByClass(PlayerEntity.class, this.getBoundingBox().expand(60.0), e -> e.isAlive() && !e.isCreative() && !e.isSpectator())) {
                    if (sw.isSkyVisible(p.getBlockPos().up())) {
                        sw.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.HOSTILE, 1.6f, 0.6f);
                        p.damage(sw.getDamageSources().magic(), 6.0f);
                    }
                }
            }
        }
    }
}
