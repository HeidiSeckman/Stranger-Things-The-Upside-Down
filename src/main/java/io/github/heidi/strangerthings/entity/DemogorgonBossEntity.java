package io.github.heidi.strangerthings.entity;

import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import org.joml.Vector3f;

@SuppressWarnings({"unchecked", "rawtypes"})
public class DemogorgonBossEntity extends HostileEntity {
    private static final DustParticleEffect RIFT_DUST = new DustParticleEffect(new Vector3f(0.94f, 0.27f, 0.27f), 2.0f);
    private BlockPos homePos = null;
    private boolean phaseTwo = false;
    private int lungeCd = 0;

    public DemogorgonBossEntity(EntityType t, World w) {
        super(t, w);
        this.experiencePoints = 150;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 220.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 10.0)
            .add(EntityAttributes.GENERIC_ARMOR, 6.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.75)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 113.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 18.0f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal(this, PlayerEntity.class, true));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (!(this.getWorld() instanceof ServerWorld sw)) return;
        if (this.homePos == null) this.homePos = this.getBlockPos();

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.squaredDistanceTo(target) > 576.0 || this.getBlockPos().getSquaredDistance(this.homePos) > 1024.0) {
            this.setTarget(null);
            if (this.getBlockPos().getSquaredDistance(this.homePos) > 18.0) {
                this.getNavigation().startMovingTo(this.homePos.getX() + 0.5, this.homePos.getY(), this.homePos.getZ() + 0.5, 0.9);
            }
            return;
        }

        if (lungeCd > 0) lungeCd--;
        double distSq = this.squaredDistanceTo(target);
        if (lungeCd == 0 && distSq > 18.0 && 196.0 > distSq) {
            lungeCd = phaseTwo ? 65 : 95;
            sw.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_WARDEN_ROAR, SoundCategory.HOSTILE, 1.3f, 1.35f);
            Vec3d dir = target.getPos().subtract(this.getPos()).normalize();
            this.setVelocity(dir.x * 1.45, 0.42, dir.z * 1.45);
            this.velocityModified = true;
        }

        if (!phaseTwo && this.getMaxHealth() * 0.5f >= this.getHealth()) {
            phaseTwo = true;
            sw.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.HOSTILE, 1.2f, 0.8f);
            sw.spawnParticles(RIFT_DUST, this.getX(), this.getY() + 1.5, this.getZ(), 65, 3.2, 1.2, 3.2, 0.1);
            for (int i = 0; i != 3; i++) {
                DemodogEntity dog = new DemodogEntity(ModEntities.DEMODOG, sw);
                dog.refreshPositionAndAngles(this.getX() + (i - 1) * 2.2, this.getY(), this.getZ() + 2.0, this.getYaw(), 0f);
                sw.spawnEntity(dog);
            }
        }
    }
}
