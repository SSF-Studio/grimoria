package io.github.santiagosantofimio.grimoria.familiar;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class FamiliarStorage extends SavedData {

    private static final String NAME = "grimoria_familiars";
    private static final String PLAYERS = "players";
    private static final String ID = "id";
    private static final String ACTIVE = "active";
    private static final String OUT = "out";
    private static final String DISCOUNT = "discount";
    private static final String BONDS = "bonds";
    private static final String POINTS = "points";
    private static final String HEALTH = "health";
    private static final String DOWN = "down";
    private static final String CUSTOM_NAME = "name";

    public static final class Bond {
        int points;
        float health;
        long downUntil;
        String name = "";

        public int points() {
            return points;
        }

        public boolean isDown() {
            return downUntil > 0L;
        }

        public void restUntil(long tick) {
            downUntil = tick;
        }
    }

    public static final class Keeper {
        final Map<FamiliarType, Bond> bonds = new EnumMap<>(FamiliarType.class);
        FamiliarType active;
        boolean out;
        long discountAt;

        public FamiliarType active() {
            return active;
        }

        public boolean isOut() {
            return out;
        }

        public boolean isBound(FamiliarType type) {
            return bonds.containsKey(type);
        }

        public Bond bond(FamiliarType type) {
            return bonds.get(type);
        }

        public boolean isPresent() {
            return out && active != null && bonds.containsKey(active) && !bonds.get(active).isDown();
        }
    }

    private final Map<UUID, Keeper> keepers = new HashMap<>();

    public static FamiliarStorage get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(new SavedData.Factory<>(FamiliarStorage::new, FamiliarStorage::load, null), NAME);
    }

    public Keeper keeper(UUID player) {
        return keepers.computeIfAbsent(player, id -> new Keeper());
    }

    public static FamiliarStorage load(CompoundTag tag, HolderLookup.Provider registries) {
        FamiliarStorage storage = new FamiliarStorage();
        ListTag players = tag.getList(PLAYERS, Tag.TAG_COMPOUND);
        for (int i = 0; i < players.size(); i++) {
            CompoundTag entry = players.getCompound(i);
            Keeper keeper = storage.keeper(NbtUtils.loadUUID(entry.get(ID)));
            CompoundTag bonds = entry.getCompound(BONDS);
            for (FamiliarType type : FamiliarType.ALL) {
                if (bonds.contains(type.id())) {
                    CompoundTag saved = bonds.getCompound(type.id());
                    Bond bond = new Bond();
                    bond.points = saved.getInt(POINTS);
                    bond.health = saved.getFloat(HEALTH);
                    bond.downUntil = saved.getLong(DOWN);
                    bond.name = saved.getString(CUSTOM_NAME);
                    keeper.bonds.put(type, bond);
                }
            }
            keeper.active = FamiliarType.byId(entry.getString(ACTIVE)).filter(keeper::isBound).orElse(null);
            keeper.out = entry.getBoolean(OUT);
            keeper.discountAt = entry.getLong(DISCOUNT);
        }
        return storage;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag players = new ListTag();
        keepers.forEach((id, keeper) -> {
            if (keeper.bonds.isEmpty()) {
                return;
            }
            CompoundTag entry = new CompoundTag();
            entry.put(ID, NbtUtils.createUUID(id));
            CompoundTag bonds = new CompoundTag();
            keeper.bonds.forEach((type, bond) -> {
                CompoundTag saved = new CompoundTag();
                saved.putInt(POINTS, bond.points);
                saved.putFloat(HEALTH, bond.health);
                saved.putLong(DOWN, bond.downUntil);
                saved.putString(CUSTOM_NAME, bond.name);
                bonds.put(type.id(), saved);
            });
            entry.put(BONDS, bonds);
            entry.putString(ACTIVE, keeper.active == null ? "" : keeper.active.id());
            entry.putBoolean(OUT, keeper.out);
            entry.putLong(DISCOUNT, keeper.discountAt);
            players.add(entry);
        });
        tag.put(PLAYERS, players);
        return tag;
    }
}
