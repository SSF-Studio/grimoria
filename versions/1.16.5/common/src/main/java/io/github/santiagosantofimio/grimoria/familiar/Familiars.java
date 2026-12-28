package io.github.santiagosantofimio.grimoria.familiar;

import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.Feedback;
import io.github.santiagosantofimio.grimoria.ModEntities;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.entity.Familiar;
import io.github.santiagosantofimio.grimoria.entity.Wisp;
import io.github.santiagosantofimio.grimoria.mana.ManaPool;
import io.github.santiagosantofimio.grimoria.mana.ManaStorage;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import io.github.santiagosantofimio.grimoria.network.FamiliarSyncPayload;
import io.github.santiagosantofimio.grimoria.platform.Services;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class Familiars {

    private static final int CHECK_INTERVAL = 10;
    private static final int KEY_DELAY = 5;
    private static final double LEASH = 20.0;
    private static final double LOOSE_WISP_RADIUS = 48.0;

    private static final Map<UUID, Familiar> COMPANIONS = new HashMap<>();
    private static final Map<UUID, Integer> KILLS = new HashMap<>();
    private static final Map<UUID, Long> LAST_KEY = new HashMap<>();

    private Familiars() {
    }

    public static FamiliarStorage.Keeper keeper(ServerPlayer player) {
        return FamiliarStorage.get(player.getLevel()).keeper(player.getUUID());
    }

    public static Component name(FamiliarType type) {
        return new TranslatableComponent("entity.grimoria." + type.entityId()).withStyle(style -> style.withColor(TextColor.fromRgb(type.color())));
    }

    public static Familiar companion(ServerPlayer player) {
        Familiar familiar = COMPANIONS.get(player.getUUID());
        return familiar == null || familiar.removed || !familiar.isAlive() ? null : familiar;
    }

    public static boolean isBound(ServerPlayer player, FamiliarType type) {
        return keeper(player).isBound(type);
    }

    public static int level(ServerPlayer player, FamiliarType type) {
        FamiliarStorage.Bond bond = keeper(player).bond(type);
        return bond == null ? 1 : GrimoriaConfig.get().familiarLevels().levelFor(bond.points);
    }

    private static boolean isHelping(ServerPlayer player, FamiliarType type) {
        FamiliarStorage.Keeper keeper = keeper(player);
        return keeper.isPresent() && keeper.active == type;
    }

    public static void bind(ServerPlayer player, FamiliarType type) {
        FamiliarStorage.Keeper keeper = keeper(player);
        settle(player, () -> {
            stow(player);
            keeper.bonds.computeIfAbsent(type, ignored -> new FamiliarStorage.Bond());
            keeper.active = type;
            keeper.out = true;
        });
        ensureOut(player);
        award(player, "familiar");
    }

    public static void setPoints(ServerPlayer player, FamiliarType type, int points) {
        settle(player, () -> keeper(player).bond(type).points = Math.max(0, points));
        refreshLevel(player, type);
    }

    public static void onKey(ServerPlayer player) {
        long now = player.getLevel().getGameTime();
        Long last = LAST_KEY.get(player.getUUID());
        if (last != null && now >= last && now - last < KEY_DELAY) {
            return;
        }
        LAST_KEY.put(player.getUUID(), now);
        if (player.isShiftKeyDown()) {
            cycle(player);
        } else {
            toggle(player);
        }
    }

    public static void toggle(ServerPlayer player) {
        FamiliarStorage.Keeper keeper = keeper(player);
        if (keeper.active == null) {
            Feedback.fail(player, new TranslatableComponent("message.grimoria.familiar.none"));
            return;
        }
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        if (keeper.isPresent()) {
            settle(player, () -> {
                stow(player);
                keeper.out = false;
            });
            player.displayClientMessage(new TranslatableComponent("message.grimoria.familiar.stowed", name(keeper.active)), true);
            return;
        }
        call(player, keeper.active);
    }

    public static void cycle(ServerPlayer player) {
        FamiliarStorage.Keeper keeper = keeper(player);
        List<FamiliarType> bound = new ArrayList<>(keeper.bonds.keySet());
        if (bound.size() < 2) {
            Feedback.fail(player, new TranslatableComponent(bound.isEmpty() ? "message.grimoria.familiar.none" : "message.grimoria.familiar.only_one"));
            return;
        }
        if (player.isAlive() && !player.isSpectator()) {
            call(player, bound.get((bound.indexOf(keeper.active) + 1) % bound.size()));
        }
    }

    private static void call(ServerPlayer player, FamiliarType type) {
        FamiliarStorage.Keeper keeper = keeper(player);
        long now = player.getLevel().getGameTime();
        settle(player, () -> {
            stow(player);
            keeper.active = type;
            keeper.out = true;
            recover(keeper.bond(type), now);
        });
        FamiliarStorage.Bond bond = keeper.bond(type);
        if (bond.isDown()) {
            Feedback.fail(player, new TranslatableComponent("message.grimoria.familiar.resting", name(type), FamiliarLevels.secondsLeft(bond.downUntil, now)));
            return;
        }
        ensureOut(player);
        player.displayClientMessage(new TranslatableComponent("message.grimoria.familiar.called", name(type)), true);
    }

    private static boolean recover(FamiliarStorage.Bond bond, long now) {
        if (bond.isDown() && now >= bond.downUntil) {
            bond.downUntil = 0L;
            bond.health = 0.0F;
            return true;
        }
        return false;
    }

    private static void ensureOut(ServerPlayer player) {
        FamiliarStorage.Keeper keeper = keeper(player);
        if (!keeper.isPresent() || !player.isAlive() || player.isSpectator()) {
            return;
        }
        ServerLevel level = player.getLevel();
        FamiliarStorage.Bond bond = keeper.bond(keeper.active);
        Familiar familiar = ModEntities.familiar(keeper.active).create(level);
        if (familiar == null) {
            return;
        }
        familiar.accompany(player, level(player, keeper.active));
        if (bond.health > 0.0F) {
            familiar.setHealth(Math.min(bond.health, familiar.getMaxHealth()));
        }
        if (!bond.name.isEmpty()) {
            familiar.setCustomName(new TextComponent(bond.name));
        }
        familiar.joinOwner(player);
        if (!level.addFreshEntity(familiar)) {
            return;
        }
        level.getEntitiesOfClass(Wisp.class, player.getBoundingBox().inflate(LOOSE_WISP_RADIUS), wisp -> wisp.isOwnedBy(player.getUUID()))
                .forEach(Wisp::remove);
        COMPANIONS.put(player.getUUID(), familiar);
        KILLS.put(player.getUUID(), monsterKills(player));
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, familiar.getX(), familiar.getY() + 0.4, familiar.getZ(), 24, 0.2, 0.3, 0.2, 0.05);
        level.playSound(null, familiar.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.4F);
    }

    private static void stow(ServerPlayer player) {
        KILLS.remove(player.getUUID());
        Familiar familiar = COMPANIONS.remove(player.getUUID());
        if (familiar == null || familiar.removed) {
            return;
        }
        remember(keeper(player), familiar);
        dismiss(familiar);
    }

    private static void dismiss(Familiar familiar) {
        if (familiar.level instanceof ServerLevel) {
            ((ServerLevel) familiar.level).sendParticles(ParticleTypes.POOF, familiar.getX(), familiar.getY() + 0.3, familiar.getZ(), 8, 0.2, 0.2, 0.2, 0.01);
        }
        familiar.remove();
    }

    private static void remember(FamiliarStorage.Keeper keeper, Familiar familiar) {
        FamiliarStorage.Bond bond = keeper.bond(familiar.kind());
        if (bond != null && familiar.isAlive()) {
            bond.health = familiar.getHealth();
            bond.name = familiar.getCustomName() == null ? "" : familiar.getCustomName().getString();
        }
    }

    private static void settle(ServerPlayer player, Runnable change) {
        ManaStorage storage = ManaStorage.get(player.getLevel());
        storage.poolOf(player);
        change.run();
        FamiliarStorage.get(player.getLevel()).setDirty();
        ManaPool pool = storage.poolOf(player);
        ManaSync.send(player, pool);
        sync(player);
    }

    public static void onBoostChanged(ServerPlayer player, Runnable change) {
        settle(player, change);
    }

    public static void onFallen(Familiar familiar) {
        ServerPlayer player = familiar.keeper();
        if (player == null || COMPANIONS.get(player.getUUID()) != familiar) {
            return;
        }
        FamiliarStorage.Bond bond = keeper(player).bond(familiar.kind());
        int seconds = GrimoriaConfig.get().familiarReviveSeconds();
        settle(player, () -> {
            COMPANIONS.remove(player.getUUID());
            KILLS.remove(player.getUUID());
            bond.restUntil(player.getLevel().getGameTime() + seconds * 20L);
        });
        Feedback.fail(player, new TranslatableComponent("message.grimoria.familiar.fallen", name(familiar.kind()), seconds));
    }

    public static void addPoints(ServerPlayer player, int amount) {
        FamiliarStorage.Keeper keeper = keeper(player);
        if (amount <= 0 || !keeper.isPresent()) {
            return;
        }
        FamiliarType type = keeper.active;
        FamiliarStorage.Bond bond = keeper.bond(type);
        FamiliarLevels levels = GrimoriaConfig.get().familiarLevels();
        int before = levels.levelFor(bond.points);
        int points = Math.min(Integer.MAX_VALUE - amount, bond.points) + amount;
        if (levels.levelFor(points) == before) {
            bond.points = points;
            FamiliarStorage.get(player.getLevel()).setDirty();
            sync(player);
            return;
        }
        settle(player, () -> bond.points = points);
        refreshLevel(player, type);
        Feedback.celebrate(player, new TranslatableComponent("message.grimoria.familiar.level_up", name(type), levels.levelFor(points)));
    }

    private static void refreshLevel(ServerPlayer player, FamiliarType type) {
        int level = level(player, type);
        Familiar familiar = companion(player);
        if (familiar != null && familiar.kind() == type) {
            familiar.applyLevel(level);
        }
        if (level >= FamiliarLevels.MAX_LEVEL) {
            award(player, "familiar_master");
        }
    }

    public static boolean empower(ServerPlayer player) {
        Familiar familiar = companion(player);
        if (familiar == null) {
            return false;
        }
        settle(player, () -> familiar.boost(GrimoriaConfig.get().familiarBoostSeconds() * 20));
        return true;
    }

    public static double regenBonus(ServerPlayer player) {
        if (!isHelping(player, FamiliarType.TOME)) {
            return 0.0;
        }
        double bonus = GrimoriaConfig.get().familiar(FamiliarType.TOME, "regen", level(player, FamiliarType.TOME));
        Familiar familiar = companion(player);
        return familiar != null && familiar.isBoosted() ? bonus * 2.0 : bonus;
    }

    public static double costMultiplier(ServerPlayer player) {
        boolean ready = hasDiscount(player) && player.getLevel().getGameTime() >= keeper(player).discountAt;
        return ready ? Math.min(1.0, GrimoriaConfig.get().familiar(FamiliarType.TOME, "discountMultiplier")) : 1.0;
    }

    private static boolean hasDiscount(ServerPlayer player) {
        return isHelping(player, FamiliarType.TOME) && level(player, FamiliarType.TOME) >= FamiliarLevels.MAX_LEVEL;
    }

    public static void spendDiscount(ServerPlayer player) {
        long wait = Math.round(GrimoriaConfig.get().familiar(FamiliarType.TOME, "discountSeconds") * 20.0);
        keeper(player).discountAt = player.getLevel().getGameTime() + wait;
        FamiliarStorage.get(player.getLevel()).setDirty();
        sync(player);
    }

    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % CHECK_INTERVAL != 0) {
            return;
        }
        COMPANIONS.entrySet().removeIf(entry -> {
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                dismiss(entry.getValue());
                KILLS.remove(entry.getKey());
                LAST_KEY.remove(entry.getKey());
            }
            return player == null;
        });
        for (ServerPlayer player : new ArrayList<>(server.getPlayerList().getPlayers())) {
            watch(player);
        }
    }

    public static void watch(ServerPlayer player) {
        FamiliarStorage.Keeper keeper = keeper(player);
        if (keeper.active == null || !keeper.out) {
            return;
        }
        long now = player.getLevel().getGameTime();
        FamiliarStorage.Bond bond = keeper.bond(keeper.active);
        if (bond.isDown()) {
            if (now >= bond.downUntil) {
                settle(player, () -> recover(bond, now));
                ensureOut(player);
                player.displayClientMessage(new TranslatableComponent("message.grimoria.familiar.back", name(keeper.active)), true);
            }
            return;
        }
        Familiar familiar = companion(player);
        if (familiar != null) {
            remember(keeper, familiar);
            FamiliarStorage.get(player.getLevel()).setDirty();
        }
        if (!player.isAlive() || player.isSpectator()) {
            stow(player);
            return;
        }
        if (familiar == null || familiar.level != player.level) {
            stow(player);
            ensureOut(player);
            return;
        }
        if (familiar.distanceToSqr(player) > LEASH * LEASH) {
            familiar.joinOwner(player);
        }
        int kills = monsterKills(player);
        Integer previous = KILLS.put(player.getUUID(), kills);
        if (previous != null) {
            addPoints(player, kills - previous);
        }
    }

    private static int monsterKills(ServerPlayer player) {
        int total = 0;
        for (EntityType<?> type : Registry.ENTITY_TYPE) {
            if (type.getCategory() == MobCategory.MONSTER) {
                total += player.getStats().getValue(Stats.ENTITY_KILLED.get(type));
            }
        }
        return total;
    }

    public static void sync(ServerPlayer player) {
        if (player.connection == null) {
            return;
        }
        FamiliarStorage.Keeper keeper = keeper(player);
        if (keeper.active == null) {
            Services.NETWORK.sendFamiliarSync(player, FamiliarSyncPayload.NONE);
            return;
        }
        long now = player.getLevel().getGameTime();
        FamiliarStorage.Bond bond = keeper.bond(keeper.active);
        int resting = (int) Math.max(0L, bond.downUntil - now);
        int discount = hasDiscount(player) ? (int) Math.max(0L, keeper.discountAt - now) : FamiliarSyncPayload.NO_DISCOUNT;
        Services.NETWORK.sendFamiliarSync(player, new FamiliarSyncPayload(keeper.active.ordinal(), level(player, keeper.active), keeper.out,
                GrimoriaConfig.get().familiarLevels().progress(bond.points), resting, discount, regenBonus(player)));
    }

    private static void award(ServerPlayer player, String id) {
        Advancement advancement = player.getLevel().getServer().getAdvancements().getAdvancement(Constants.id(id));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "performed");
        }
    }
}
