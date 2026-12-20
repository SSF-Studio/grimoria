package io.github.santiagosantofimio.grimoria.spell;

import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

public final class ArcanePulseSpell extends Spell {

    private static final int MAX_TARGETS = 8;
    private static final int GLOW_TICKS = 100;
    private static final int RING_POINTS = 32;

    public ArcanePulseSpell() {
        super(SpellDefaults.ARCANE_PULSE);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        double radius = stats.range();
        AABB area = caster.getBoundingBox().inflate(radius, 2.0, radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                living -> living.isAlive() && Targeting.canHarm(caster, living) && living.distanceTo(caster) <= radius);
        if (targets.isEmpty()) {
            return CastResult.NO_EFFECT;
        }
        targets.sort(Comparator.comparingDouble(living -> living.distanceToSqr(caster)));
        for (LivingEntity target : targets.subList(0, Math.min(MAX_TARGETS, targets.size()))) {
            Combos.strike(caster, level, target, (float) power, Element.ARCANE);
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW_TICKS, 0));
        }
        for (int i = 0; i < RING_POINTS; i++) {
            double angle = 2.0 * Math.PI * i / RING_POINTS;
            level.sendParticles(ParticleTypes.WITCH, caster.getX() + Math.cos(angle) * radius, caster.getY() + 0.3, caster.getZ() + Math.sin(angle) * radius, 1, 0.0, 0.1, 0.0, 0.02);
        }
        level.playSound(null, caster.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 1.1F);
        return CastResult.CAST;
    }
}
