package io.github.santiagosantofimio.grimoria.entity;

import io.github.santiagosantofimio.grimoria.spell.Aim;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class WanderingTome extends Monster {

    private static final double SIGHT = 16.0;
    private static final double ORBIT = 3.5;
    private static final int SHOT_INTERVAL = 45;
    private static final float SHOT_DAMAGE = 2.0F;

    public WanderingTome(EntityType<? extends WanderingTome> type, Level level) {
        super(type, level);
        setNoGravity(true);
        xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 6.0)
                .add(Attributes.FOLLOW_RANGE, SIGHT);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) this.level;
        Player target = level.getNearestPlayer(this, SIGHT);
        if (target == null || target.isCreative() || target.isSpectator() || !target.isAlive()) {
            setTarget(null);
            drift();
            return;
        }
        setTarget(target);
        double angle = tickCount * 0.06 + getId();
        Vec3 goal = target.position().add(Math.cos(angle) * ORBIT, target.getBbHeight() + 0.6 + Math.sin(tickCount * 0.1) * 0.4, Math.sin(angle) * ORBIT);
        steer(goal, 0.28);
        if ((tickCount + getId()) % SHOT_INTERVAL == 0 && hasLineOfSight(target)) {
            shoot(level, target);
        }
    }

    public void shoot(ServerLevel level, Player target) {
        Aim.line(level, ParticleTypes.WITCH, Aim.middle(this), Aim.middle(target));
        target.hurt(DamageSource.indirectMagic(this, this), SHOT_DAMAGE);
        playSound(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.5F);
    }

    private void drift() {
        if (tickCount % 40 == 0) {
            BlockPos below = blockPosition().below(3);
            double lift = this.level.getBlockState(below).isAir() ? -1.0 : 0.6;
            Vec3 goal = position().add(random.nextInt(7) - 3, lift * random.nextDouble(), random.nextInt(7) - 3);
            steer(goal, 0.1);
        } else {
            setDeltaMovement(getDeltaMovement().scale(0.9));
        }
    }

    private void steer(Vec3 goal, double speed) {
        Vec3 path = goal.subtract(position());
        Vec3 wanted = path.lengthSqr() < 0.04 ? Vec3.ZERO : path.normalize().scale(Math.min(speed, path.length() * 0.3));
        setDeltaMovement(getDeltaMovement().scale(0.7).add(wanted.scale(0.3)));
        if (path.horizontalDistanceSqr() > 0.05) {
            setYRot((float) Math.toDegrees(Math.atan2(path.z, path.x)) - 90.0F);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level.isClientSide && random.nextInt(12) == 0) {
            this.level.addParticle(ParticleTypes.ENCHANT, getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0.0, 0.02, 0.0);
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BOOK_PAGE_TURN;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BOOK_PUT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BOOK_PUT;
    }
}
