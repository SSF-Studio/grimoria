package io.github.santiagosantofimio.grimoria;

import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import io.github.santiagosantofimio.grimoria.entity.Familiar;
import io.github.santiagosantofimio.grimoria.entity.FamiliarWisp;
import io.github.santiagosantofimio.grimoria.entity.FamiliarTome;
import io.github.santiagosantofimio.grimoria.entity.FamiliarGolem;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarType;
import io.github.santiagosantofimio.grimoria.entity.GrimoireWarden;
import io.github.santiagosantofimio.grimoria.entity.WanderingTome;
import io.github.santiagosantofimio.grimoria.entity.InkGolem;
import io.github.santiagosantofimio.grimoria.entity.Archivist;
import io.github.santiagosantofimio.grimoria.entity.RogueMage;
import io.github.santiagosantofimio.grimoria.entity.Wisp;
import io.github.santiagosantofimio.grimoria.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class ModEntities {

    public static final Supplier<EntityType<Wisp>> WISP = register("wisp",
            () -> EntityType.Builder.of(Wisp::new, MobCategory.AMBIENT).sized(0.5F, 0.5F).clientTrackingRange(8).build(key("wisp")));

    public static final Supplier<EntityType<RogueMage>> ROGUE_MAGE = register("rogue_mage",
            () -> EntityType.Builder.of(RogueMage::new, MobCategory.MONSTER).sized(0.6F, 1.95F).clientTrackingRange(8).build(key("rogue_mage")));

    public static final Supplier<EntityType<GrimoireWarden>> GRIMOIRE_WARDEN = register("grimoire_warden",
            () -> EntityType.Builder.of(GrimoireWarden::new, MobCategory.MONSTER).sized(1.0F, 3.2F).clientTrackingRange(10).fireImmune().build(key("grimoire_warden")));

    public static final Supplier<EntityType<WanderingTome>> WANDERING_TOME = register("wandering_tome",
            () -> EntityType.Builder.of(WanderingTome::new, MobCategory.MONSTER).sized(0.6F, 0.6F).clientTrackingRange(8).build(key("wandering_tome")));

    public static final Supplier<EntityType<InkGolem>> INK_GOLEM = register("ink_golem",
            () -> EntityType.Builder.of(InkGolem::new, MobCategory.MONSTER).sized(1.5F, 2.7F).clientTrackingRange(10).build(key("ink_golem")));

    public static final Supplier<EntityType<Archivist>> ARCHIVIST = register("archivist",
            () -> EntityType.Builder.of(Archivist::new, MobCategory.MONSTER).sized(0.9F, 2.8F).clientTrackingRange(10).fireImmune().build(key("archivist")));

    public static final Supplier<EntityType<FamiliarWisp>> FAMILIAR_WISP = register("familiar_wisp",
            () -> EntityType.Builder.of(FamiliarWisp::new, MobCategory.MISC).sized(0.4F, 0.4F).clientTrackingRange(8).noSave().noSummon().build(key("familiar_wisp")));

    public static final Supplier<EntityType<FamiliarTome>> FAMILIAR_TOME = register("familiar_tome",
            () -> EntityType.Builder.of(FamiliarTome::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(8).noSave().noSummon().build(key("familiar_tome")));

    public static final Supplier<EntityType<FamiliarGolem>> FAMILIAR_GOLEM = register("familiar_golem",
            () -> EntityType.Builder.of(FamiliarGolem::new, MobCategory.MISC).sized(0.7F, 1.1F).clientTrackingRange(8).noSave().noSummon().build(key("familiar_golem")));

    private ModEntities() {
    }

    public static void init() {
    }

    public static void attributes(BiConsumer<EntityType<? extends LivingEntity>, AttributeSupplier.Builder> consumer) {
        consumer.accept(WISP.get(), Wisp.createAttributes());
        consumer.accept(ROGUE_MAGE.get(), RogueMage.createAttributes());
        consumer.accept(GRIMOIRE_WARDEN.get(), GrimoireWarden.createAttributes());
        consumer.accept(WANDERING_TOME.get(), WanderingTome.createAttributes());
        consumer.accept(INK_GOLEM.get(), InkGolem.createAttributes());
        consumer.accept(ARCHIVIST.get(), Archivist.createAttributes());
        consumer.accept(FAMILIAR_WISP.get(), FamiliarWisp.createAttributes());
        consumer.accept(FAMILIAR_TOME.get(), FamiliarTome.createAttributes());
        consumer.accept(FAMILIAR_GOLEM.get(), FamiliarGolem.createAttributes());
    }

    public static EntityType<? extends Familiar> familiar(FamiliarType type) {
        return switch (type) {
            case WISP -> FAMILIAR_WISP.get();
            case TOME -> FAMILIAR_TOME.get();
            case GOLEM -> FAMILIAR_GOLEM.get();
        };
    }

    private static ResourceKey<EntityType<?>> key(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Constants.id(name));
    }

    private static <T extends EntityType<?>> Supplier<T> register(String name, Supplier<T> factory) {
        return Services.REGISTRAR.register(BuiltInRegistries.ENTITY_TYPE, Constants.id(name), factory);
    }
}
