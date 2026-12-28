package io.github.santiagosantofimio.grimoria.entity;

import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarType;
import io.github.santiagosantofimio.grimoria.familiar.Familiars;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public abstract class Familiar extends PathfinderMob {

    private static final int HEAL_INTERVAL = 40;

    private final FamiliarType kind;
    private UUID owner;
    private int rank = 1;
    private int boostTicks;

    protected Familiar(EntityType<? extends Familiar> type, Level level, FamiliarType kind) {
        super(type, level);
        this.kind = kind;
        this.xpReward = 0;
    }

    public FamiliarType kind() {
        return kind;
    }

    public int rank() {
        return rank;
    }

    public boolean isBoosted() {
        return boostTicks > 0;
    }

    public boolean isOwnedBy(UUID id) {
        return id.equals(owner);
    }

    public ServerPlayer keeper() {
        return owner != null && level() instanceof ServerLevel level ? level.getServer().getPlayerList().getPlayer(owner) : null;
    }

    public void accompany(ServerPlayer player, int startingRank) {
        owner = player.getUUID();
        rank = startingRank;
        resize();
        setHealth(getMaxHealth());
    }

    public void applyLevel(int newRank) {
        float before = getMaxHealth();
        rank = newRank;
        resize();
        setHealth(Math.min(getMaxHealth(), getHealth() + Math.max(0.0F, getMaxHealth() - before)));
    }

    private void resize() {
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.max(1.0, GrimoriaConfig.get().familiar(kind, "health", rank)));
    }

    public void boost(int ticks) {
        boostTicks = Math.max(boostTicks, ticks);
        setHealth(getMaxHealth());
        if (level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight() + 0.2, getZ(), 6, 0.3, 0.2, 0.3, 0.0);
            level.playSound(null, blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.4F, 1.8F);
        }
    }

    public abstract void joinOwner(ServerPlayer player);

    protected abstract void assist(ServerLevel level, ServerPlayer player);

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        ServerPlayer player = keeper();
        if (player == null || !player.isAlive() || player.level() != level()) {
            discard();
            return;
        }
        if (boostTicks == 1) {
            Familiars.onBoostChanged(player, () -> boostTicks = 0);
        } else if (boostTicks > 1) {
            boostTicks--;
        }
        if (tickCount % HEAL_INTERVAL == 0) {
            heal(1.0F);
        }
        assist(level, player);
    }

    protected boolean mayAttack(Mob mob, ServerPlayer player) {
        if (!(mob instanceof Enemy) || !mob.isAlive() || mob instanceof Archivist archivist && !archivist.isAwake()) {
            return false;
        }
        LivingEntity target = mob.getTarget();
        return !(mob instanceof NeutralMob) || target == player || target == this;
    }

    protected static void withoutShielding(LivingEntity target, Runnable hit) {
        int before = target.damageCooldownTime;
        hit.run();
        target.damageCooldownTime = before;
    }

    protected void steer(Vec3 goal, double speed) {
        Vec3 path = goal.subtract(position());
        Vec3 wanted = path.lengthSqr() < 0.04 ? Vec3.ZERO : path.normalize().scale(Math.min(speed, path.length() * 0.3));
        setDeltaMovement(getDeltaMovement().scale(0.7).add(wanted.scale(0.3)));
        if (path.horizontalDistanceSqr() > 0.05) {
            setYRot((float) Math.toDegrees(Math.atan2(path.z, path.x)) - 90.0F);
        }
    }

    protected Vec3 besideOwner(LivingEntity player, double pace, double distance, double rise) {
        double angle = tickCount * pace;
        return player.position().add(Math.cos(angle) * distance, player.getBbHeight() + rise, Math.sin(angle) * distance);
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        if (super.isInvulnerableTo(level, source)) {
            return true;
        }
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker == null || attacker.getUUID().equals(owner)) {
            return true;
        }
        return attacker instanceof Player && !GrimoriaConfig.get().spellsDamagePlayers();
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide()) {
            Familiars.onFallen(this);
        }
    }

    @Override
    protected boolean shouldDropLoot(ServerLevel level) {
        return false;
    }

    @Override
    public boolean shouldDropExperience() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }
}
