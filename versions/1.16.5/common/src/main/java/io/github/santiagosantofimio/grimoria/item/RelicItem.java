package io.github.santiagosantofimio.grimoria.item;

import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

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
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(new TranslatableComponent(getDescriptionId() + ".lore").withStyle(ChatFormatting.GRAY));
        tooltip.add(new TranslatableComponent("item.grimoria.relic.hint").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
