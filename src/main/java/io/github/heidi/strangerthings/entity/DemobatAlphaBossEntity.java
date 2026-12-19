package io.github.heidi.strangerthings.entity;

import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import org.joml.Vector3f;

@SuppressWarnings({"unchecked", "rawtypes"})
public class DemobatAlphaBossEntity extends HostileEntity {
    private static final DustParticleEffect CRIMSON_SWARM = new DustParticleEffect(new Vector3f(0.92f, 0.10f, 0.18f), 2.0f);
    private BlockPos homePos = null;
    private int screechCd = 0;

    public DemobatAlphaBossEntity(EntityType t, World w) {
        super(t, w);
        this.experiencePoints = 250;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 240.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.36)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 11.0)
            .add(EntityAttributes.GENERIC_ARMOR, 6.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.85)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 113.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.3, true));
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 20.0f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal(this, PlayerEntity.class, true));
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, net.minecraft.entity.damage.DamageSource damageSource) {
        return false;
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (!(this.getWorld() instanceof ServerWorld sw)) return;
        if (this.homePos == null) this.homePos = this.getBlockPos();

        if (this.isOnGround()) {
            this.setVelocity(this.getVelocity().x, 0.35, this.getVelocity().z);
            this.velocityModified = true;
        }

        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive() || this.squaredDistanceTo(t) > 625.0 || this.getBlockPos().getSquaredDistance(this.homePos) > 1024.0) {
            this.setTarget(null);
            if (this.getBlockPos().getSquaredDistance(this.homePos) > 20.0) {
                this.getNavigation().startMovingTo(this.homePos.getX() + 0.5, this.homePos.getY(), this.homePos.getZ() + 0.5, 1.0);
            }
            return;
        }

        if (screechCd > 0) screechCd--;
        double distSq = this.squaredDistanceTo(t);

        if (this.age % 45 == 0 && distSq > 16.0 && distSq < 256.0) {
            Vec3d dir = t.getPos().add(0, 1.0, 0).subtract(this.getPos()).normalize();
            this.setVelocity(dir.x * 1.35, dir.y * 0.75 + 0.25, dir.z * 1.35);
            this.velocityModified = true;
        }

        if (screechCd == 0 && distSq <= 196.0) {
            screechCd = 85;
            sw.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_PHANTOM_AMBIENT, SoundCategory.HOSTILE, 2.2f, 0.5f);
            sw.spawnParticles(CRIMSON_SWARM, this.getX(), this.getY() + 1.4, this.getZ(), 50, 2.5, 1.5, 2.5, 0.08);
            t.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0));
            t.damage(sw.getDamageSources().mobAttack(this), 6.0f);
        }
    }
}
