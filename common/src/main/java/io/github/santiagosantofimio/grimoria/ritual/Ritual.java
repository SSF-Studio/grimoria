package io.github.santiagosantofimio.grimoria.ritual;

import io.github.santiagosantofimio.grimoria.familiar.FamiliarType;
import io.github.santiagosantofimio.grimoria.ModContent;
import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.item.MageArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public enum Ritual {
    SKY("sky", 40.0, Map.of("durationTicks", 12000), false, () -> List.of(
            ModRegistries.ETHER_SHARD.get(), ModRegistries.ARCANE_DUST.get(), Items.INK_SAC, Items.FEATHER)),
    DAWN("dawn", 60.0, Map.of(), false, () -> List.of(
            ModContent.MOONBLOOM.get(), ModRegistries.ETHER_SHARD.get(), Items.GLOWSTONE_DUST, Items.CLOCK)),
    CALL("call", 40.0, Map.of("count", 3), false, () -> List.of(
            ModRegistries.ARCANE_DUST.get(), ModRegistries.ARCANE_DUST.get(), ModContent.MOONBLOOM.get(), Items.GLOWSTONE_DUST)),
    HARVEST("harvest", 50.0, Map.of("radius", 5, "stages", 3), false, () -> List.of(
            ModContent.MOONBLOOM.get(), Items.BONE_BLOCK, Items.WHEAT_SEEDS, ModRegistries.ARCANE_DUST.get())),
    WEAVE("weave", 70.0, Map.of(), true, () -> List.of(
            ModContent.ETHER_BLOCK_ITEM.get(), ModRegistries.ARCANE_DUST.get(), ModContent.WISP_ESSENCE.get())),
    BIND_WISP(FamiliarType.WISP, 60.0, () -> List.of(
            ModContent.BINDING_SEAL.get(), ModContent.WISP_ESSENCE.get(), ModContent.MOONBLOOM.get(), ModRegistries.ARCANE_DUST.get())),
    BIND_TOME(FamiliarType.TOME, 60.0, () -> List.of(
            ModContent.BINDING_SEAL.get(), ModContent.LIVING_PAGE.get(), Items.BOOK, ModRegistries.ARCANE_DUST.get())),
    BIND_GOLEM(FamiliarType.GOLEM, 80.0, () -> List.of(
            ModContent.BINDING_SEAL.get(), ModContent.LIVING_INK.get(), ModContent.ETHER_BLOCK_ITEM.get(), ModRegistries.ARCANE_DUST.get()));

    private final String id;
    private final double manaCost;
    private final Map<String, Integer> extras;
    private final boolean needsRobe;
    private final Supplier<List<Item>> ingredients;
    private final FamiliarType familiar;

    Ritual(String id, double manaCost, Map<String, Integer> extras, boolean needsRobe, Supplier<List<Item>> ingredients) {
        this(id, manaCost, extras, needsRobe, ingredients, null);
    }

    Ritual(FamiliarType familiar, double manaCost, Supplier<List<Item>> ingredients) {
        this("bind_" + familiar.id(), manaCost, Map.of(), false, ingredients, familiar);
    }

    Ritual(String id, double manaCost, Map<String, Integer> extras, boolean needsRobe, Supplier<List<Item>> ingredients, FamiliarType familiar) {
        this.id = id;
        this.manaCost = manaCost;
        this.extras = extras;
        this.needsRobe = needsRobe;
        this.ingredients = ingredients;
        this.familiar = familiar;
    }

    public String id() {
        return id;
    }

    public double manaCost() {
        return manaCost;
    }

    public Map<String, Integer> extras() {
        return extras;
    }

    public Optional<FamiliarType> familiar() {
        return Optional.ofNullable(familiar);
    }

    public boolean needsRobe() {
        return needsRobe;
    }

    public List<Item> ingredients() {
        return ingredients.get();
    }

    public boolean matches(List<ItemStack> offered) {
        List<ItemStack> remaining = new ArrayList<>(offered);
        for (Item item : ingredients()) {
            if (!takeFirst(remaining, item)) {
                return false;
            }
        }
        if (needsRobe) {
            return remaining.size() == 1 && remaining.get(0).getItem() instanceof MageArmorItem;
        }
        return remaining.isEmpty();
    }

    private static boolean takeFirst(List<ItemStack> stacks, Item item) {
        for (int i = 0; i < stacks.size(); i++) {
            if (stacks.get(i).is(item)) {
                stacks.remove(i);
                return true;
            }
        }
        return false;
    }

    public static Optional<Ritual> match(List<ItemStack> offered) {
        for (Ritual ritual : values()) {
            if (ritual.matches(offered)) {
                return Optional.of(ritual);
            }
        }
        return Optional.empty();
    }
}
