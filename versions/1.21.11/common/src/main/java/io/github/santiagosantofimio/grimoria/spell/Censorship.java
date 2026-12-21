package io.github.santiagosantofimio.grimoria.spell;

import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Censorship {

    private record Entry(String spellId, long until) {
    }

    private static final Map<UUID, Entry> ACTIVE = new HashMap<>();

    private Censorship() {
    }

    public static void silence(ServerPlayer player, String spellId, long until) {
        ACTIVE.put(player.getUUID(), new Entry(spellId, until));
    }

    public static boolean isSilenced(ServerPlayer player, String spellId, long now) {
        Entry entry = ACTIVE.get(player.getUUID());
        if (entry == null) {
            return false;
        }
        if (now >= entry.until()) {
            ACTIVE.remove(player.getUUID());
            return false;
        }
        return entry.spellId().equals(spellId);
    }

    public static void clear() {
        ACTIVE.clear();
    }
}
