package io.github.santiagosantofimio.grimoria.spell;

import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import java.util.Optional;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public final class IceLanceSpell extends Spell {

    private static final int SLOW_TICKS = 60;

    public IceLanceSpell() {
        super(SpellDefaults.ICE_LANCE);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        Optional<LivingEntity> found = Aim.target(level, caster, stats.range(), living -> Targeting.canHarm(caster, living));
        if (!found.isPresent()) {
            return CastResult.NO_EFFECT;
        }
        LivingEntity target = found.get();
        Aim.line(level, ParticleTypes.ITEM_SNOWBALL, caster.getEyePosition(1.0F).add(0.0, -0.3, 0.0), Aim.middle(target));
        Combos.strike(caster, level, target, (float) power, Element.FROST);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOW_TICKS, 0));
        Combos.chill(target, GrimoriaConfig.get().comboChillTicks());
        level.playSound(null, caster.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 1.3F);
        return CastResult.CAST;
    }
}
