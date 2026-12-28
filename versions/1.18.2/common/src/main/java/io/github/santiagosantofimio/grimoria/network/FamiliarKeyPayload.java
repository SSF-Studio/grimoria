package io.github.santiagosantofimio.grimoria.network;

import io.github.santiagosantofimio.grimoria.Constants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public final class FamiliarKeyPayload {

    public static final ResourceLocation ID = Constants.id("familiar_key");
    public static final FamiliarKeyPayload INSTANCE = new FamiliarKeyPayload();

    private FamiliarKeyPayload() {
    }

    public static FamiliarKeyPayload read(FriendlyByteBuf buffer) {
        return INSTANCE;
    }

    public void write(FriendlyByteBuf buffer) {
    }
}
