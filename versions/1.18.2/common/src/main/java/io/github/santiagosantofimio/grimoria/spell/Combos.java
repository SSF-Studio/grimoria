package io.github.santiagosantofimio.grimoria.spell;

import net.minecraft.world.damagesource.DamageSource;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.entity.Archivist;
import io.github.santiagosantofimio.grimoria.item.RelicType;
import io.github.santiagosantofimio.grimoria.item.Relics;
import io.github.santiagosantofimio.grimoria.mana.ManaPool;
import io.github.santiagosantofimio.grimoria.mana.ManaStorage;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

public final class Combos {

    public enum Kind {
        CONDUCTION("conduction", 1.6),
        FUSION("fusion", 1.4),
        THERMAL_SHOCK("thermal_shock", 1.4),
        SHATTER("shatter", 1.3),
        DETONATION("detonation", 1.35);

        private final String id;
        private final double multiplier;

        Kind(String id, double multiplier) {
            this.id = id;
            this.multiplier = multiplier;
        }

        public String id() {
            return id;
        }

        public double defaultMultiplier() {
            return multiplier;
        }
    }

    public static final int DEFAULT_CHILL_TICKS = 100;
    public static final int DEFAULT_MARK_TICKS = 200;
    public static final int DEFAULT_CONDUCTION_EXTRA_TARGETS = 2;

    private static final int PRUNE_THRESHOLD = 256;
    private static final Map<UUID, Long> CHILLED = new HashMap<>();
    private static final Map<UUID, Long> MARKED = new HashMap<>();

    private Combos() {
    }

    public static boolean isChilled(LivingEntity target) {
        return active(CHILLED, target);
    }

    public static boolean isMarked(LivingEntity target) {
        return active(MARKED, target);
    }

    public static void chill(LivingEntity target, int ticks) {
        put(CHILLED, target, ticks);
        target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() + 20));
    }

    public static void mark(LivingEntity target, int ticks) {
        put(MARKED, target, ticks);
    }

    public static void clear() {
        CHILLED.clear();
        MARKED.clear();
    }

    public static int conductionExtraTargets(LivingEntity first) {
        return isChilled(first) ? GrimoriaConfig.get().comboExtraTargets() : 0;
    }

    public static float strike(ServerPlayer caster, ServerLevel level, LivingEntity target, float base, Element element) {
        double multiplier = 1.0;
        boolean chilled = isChilled(target);
        if (chilled && element == Element.LIGHTNING) {
            multiplier *= GrimoriaConfig.get().comboMultiplier(Kind.CONDUCTION);
            announce(caster, Kind.CONDUCTION);
            spark(level, target, ParticleTypes.ELECTRIC_SPARK);
        }
        if (chilled && element == Element.FIRE) {
            multiplier *= GrimoriaConfig.get().comboMultiplier(Kind.FUSION);
            announce(caster, Kind.FUSION);
            CHILLED.remove(target.getUUID());
            target.setTicksFrozen(0);
            spark(level, target, ParticleTypes.CLOUD);
            level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.PLAYERS, 0.6F, 1.2F);
        }
        if (chilled && element == Element.FROST) {
            multiplier *= GrimoriaConfig.get().comboMultiplier(Kind.SHATTER);
            announce(caster, Kind.SHATTER);
            CHILLED.remove(target.getUUID());
            spark(level, target, ParticleTypes.SNOWFLAKE);
            level.playSound(null, target.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.7F, 1.4F);
        }
        if (element == Element.FROST && target.isOnFire()) {
            multiplier *= GrimoriaConfig.get().comboMultiplier(Kind.THERMAL_SHOCK);
            announce(caster, Kind.THERMAL_SHOCK);
            target.clearFire();
            spark(level, target, ParticleTypes.CLOUD);
            level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.PLAYERS, 0.6F, 0.8F);
        }
        if (isMarked(target)) {
            multiplier *= GrimoriaConfig.get().comboMultiplier(Kind.DETONATION);
            announce(caster, Kind.DETONATION);
            MARKED.remove(target.getUUID());
            spark(level, target, ParticleTypes.WITCH);
            level.playSound(null, target.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 0.6F);
        }
        if (multiplier != 1.0 && Relics.has(caster, RelicType.BOOKMARK)) {
            ManaPool pool = ManaStorage.get(level).poolOf(caster);
            pool.restore(GrimoriaConfig.get().bookmarkManaPerCombo());
            ManaSync.send(caster, pool);
        }
        float damage = (float) (base * multiplier);
        if (target instanceof Archivist boss) {
            damage *= (float) boss.shieldMultiplier(element);
            boss.beginSpellHit();
            target.hurt(DamageSource.indirectMagic(caster, caster), damage);
            boss.endSpellHit();
            return damage;
        }
        target.hurt(DamageSource.indirectMagic(caster, caster), damage);
        return damage;
    }

    public static void revealNearby(ServerPlayer caster, ServerLevel level) {
        double range = GrimoriaConfig.get().lensRange();
        int ticks = GrimoriaConfig.get().lensGlowTicks();
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(range), e -> e != caster && (isChilled(e) || isMarked(e)))) {
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0, false, false));
        }
    }

    private static void announce(ServerPlayer caster, Kind kind) {
        caster.displayClientMessage(new TranslatableComponent("combo.grimoria." + kind.id()).withStyle(ChatFormatting.GOLD), true);
    }

    private static void spark(ServerLevel level, LivingEntity target, ParticleOptions particle) {
        level.sendParticles(particle, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 12, 0.3, 0.4, 0.3, 0.05);
    }

    private static boolean active(Map<UUID, Long> map, LivingEntity target) {
        Long until = map.get(target.getUUID());
        if (until == null) {
            return false;
        }
        if (target.getLevel().getGameTime() >= until) {
            map.remove(target.getUUID());
            return false;
        }
        return true;
    }

    private static void put(Map<UUID, Long> map, LivingEntity target, int ticks) {
        long now = target.getLevel().getGameTime();
        if (map.size() >= PRUNE_THRESHOLD) {
            map.values().removeIf(until -> until <= now);
        }
        map.put(target.getUUID(), now + ticks);
    }
}
