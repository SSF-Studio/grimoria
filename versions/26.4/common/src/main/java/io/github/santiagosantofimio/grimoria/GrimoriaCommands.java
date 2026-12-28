package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.familiar.FamiliarLevels;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarType;
import io.github.santiagosantofimio.grimoria.familiar.Familiars;
import net.minecraft.commands.arguments.IntegerArgument;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import io.github.santiagosantofimio.grimoria.school.School;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.spell.SpellbookStorage;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.suggestions.SuggestLiteralString;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.stream.Stream;

public final class GrimoriaCommands {

    private GrimoriaCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("grimoria")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("reload").executes(GrimoriaCommands::reload))
                .then(Commands.literal("learn")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("spell", StringArgument.word())
                                        .suggests(SuggestLiteralString.suggestLiteral(Spells.ALL.stream().map(Spell::id).toArray(String[]::new)))
                                        .executes(context -> change(context, true)))))
                .then(Commands.literal("familiar")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("familiar", StringArgument.word())
                                        .suggests(SuggestLiteralString.suggestLiteral(FamiliarType.ALL.stream().map(FamiliarType::id).toArray(String[]::new)))
                                        .then(Commands.argument("level", IntegerArgument.integer(1, FamiliarLevels.MAX_LEVEL))
                                                .executes(GrimoriaCommands::familiar)))))
                .then(Commands.literal("school")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("school", StringArgument.word())
                                        .suggests(SuggestLiteralString.suggestLiteral(Stream.concat(School.REAL.stream().map(School::id), Stream.of("none")).toArray(String[]::new)))
                                        .executes(GrimoriaCommands::school))))
                .then(Commands.literal("forget")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("spell", StringArgument.word())
                                        .suggests(SuggestLiteralString.suggestLiteral(Spells.ALL.stream().map(Spell::id).toArray(String[]::new)))
                                        .executes(context -> change(context, false))))));
    }

    private static int reload(CommandContext<CommandSourceStack> context) {
        GrimoriaConfig.load();
        context.getSource().sendSuccess(() -> Component.translatable("commands.grimoria.reload"), true);
        return 1;
    }

    private static int familiar(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String familiarId = StringArgument.getString(context, "familiar");
        Optional<FamiliarType> type = FamiliarType.byId(familiarId);
        if (type.isEmpty()) {
            context.getSource().sendFailure(Component.translatable("commands.grimoria.unknown_familiar", familiarId));
            return 0;
        }
        int level = IntegerArgument.getInteger(context, "level");
        int changed = 0;
        for (ServerPlayer player : EntityArgument.getPlayers(context, "targets")) {
            Familiars.bind(player, type.get());
            Familiars.setPoints(player, type.get(), GrimoriaConfig.get().familiarLevels().pointsFor(level));
            changed++;
            context.getSource().sendSuccess(() -> Component.translatable("commands.grimoria.familiar", player.getDisplayName(), Familiars.name(type.get()), level), true);
        }
        return changed;
    }

    private static int school(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String schoolId = StringArgument.getString(context, "school");
        School school = School.byId(schoolId);
        if (school == School.NONE && !schoolId.equals("none")) {
            context.getSource().sendFailure(Component.translatable("commands.grimoria.unknown_school", schoolId));
            return 0;
        }
        int changed = 0;
        for (ServerPlayer player : EntityArgument.getPlayers(context, "targets")) {
            if (SpellbookStorage.get(player.level()).setSchool(player, school)) {
                ManaSync.send(player);
                changed++;
                context.getSource().sendSuccess(() -> Component.translatable("commands.grimoria.school", player.getDisplayName(), Component.translatable("school.grimoria." + school.id())), true);
            }
        }
        return changed;
    }

    private static int change(CommandContext<CommandSourceStack> context, boolean learn) throws CommandSyntaxException {
        String spellId = StringArgument.getString(context, "spell");
        Optional<Spell> spell = Spells.byId(spellId);
        if (spell.isEmpty()) {
            context.getSource().sendFailure(Component.translatable("commands.grimoria.unknown_spell", spellId));
            return 0;
        }
        int changed = 0;
        for (ServerPlayer player : EntityArgument.getPlayers(context, "targets")) {
            SpellbookStorage book = SpellbookStorage.get(player.level());
            boolean result = learn ? book.learn(player, spellId) : book.forget(player, spellId);
            if (result) {
                ManaSync.send(player);
                changed++;
                String key = learn ? "commands.grimoria.learned" : "commands.grimoria.forgot";
                context.getSource().sendSuccess(() -> Component.translatable(key, player.getDisplayName(), spell.get().displayName()), true);
            }
        }
        return changed;
    }
}
