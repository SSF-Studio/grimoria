package io.github.santiagosantofimio.grimoria.item;

import io.github.santiagosantofimio.grimoria.Feedback;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import io.github.santiagosantofimio.grimoria.school.School;
import io.github.santiagosantofimio.grimoria.spell.SpellbookStorage;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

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
        return new TranslatableComponent("school.grimoria." + school.id()).withStyle(style -> style.withColor(TextColor.fromRgb(school.color())));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel && player instanceof ServerPlayer) {
            ServerLevel serverLevel = (ServerLevel) level;
            ServerPlayer serverPlayer = (ServerPlayer) player;
            SpellbookStorage book = SpellbookStorage.get(serverLevel);
            if (!book.setSchool(serverPlayer, school)) {
                Feedback.fail(serverPlayer, new TranslatableComponent("message.grimoria.school_same", schoolName(school)));
                return InteractionResultHolder.fail(stack);
            }
            if (!player.abilities.instabuild) {
                stack.shrink(1);
            }
            serverLevel.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.0, player.getZ(), 40, 0.5, 0.8, 0.5, 0.6);
            Feedback.celebrate(serverPlayer, new TranslatableComponent("message.grimoria.school_chosen", schoolName(school)));
            Feedback.hint(serverPlayer, new TranslatableComponent("school.grimoria." + school.id() + ".perk"));
            ManaSync.send(serverPlayer);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(new TranslatableComponent("school.grimoria." + school.id() + ".perk").withStyle(ChatFormatting.GREEN));
        tooltip.add(new TranslatableComponent("tooltip.grimoria.emblem.how_to").withStyle(ChatFormatting.DARK_GRAY));
    }
}
