package io.github.santiagosantofimio.grimoria.spell;

import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class EmberBurstSpell extends Spell {

    private static final double RADIUS = 3.0;
    private static final int MAX_TARGETS = 8;
    private static final float BURN_SECONDS = 3.0F;
    private static final int RING_POINTS = 24;

    public EmberBurstSpell() {
        super(SpellDefaults.EMBER_BURST);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        Optional<Vec3> center = impact(caster, level, stats.range());
        if (!center.isPresent()) {
            return CastResult.NO_EFFECT;
        }
        Vec3 point = center.get();
        AABB area = new AABB(point, point).inflate(RADIUS);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                living -> living.isAlive() && Targeting.canHarm(caster, living) && living.distanceToSqr(point) <= RADIUS * RADIUS);
        targets.sort(Comparator.comparingDouble(living -> living.distanceToSqr(point)));
        for (LivingEntity target : targets.subList(0, Math.min(MAX_TARGETS, targets.size()))) {
            Combos.strike(caster, level, target, (float) power, Element.FIRE);
            target.setSecondsOnFire((int) BURN_SECONDS);
        }
        Aim.line(level, ParticleTypes.FLAME, caster.getEyePosition(1.0F).add(0.0, -0.3, 0.0), point);
        for (int i = 0; i < RING_POINTS; i++) {
            double angle = 2.0 * Math.PI * i / RING_POINTS;
            level.sendParticles(ParticleTypes.FLAME, point.x + Math.cos(angle) * RADIUS, point.y + 0.2, point.z + Math.sin(angle) * RADIUS, 1, 0.0, 0.1, 0.0, 0.02);
        }
        level.sendParticles(ParticleTypes.LAVA, point.x, point.y + 0.3, point.z, 10, 0.6, 0.3, 0.6, 0.0);
        level.playSound(null, caster.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0F, 0.7F);
        return CastResult.CAST;
    }

    private static Optional<Vec3> impact(ServerPlayer caster, ServerLevel level, double range) {
        Optional<LivingEntity> target = Aim.target(level, caster, range, living -> Targeting.canHarm(caster, living));
        if (target.isPresent()) {
            return Optional.of(Aim.middle(target.get()));
        }
        Vec3 eye = caster.getEyePosition(1.0F);
        Vec3 farPoint = eye.add(caster.getLookAngle().scale(range));
        HitResult hit = level.clip(new ClipContext(eye, farPoint, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        return hit.getType() == HitResult.Type.MISS ? Optional.empty() : Optional.of(hit.getLocation());
    }
}
