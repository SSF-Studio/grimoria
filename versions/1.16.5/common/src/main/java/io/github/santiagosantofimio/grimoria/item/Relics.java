package io.github.santiagosantofimio.grimoria.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public final class Relics {

    private Relics() {
    }

    public static boolean has(Player player, RelicType type) {
        ItemStack stack = player.getItemInHand(InteractionHand.OFF_HAND);
        return stack.getItem() instanceof RelicItem && ((RelicItem) stack.getItem()).type() == type;
    }
}
