package io.github.santiagosantofimio.grimoria.spell;

import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import java.util.Optional;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

public final class HexMarkSpell extends Spell {

    public HexMarkSpell() {
        super(SpellDefaults.HEX_MARK);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        Optional<LivingEntity> found = Aim.target(level, caster, stats.range(), living -> Targeting.canHarm(caster, living));
        if (!found.isPresent()) {
            return CastResult.NO_EFFECT;
        }
        LivingEntity target = found.get();
        Combos.mark(target, (int) Math.round(GrimoriaConfig.get().comboMarkTicks() * power));
        Aim.line(level, ParticleTypes.WITCH, caster.getEyePosition(1.0F).add(0.0, -0.3, 0.0), Aim.middle(target));
        level.sendParticles(ParticleTypes.ENCHANT, target.getX(), target.getY() + target.getBbHeight() + 0.3, target.getZ(), 16, 0.3, 0.2, 0.3, 0.3);
        level.playSound(null, caster.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.8F, 1.4F);
        return CastResult.CAST;
    }
}
