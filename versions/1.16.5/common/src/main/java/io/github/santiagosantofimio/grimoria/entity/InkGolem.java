package io.github.santiagosantofimio.grimoria.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class InkGolem extends Monster {

    private static final int SLOW_TICKS = 80;
    private static final int PUDDLE_LIFE = 120;
    private static final int PUDDLE_SPACING = 12;
    private static final int PUDDLE_LIMIT = 6;
    private static final double PUDDLE_RADIUS = 1.3;

    private static final class Puddle {
        final Vec3 center;
        int life = PUDDLE_LIFE;

        Puddle(Vec3 center) {
            this.center = center;
        }
    }

    private final List<Puddle> puddles = new ArrayList<>();

    public InkGolem(EntityType<? extends InkGolem> type, Level level) {
        super(type, level);
        xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity) {
            LivingEntity living = (LivingEntity) target;
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOW_TICKS, 1));
        }
        return hit;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) this.level;
        if (tickCount % PUDDLE_SPACING == 0 && (getDeltaMovement().x * getDeltaMovement().x + getDeltaMovement().z * getDeltaMovement().z) > 1.0E-4 && onGround && puddles.size() < PUDDLE_LIMIT) {
            puddles.add(new Puddle(position()));
        }
        Iterator<Puddle> iterator = puddles.iterator();
        while (iterator.hasNext()) {
            Puddle puddle = iterator.next();
            if (--puddle.life <= 0) {
                iterator.remove();
                continue;
            }
            if (puddle.life % 10 == 0) {
                level.sendParticles(ParticleTypes.SQUID_INK, puddle.center.x, puddle.center.y + 0.05, puddle.center.z, 2, PUDDLE_RADIUS * 0.4, 0.0, PUDDLE_RADIUS * 0.4, 0.0);
            }
            if (puddle.life % 5 == 0) {
                for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0).move(puddle.center.subtract(position())).inflate(PUDDLE_RADIUS, 0.5, PUDDLE_RADIUS), e -> e != this && !(e instanceof InkGolem))) {
                    victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0, false, true));
                }
            }
        }
    }

    public int puddleCount() {
        return puddles.size();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.IRON_GOLEM_STEP, 0.8F, 0.6F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }
}
