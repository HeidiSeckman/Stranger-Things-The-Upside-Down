package io.github.heidi.strangerthings.entity;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import org.joml.Vector3f;

@SuppressWarnings({"unchecked", "rawtypes"})
public class VecnaBossEntity extends HostileEntity {
    private static final DustParticleEffect RED = new DustParticleEffect(new Vector3f(0.95f, 0.12f, 0.25f), 2.2f);
    private BlockPos homePos = null;
    private int cd = 0;
    public VecnaBossEntity(EntityType t, World w) { super(t, w); this.experiencePoints = 250; }
    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 280.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 12.0)
            .add(EntityAttributes.GENERIC_ARMOR, 8.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9);
    }
    @Override protected void initGoals() {
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.15, true));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal(this, PlayerEntity.class, true));
    }
    @Override protected void mobTick() {
        super.mobTick();
        if (!(this.getWorld() instanceof ServerWorld sw)) return;
        if (this.homePos == null) this.homePos = this.getBlockPos();
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive() || this.squaredDistanceTo(t) > 576.0 || this.getBlockPos().getSquaredDistance(this.homePos) > 1024.0) {
            this.setTarget(null);
            if (this.getBlockPos().getSquaredDistance(this.homePos) > 20.0)
                this.getNavigation().startMovingTo(this.homePos.getX() + 0.5, this.homePos.getY(), this.homePos.getZ() + 0.5, 0.9);
            return;
        }
        if (cd > 0) cd--;
        if (cd == 0 && 324.0 >= this.squaredDistanceTo(t)) {
            cd = 75;
            sw.playSound(null, this.getBlockPos(), SoundEvents.BLOCK_BELL_RESONATE, SoundCategory.HOSTILE, 2.0f, 0.55f);
            sw.spawnParticles(RED, t.getX(), t.getY() + 1.2, t.getZ(), 40, 1.6, 1.2, 1.6, 0.05);
            Vec3d pull = this.getPos().subtract(t.getPos()).normalize();
            t.addVelocity(pull.x * 0.85, 0.55, pull.z * 0.85);
            t.velocityModified = true;
            t.damage(sw.getDamageSources().magic(), 6.0f);
        }
    }
}
