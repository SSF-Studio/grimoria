package io.github.santiagosantofimio.grimoria.item;

import io.github.santiagosantofimio.grimoria.Feedback;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import io.github.santiagosantofimio.grimoria.school.School;
import io.github.santiagosantofimio.grimoria.spell.SpellbookStorage;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class SchoolEmblemItem extends Item {

    private final School school;

    public SchoolEmblemItem(Properties properties, School school) {
        super(properties);
        this.school = school;
    }

    public School school() {
        return school;
    }

    public static Component schoolName(School school) {
        return Component.translatable("school.grimoria." + school.id()).withStyle(style -> style.withColor(school.color()));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            SpellbookStorage book = SpellbookStorage.get(serverLevel);
            if (!book.setSchool(serverPlayer, school)) {
                Feedback.fail(serverPlayer, Component.translatable("message.grimoria.school_same", schoolName(school)));
                return InteractionResult.FAIL;
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            serverLevel.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.0, player.getZ(), 40, 0.5, 0.8, 0.5, 0.6);
            Feedback.celebrate(serverPlayer, Component.translatable("message.grimoria.school_chosen", schoolName(school)));
            Feedback.hint(serverPlayer, Component.translatable("school.grimoria." + school.id() + ".perk"));
            ManaSync.send(serverPlayer);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("school.grimoria." + school.id() + ".perk").withStyle(ChatFormatting.GREEN));
        tooltip.accept(Component.translatable("tooltip.grimoria.emblem.how_to").withStyle(ChatFormatting.DARK_GRAY));
    }
}
