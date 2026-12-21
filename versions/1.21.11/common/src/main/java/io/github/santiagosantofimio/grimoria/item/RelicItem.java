package io.github.santiagosantofimio.grimoria.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class RelicItem extends Item {

    private final RelicType type;

    public RelicItem(Properties properties, RelicType type) {
        super(properties);
        this.type = type;
    }

    public RelicType type() {
        return type;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable(getDescriptionId() + ".lore").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("item.grimoria.relic.hint").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
