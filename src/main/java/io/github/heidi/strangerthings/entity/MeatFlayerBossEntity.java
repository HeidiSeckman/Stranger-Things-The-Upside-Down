package io.github.heidi.strangerthings.entity;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@SuppressWarnings({"unchecked", "rawtypes"})
public class MeatFlayerBossEntity extends HostileEntity {
    private BlockPos homePos = null;
    public MeatFlayerBossEntity(EntityType t, World w) { super(t, w); this.experiencePoints = 300; }
    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 320.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14.0)
            .add(EntityAttributes.GENERIC_ARMOR, 8.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }
    @Override protected void initGoals() {
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.25, true));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal(this, PlayerEntity.class, true));
    }
    @Override protected void mobTick() {
        super.mobTick();
        if (!(this.getWorld() instanceof ServerWorld sw)) return;
        if (this.homePos == null) this.homePos = this.getBlockPos();
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive() || this.squaredDistanceTo(t) > 625.0 || this.getBlockPos().getSquaredDistance(this.homePos) > 1024.0) {
            this.setTarget(null);
            if (this.getBlockPos().getSquaredDistance(this.homePos) > 24.0)
                this.getNavigation().startMovingTo(this.homePos.getX() + 0.5, this.homePos.getY(), this.homePos.getZ() + 0.5, 0.9);
            return;
        }
        if (this.age % 50 == 0) {
            sw.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 1.5f, 0.6f);
            sw.spawnParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY() + 2.0, this.getZ(), 35, 2.5, 1.5, 2.5, 0.05);
        }
    }
}
