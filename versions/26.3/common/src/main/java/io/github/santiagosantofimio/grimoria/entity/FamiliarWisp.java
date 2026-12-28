package io.github.santiagosantofimio.grimoria.entity;

import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarLevels;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarType;
import io.github.santiagosantofimio.grimoria.spell.Aim;
import io.github.santiagosantofimio.grimoria.spell.Combos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

public class FamiliarWisp extends Familiar {

    private int attackDelay;
    private int markDelay;

    public FamiliarWisp(EntityType<? extends FamiliarWisp> type, Level level) {
        super(type, level, FamiliarType.WISP);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 12.0);
    }

    @Override
    public void joinOwner(ServerPlayer player) {
        Vec3 spot = besideOwner(player, 0.04, 1.2, 0.2);
        snapTo(spot.x, spot.y, spot.z, player.getYRot(), 0.0F);
        setDeltaMovement(Vec3.ZERO);
    }

    @Override
    protected void assist(ServerLevel level, ServerPlayer player) {
        noPhysics = distanceToSqr(player) > 64.0;
        steer(besideOwner(player, 0.04, 1.8, 0.7), 0.45);
        markDelay = Math.max(0, markDelay - 1);
        attackDelay -= isBoosted() ? 2 : 1;
        if (attackDelay <= 0 && zap(level, player)) {
            attackDelay = Math.max(1, (int) Math.round(GrimoriaConfig.get().familiar(kind(), "attackSeconds") * 20.0));
        }
    }

    private boolean zap(ServerLevel level, ServerPlayer player) {
        double range = GrimoriaConfig.get().familiar(kind(), "range");
        Mob target = level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(range),
                        mob -> mayAttack(mob, player) && distanceToSqr(mob) <= range * range && hasLineOfSight(mob))
                .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (target == null) {
            attackDelay = 5;
            return false;
        }
        Aim.line(level, ParticleTypes.SOUL_FIRE_FLAME, Aim.middle(this), Aim.middle(target));
        float damage = (float) GrimoriaConfig.get().familiar(kind(), "damage", rank());
        withoutShielding(target, () -> target.hurt(level.damageSources().indirectMagic(this, player), damage));
        level.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.5F, 1.8F);
        if (rank() >= FamiliarLevels.MAX_LEVEL && markDelay == 0 && target.isAlive()) {
            Combos.mark(target, GrimoriaConfig.get().comboMarkTicks());
            markDelay = (int) Math.round(GrimoriaConfig.get().familiar(kind(), "markSeconds") * 20.0);
            level.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + target.getBbHeight() + 0.3, target.getZ(), 10, 0.2, 0.1, 0.2, 0.0);
        }
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide() && random.nextInt(10) == 0) {
            level().addParticle(ParticleTypes.END_ROD, getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0.0, -0.01, 0.0);
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ALLAY_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ALLAY_DEATH;
    }
}
