package io.github.santiagosantofimio.grimoria.network;

import io.github.santiagosantofimio.grimoria.Constants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record FamiliarSyncPayload(int familiar, int level, boolean out, double progress, int restingTicks, int discountTicks,
                                  double regenBonus) {

    public static final int NO_FAMILIAR = -1;
    public static final int NO_DISCOUNT = -1;
    public static final FamiliarSyncPayload NONE = new FamiliarSyncPayload(NO_FAMILIAR, 1, false, 0.0, 0, NO_DISCOUNT, 0.0);
    public static final ResourceLocation ID = Constants.id("familiar_sync");

    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(familiar + 1);
        buffer.writeVarInt(level);
        buffer.writeBoolean(out);
        buffer.writeDouble(progress);
        buffer.writeVarInt(restingTicks);
        buffer.writeVarInt(discountTicks + 1);
        buffer.writeDouble(regenBonus);
    }

    public static FamiliarSyncPayload read(FriendlyByteBuf buffer) {
        return new FamiliarSyncPayload(buffer.readVarInt() - 1, buffer.readVarInt(), buffer.readBoolean(), buffer.readDouble(),
                buffer.readVarInt(), buffer.readVarInt() - 1, buffer.readDouble());
    }
}
