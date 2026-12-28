package io.github.santiagosantofimio.grimoria;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import io.github.santiagosantofimio.grimoria.network.FamiliarSyncPayload;
import io.github.santiagosantofimio.grimoria.network.FamiliarKeyPayload;
import io.github.santiagosantofimio.grimoria.client.ClientFamiliar;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import io.github.santiagosantofimio.grimoria.client.ClientEntities;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import io.github.santiagosantofimio.grimoria.client.AltarScreen;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.client.ManaHud;
import io.github.santiagosantofimio.grimoria.client.ModKeys;
import io.github.santiagosantofimio.grimoria.network.CycleSpellPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import io.github.santiagosantofimio.grimoria.menu.AltarMenu;
import net.minecraft.client.gui.screens.MenuScreens;

public class GrimoriaClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, ResourceKey.create(ClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(ModRegistries.ALTAR_MENU.get())), (MenuScreens.ScreenConstructor<AltarMenu, AltarScreen>) AltarScreen::new);
        ClientPlayNetworking.registerGlobalReceiver(ManaSyncPayload.TYPE, (payload, context) -> ClientMana.onSync(payload));
        ClientPlayNetworking.registerGlobalReceiver(FamiliarSyncPayload.TYPE, (payload, context) -> ClientFamiliar.onSync(payload));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientMana.reset());
        HudElementRegistry.addLast(Constants.id("mana_hud"), graphics -> ManaHud.render(graphics));
        ClientEntities.renderers(new ClientEntities.RendererSink() {
            @Override
            public <T extends Entity> void accept(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, ResourceKey.create(ClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type)), provider);
            }
        });
        ClientEntities.blockRenderers(new ClientEntities.BlockRendererSink() {
            @Override
            public <T extends BlockEntity, S extends BlockEntityRenderState> void accept(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
                Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)), provider);
            }
        });
        KeyMappingHelper.registerKeyMapping(ModKeys.CYCLE_SPELL);
        KeyMappingHelper.registerKeyMapping(ModKeys.FAMILIAR);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (ModKeys.CYCLE_SPELL.consumeClick()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(CycleSpellPayload.INSTANCE);
                }
            }
            while (ModKeys.FAMILIAR.consumeClick()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(FamiliarKeyPayload.INSTANCE);
                }
            }
        });
    }
}
