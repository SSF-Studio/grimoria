package io.github.santiagosantofimio.grimoria.familiar;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.santiagosantofimio.grimoria.Constants;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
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

    public static final Codec<FamiliarStorage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Entry.CODEC.listOf().fieldOf(PLAYERS).forGetter(FamiliarStorage::entries)).apply(instance, FamiliarStorage::fromEntries));
    private static final SavedDataType<FamiliarStorage> TYPE = new SavedDataType<>(Constants.id(NAME), FamiliarStorage::new, CODEC, null);

    public static final class Bond {

        private static final Codec<Bond> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf(POINTS).forGetter(bond -> bond.points),
                Codec.FLOAT.fieldOf(HEALTH).forGetter(bond -> bond.health),
                Codec.LONG.fieldOf(DOWN).forGetter(bond -> bond.downUntil),
                Codec.STRING.fieldOf(CUSTOM_NAME).forGetter(bond -> bond.name)).apply(instance, Bond::restored));

        private static Bond restored(int points, float health, long downUntil, String name) {
            Bond bond = new Bond();
            bond.points = points;
            bond.health = health;
            bond.downUntil = downUntil;
            bond.name = name;
            return bond;
        }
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
        return overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    public Keeper keeper(UUID player) {
        return keepers.computeIfAbsent(player, id -> new Keeper());
    }

    private List<Entry> entries() {
        List<Entry> result = new ArrayList<>();
        keepers.forEach((id, keeper) -> {
            if (!keeper.bonds.isEmpty()) {
                Map<String, Bond> bonds = new HashMap<>();
                keeper.bonds.forEach((type, bond) -> bonds.put(type.id(), bond));
                result.add(new Entry(id, bonds, keeper.active == null ? "" : keeper.active.id(), keeper.out, keeper.discountAt));
            }
        });
        return result;
    }

    private static FamiliarStorage fromEntries(List<Entry> entries) {
        FamiliarStorage storage = new FamiliarStorage();
        for (Entry entry : entries) {
            Keeper keeper = storage.keeper(entry.id());
            entry.bonds().forEach((id, bond) -> FamiliarType.byId(id).ifPresent(type -> keeper.bonds.put(type, bond)));
            keeper.active = FamiliarType.byId(entry.active()).filter(keeper::isBound).orElse(null);
            keeper.out = entry.out();
            keeper.discountAt = entry.discountAt();
        }
        return storage;
    }

    private record Entry(UUID id, Map<String, Bond> bonds, String active, boolean out, long discountAt) {

        private static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf(ID).forGetter(Entry::id),
                Codec.unboundedMap(Codec.STRING, Bond.CODEC).fieldOf(BONDS).forGetter(Entry::bonds),
                Codec.STRING.fieldOf(ACTIVE).forGetter(Entry::active),
                Codec.BOOL.fieldOf(OUT).forGetter(Entry::out),
                Codec.LONG.fieldOf(DISCOUNT).forGetter(Entry::discountAt)).apply(instance, Entry::new));
    }
}
