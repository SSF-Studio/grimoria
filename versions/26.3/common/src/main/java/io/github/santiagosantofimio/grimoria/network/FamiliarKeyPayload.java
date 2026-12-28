package io.github.santiagosantofimio.grimoria.network;

import io.github.santiagosantofimio.grimoria.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record FamiliarKeyPayload() implements CustomPacketPayload {

    public static final FamiliarKeyPayload INSTANCE = new FamiliarKeyPayload();
    public static final CustomPacketPayload.Type<FamiliarKeyPayload> TYPE = new CustomPacketPayload.Type<>(Constants.id("familiar_key"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FamiliarKeyPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
