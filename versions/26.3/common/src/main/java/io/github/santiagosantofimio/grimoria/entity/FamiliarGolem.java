package io.github.santiagosantofimio.grimoria.entity;

import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarLevels;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarType;
import io.github.santiagosantofimio.grimoria.familiar.Familiars;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FamiliarGolem extends Familiar {

    private static final int TAUNT_INTERVAL = 10;
    private static final double GUARD_RANGE = 14.0;
    private static final double FOLLOW_START = 4.0;
    private static final double FOLLOW_STOP = 2.5;
    private static final float UNKNOWN_HEALTH = -1.0F;

    private float ownerHealth = UNKNOWN_HEALTH;

    public FamiliarGolem(EntityType<? extends FamiliarGolem> type, Level level) {
        super(type, level, FamiliarType.GOLEM);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
    }

    @Override
    public void joinOwner(ServerPlayer player) {
        Vec3 spot = freeSpotNear(player);
        snapTo(spot.x, spot.y, spot.z, player.getYRot(), 0.0F);
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        fallDistance = 0.0F;
    }

    private Vec3 freeSpotNear(ServerPlayer player) {
        BlockPos center = player.blockPosition();
        for (BlockPos pos : BlockPos.withinBoxByManhattanDistance(center, 2, 1, 2)) {
            Vec3 spot = Vec3.atBottomCenterOf(pos);
            AABB body = getType().getDimensions().makeBoundingBox(spot);
            boolean standing = player.level().getBlockState(pos.below()).isFaceSturdy(player.level(), pos.below(), Direction.UP);
            if (standing && spot.distanceToSqr(player.position()) > 1.0 && player.level().noCollision(this, body)) {
                return spot;
            }
        }
        return player.position();
    }

    @Override
    protected void assist(ServerLevel level, ServerPlayer player) {
        shareDamage(level, player);
        if (isRemoved() || !isAlive()) {
            return;
        }
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(isBoosted() ? 0.42 : 0.3);
        if (tickCount % TAUNT_INTERVAL == 0) {
            taunt(level, player);
            chooseTarget(level, player);
        }
        if (getTarget() == null) {
            follow(player);
        }
    }

    private void shareDamage(ServerLevel level, ServerPlayer player) {
        float health = player.getHealth();
        double range = GrimoriaConfig.get().familiar(kind(), "sharedDamageRange");
        if (ownerHealth > health && rank() >= FamiliarLevels.MAX_LEVEL && distanceToSqr(player) <= range * range) {
            float shared = (ownerHealth - health) * (float) Math.min(1.0, GrimoriaConfig.get().familiar(kind(), "sharedDamage"));
            player.heal(shared);
            level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, getX(), getY() + getBbHeight(), getZ(), 2, 0.2, 0.1, 0.2, 0.0);
            level.playSound(null, blockPosition(), SoundEvents.IRON_GOLEM_HURT, SoundSource.PLAYERS, 0.5F, 1.6F);
            if (getHealth() > shared) {
                setHealth(getHealth() - shared);
            } else {
                kill(level);
            }
        }
        ownerHealth = player.getHealth();
    }

    private void taunt(ServerLevel level, ServerPlayer player) {
        double range = GrimoriaConfig.get().familiar(kind(), "tauntRange");
        for (Mob mob : level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(range), mob -> mob.getTarget() == player && mayAttack(mob, player))) {
            if (!isBoss(mob) && distanceToSqr(mob) <= range * range) {
                mob.setTarget(this);
            }
        }
    }

    private static boolean isBoss(Mob mob) {
        return mob instanceof Archivist || mob instanceof GrimoireWarden || mob instanceof WitherBoss;
    }

    private void chooseTarget(ServerLevel level, ServerPlayer player) {
        LivingEntity current = getTarget();
        if (current instanceof Mob mob && mayAttack(mob, player) && mob.distanceToSqr(player) <= GUARD_RANGE * GUARD_RANGE) {
            return;
        }
        Mob next = level.getNearestEntity(level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(GUARD_RANGE), mob -> threatens(mob, player)),
                TargetingConditions.forCombat().range(GUARD_RANGE), this, getX(), getY(), getZ());
        setTarget(next);
    }

    private boolean threatens(Mob mob, ServerPlayer player) {
        return mayAttack(mob, player) && (mob.getTarget() == this || mob.getTarget() == player || player.getLastHurtMob() == mob);
    }

    private void follow(ServerPlayer player) {
        double distance = distanceToSqr(player);
        if (distance < FOLLOW_STOP * FOLLOW_STOP) {
            getNavigation().stop();
        } else if (distance > FOLLOW_START * FOLLOW_START && tickCount % 10 == 0) {
            getNavigation().moveTo(player, distance > 100.0 ? 1.5 : 1.1);
        }
        getLookControl().setLookAt(player, 10.0F, 40.0F);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        ServerPlayer player = keeper();
        return player != null && target instanceof Mob mob && mayAttack(mob, player);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        ServerPlayer player = keeper();
        if (player == null || !(target instanceof LivingEntity living) || !canAttack(living)) {
            return false;
        }
        living.setLastHurtByPlayer(player, 100);
        swingForAttack(InteractionHand.MAIN_HAND);
        float damage = (float) GrimoriaConfig.get().familiar(kind(), "damage") * (isBoosted() ? 1.5F : 1.0F);
        boolean[] landed = new boolean[1];
        withoutShielding(living, () -> landed[0] = living.hurtServer(level, damageSources().mobAttack(this), damage));
        if (landed[0] && rank() >= 2) {
            int ticks = (int) Math.round(GrimoriaConfig.get().familiar(kind(), "slowSeconds") * 20.0);
            living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, ticks, 0), this);
        }
        return landed[0];
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity victim, DamageSource source) {
        ServerPlayer player = keeper();
        if (player != null && victim instanceof Enemy) {
            Familiars.addPoints(player, 1);
        }
        return super.killedEntity(level, victim, source);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.6F;
    }
}
