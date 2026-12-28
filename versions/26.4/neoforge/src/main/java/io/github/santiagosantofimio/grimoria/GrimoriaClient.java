package io.github.santiagosantofimio.grimoria;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import io.github.santiagosantofimio.grimoria.network.FamiliarKeyPayload;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import io.github.santiagosantofimio.grimoria.client.ClientEntities;
import io.github.santiagosantofimio.grimoria.menu.AltarMenu;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import io.github.santiagosantofimio.grimoria.client.AltarScreen;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.client.ManaHud;
import io.github.santiagosantofimio.grimoria.client.ModKeys;
import io.github.santiagosantofimio.grimoria.network.CycleSpellPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class GrimoriaClient {

    @EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
    public static class ModBus {

        @SubscribeEvent
        public static void registerClientEntries(RegisterEvent event) {
            event.register(ClientRegistries.MENU_SCREEN, helper ->
                    helper.register(BuiltInRegistries.MENU.getKey(ModRegistries.ALTAR_MENU.get()), (MenuScreens.ScreenConstructor<AltarMenu, AltarScreen>) AltarScreen::new));
            event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper ->
                    ClientEntities.blockRenderers(new ClientEntities.BlockRendererSink() {
                        @Override
                        public <T extends BlockEntity, S extends BlockEntityRenderState> void accept(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
                            helper.register(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), provider);
                        }
                    }));
            event.register(ClientRegistries.ENTITY_RENDERER, helper ->
                    ClientEntities.renderers(new ClientEntities.RendererSink() {
                        @Override
                        public <T extends Entity> void accept(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                            helper.register(BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
                        }
                    }));
        }

        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(ModKeys.CYCLE_SPELL);
            event.register(ModKeys.FAMILIAR);
        }

        @SubscribeEvent
        public static void registerLayers(RegisterHudLayersEvent event) {
            event.registerAboveAll(Constants.id("mana_hud"), graphics -> ManaHud.render(graphics));
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (ModKeys.CYCLE_SPELL.consumeClick()) {
            if (Minecraft.getInstance().player != null) {
                ClientPacketDistributor.sendToServer(CycleSpellPayload.INSTANCE);
            }
        }
        while (ModKeys.FAMILIAR.consumeClick()) {
            if (Minecraft.getInstance().player != null) {
                ClientPacketDistributor.sendToServer(FamiliarKeyPayload.INSTANCE);
            }
        }
    }

    @SubscribeEvent
    public static void onLoggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientMana.reset();
    }
}
