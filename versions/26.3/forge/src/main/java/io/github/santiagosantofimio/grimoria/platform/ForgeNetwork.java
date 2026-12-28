package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.network.FamiliarSyncPayload;
import io.github.santiagosantofimio.grimoria.network.FamiliarKeyPayload;
import io.github.santiagosantofimio.grimoria.client.ClientFamiliar;
import io.github.santiagosantofimio.grimoria.familiar.Familiars;
import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.network.CycleSpellPayload;
import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import io.github.santiagosantofimio.grimoria.platform.services.INetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public class ForgeNetwork implements INetwork {

    private static final SimpleChannel CHANNEL = ChannelBuilder.named(Constants.id("main"))
            .networkProtocolVersion(1)
            .optional()
            .simpleChannel();

    static {
        CHANNEL.play().clientbound().add(ManaSyncPayload.class, ManaSyncPayload.CODEC, (payload, context) -> {
            context.enqueueWork(() -> ClientMana.onSync(payload));
            context.setPacketHandled(true);
        });
        CHANNEL.play().clientbound().add(FamiliarSyncPayload.class, FamiliarSyncPayload.CODEC, (payload, context) -> {
            context.enqueueWork(() -> ClientFamiliar.onSync(payload));
            context.setPacketHandled(true);
        });
        CHANNEL.play().serverbound().add(FamiliarKeyPayload.class, FamiliarKeyPayload.CODEC, (payload, context) -> {
            context.enqueueWork(() -> {
                if (context.getSender() != null) {
                    Familiars.onKey(context.getSender());
                }
            });
            context.setPacketHandled(true);
        });
        CHANNEL.play().serverbound().add(CycleSpellPayload.class, CycleSpellPayload.CODEC, (payload, context) -> {
            context.enqueueWork(() -> {
                if (context.getSender() != null) {
                    WandItem.cycleHeld(context.getSender());
                }
            });
            context.setPacketHandled(true);
        });
    }

    public static void sendFamiliarKey() {
        CHANNEL.send(FamiliarKeyPayload.INSTANCE, PacketDistributor.SERVER.noArg());
    }

    public static void sendCycleSpell() {
        CHANNEL.send(CycleSpellPayload.INSTANCE, PacketDistributor.SERVER.noArg());
    }

    @Override
    public void sendManaSync(ServerPlayer player, ManaSyncPayload payload) {
        if (CHANNEL.isRemotePresent(player.connection.getConnection())) {
            CHANNEL.send(payload, PacketDistributor.PLAYER.with(player));
        }
    }

    @Override
    public void sendFamiliarSync(ServerPlayer player, FamiliarSyncPayload payload) {
        if (CHANNEL.isRemotePresent(player.connection.getConnection())) {
            CHANNEL.send(payload, PacketDistributor.PLAYER.with(player));
        }
    }
}
