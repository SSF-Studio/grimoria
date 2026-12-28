package io.github.santiagosantofimio.grimoria.client;

import io.github.santiagosantofimio.grimoria.familiar.FamiliarLevels;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarType;
import io.github.santiagosantofimio.grimoria.network.FamiliarSyncPayload;
import net.minecraft.client.Minecraft;

import java.util.Optional;

public final class ClientFamiliar {

    private static FamiliarSyncPayload state = FamiliarSyncPayload.NONE;
    private static long syncedAtTick;

    private ClientFamiliar() {
    }

    public static void onSync(FamiliarSyncPayload payload) {
        state = payload;
        syncedAtTick = now();
    }

    public static void reset() {
        state = FamiliarSyncPayload.NONE;
    }

    public static Optional<FamiliarType> shown() {
        boolean known = state.out() && state.familiar() >= 0 && state.familiar() < FamiliarType.ALL.size();
        return known ? Optional.of(FamiliarType.ALL.get(state.familiar())) : Optional.empty();
    }

    public static int level() {
        return state.level();
    }

    public static double progress() {
        return state.progress();
    }

    public static double regenBonus() {
        return state.regenBonus();
    }

    public static int restingSeconds() {
        return FamiliarLevels.secondsLeft(syncedAtTick + state.restingTicks(), now());
    }

    public static boolean hasDiscountReady() {
        return state.discountTicks() != FamiliarSyncPayload.NO_DISCOUNT && now() - syncedAtTick >= state.discountTicks();
    }

    private static long now() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level == null ? 0L : minecraft.level.getGameTime();
    }
}
