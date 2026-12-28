package io.github.santiagosantofimio.grimoria.network;

import io.github.santiagosantofimio.grimoria.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FamiliarSyncPayload(int familiar, int level, boolean out, double progress, int restingTicks, int discountTicks,
                                  double regenBonus) implements CustomPacketPayload {

    public static final int NO_FAMILIAR = -1;
    public static final int NO_DISCOUNT = -1;
    public static final FamiliarSyncPayload NONE = new FamiliarSyncPayload(NO_FAMILIAR, 1, false, 0.0, 0, NO_DISCOUNT, 0.0);
    public static final CustomPacketPayload.Type<FamiliarSyncPayload> TYPE = new CustomPacketPayload.Type<>(Constants.id("familiar_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FamiliarSyncPayload> CODEC = StreamCodec.ofMember(FamiliarSyncPayload::write, FamiliarSyncPayload::read);

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(familiar + 1);
        buffer.writeVarInt(level);
        buffer.writeBoolean(out);
        buffer.writeDouble(progress);
        buffer.writeVarInt(restingTicks);
        buffer.writeVarInt(discountTicks + 1);
        buffer.writeDouble(regenBonus);
    }

    private static FamiliarSyncPayload read(RegistryFriendlyByteBuf buffer) {
        return new FamiliarSyncPayload(buffer.readVarInt() - 1, buffer.readVarInt(), buffer.readBoolean(), buffer.readDouble(),
                buffer.readVarInt(), buffer.readVarInt() - 1, buffer.readDouble());
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
