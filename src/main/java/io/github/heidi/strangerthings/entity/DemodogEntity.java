package io.github.heidi.strangerthings.entity;

import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@SuppressWarnings({"unchecked", "rawtypes"})
public class DemodogEntity extends HostileEntity {
    private BlockPos homePos = null;
    public DemodogEntity(EntityType t, World w) { super(t, w); }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 36.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.38)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 7.0)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new PounceAtTargetGoal(this, 0.45f));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.25, false));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal(this, PlayerEntity.class, true));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (!(this.getWorld() instanceof ServerWorld)) return;
        if (this.homePos == null) this.homePos = this.getBlockPos();
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.squaredDistanceTo(target) > 400.0 || this.getBlockPos().getSquaredDistance(this.homePos) > 784.0) {
            this.setTarget(null);
            if (this.getBlockPos().getSquaredDistance(this.homePos) > 12.0) {
                this.getNavigation().startMovingTo(this.homePos.getX() + 0.5, this.homePos.getY(), this.homePos.getZ() + 0.5, 0.9);
            }
        }
    }
}
