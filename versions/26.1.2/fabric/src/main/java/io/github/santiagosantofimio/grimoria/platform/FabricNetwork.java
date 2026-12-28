package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.network.FamiliarSyncPayload;
import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import io.github.santiagosantofimio.grimoria.platform.services.INetwork;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class FabricNetwork implements INetwork {

    @Override
    public void sendManaSync(ServerPlayer player, ManaSyncPayload payload) {
        if (ServerPlayNetworking.canSend(player, ManaSyncPayload.TYPE)) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    @Override
    public void sendFamiliarSync(ServerPlayer player, FamiliarSyncPayload payload) {
        if (ServerPlayNetworking.canSend(player, FamiliarSyncPayload.TYPE)) {
            ServerPlayNetworking.send(player, payload);
        }
    }
}
