package io.github.santiagosantofimio.grimoria.spell;

import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.familiar.Familiars;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.item.RelicType;
import io.github.santiagosantofimio.grimoria.item.Relics;
import io.github.santiagosantofimio.grimoria.item.CoreType;
import io.github.santiagosantofimio.grimoria.item.WandTier;
import io.github.santiagosantofimio.grimoria.mana.MageGear;
import io.github.santiagosantofimio.grimoria.mana.ManaPool;
import io.github.santiagosantofimio.grimoria.mana.ManaStorage;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import io.github.santiagosantofimio.grimoria.school.School;
import io.github.santiagosantofimio.grimoria.Feedback;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class SpellCaster {

    public static final int FAILED = -1;

    private SpellCaster() {
    }

    public static School.Modifiers schoolModifiers(SpellbookStorage book, ServerPlayer player, Spell spell) {
        School school = book.school(player);
        if (school == School.NONE || school != spell.school()) {
            return School.Modifiers.NEUTRAL;
        }
        return GrimoriaConfig.get().school(school);
    }

    public static int tryCast(ServerPlayer player, ServerLevel level, Spell spell, WandTier tier, CoreType core) {
        SpellbookStorage book = SpellbookStorage.get(level);
        if (!book.isLearned(player, spell.id())) {
            Feedback.fail(player, new TranslatableComponent("message.grimoria.not_learned", spell.coloredName()));
            return FAILED;
        }
        if (Censorship.isSilenced(player, spell.id(), level.getGameTime())) {
            Feedback.fail(player, new TranslatableComponent("message.grimoria.censored", spell.coloredName()));
            return FAILED;
        }
        CoreType.Stats modifiers = GrimoriaConfig.get().core(core);
        School.Modifiers school = schoolModifiers(book, player, spell);
        SpellStats base = spell.stats();
        SpellStats stats = new SpellStats(base.manaCost(), base.cooldownTicks(), base.power(), base.range() * modifiers.range() * school.range());
        int masteryLevel = book.level(player, spell.id());
        double favor = Familiars.costMultiplier(player);
        double cost = stats.manaCost() * tier.costMultiplier() * Mastery.costMultiplier(masteryLevel) * MageGear.costMultiplier(player) * modifiers.cost() * school.cost() * favor;
        ManaPool pool = ManaStorage.get(level).poolOf(player);
        if (pool.mana() < cost) {
            Feedback.fail(player, new TranslatableComponent("message.grimoria.no_mana", spell.coloredName(), (int) Math.ceil(cost), (int) pool.mana()));
            ManaSync.send(player, pool);
            return FAILED;
        }
        double power = stats.power() * tier.powerMultiplier() * Mastery.powerMultiplier(masteryLevel) * modifiers.power() * school.power();
        CastResult result = spell.cast(player, level, power, stats);
        if (result == CastResult.NO_EFFECT) {
            Feedback.fail(player, new TranslatableComponent("message.grimoria.no_effect." + spell.id(), spell.coloredName()));
            return FAILED;
        }
        pool.trySpend(cost, level.getGameTime());
        if (favor < 1.0) {
            Familiars.spendDiscount(player);
        }
        int uses = book.addUse(player, spell.id());
        int newLevel = Mastery.levelFor(uses);
        if (newLevel > masteryLevel) {
            Feedback.celebrate(player, new TranslatableComponent("message.grimoria.mastery_up", spell.coloredName(), newLevel));
        }
        ManaSync.send(player, pool);
        if (Relics.has(player, RelicType.LENS)) {
            Combos.revealNearby(player, level);
        }
        double quill = Relics.has(player, RelicType.QUILL) ? GrimoriaConfig.get().quillCooldownMultiplier() : 1.0;
        return Math.max(1, (int) Math.round(stats.cooldownTicks() * tier.cooldownMultiplier() * modifiers.cooldown() * school.cooldown() * quill));
    }
}
