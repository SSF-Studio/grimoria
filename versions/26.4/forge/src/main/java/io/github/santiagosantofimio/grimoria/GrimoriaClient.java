package io.github.santiagosantofimio.grimoria;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import io.github.santiagosantofimio.grimoria.client.ClientEntities;
import io.github.santiagosantofimio.grimoria.menu.AltarMenu;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraftforge.registries.RegisterEvent;
import io.github.santiagosantofimio.grimoria.client.AltarScreen;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.client.ManaHud;
import io.github.santiagosantofimio.grimoria.client.ModKeys;
import io.github.santiagosantofimio.grimoria.client.RightPageCreatureRenderer;
import io.github.santiagosantofimio.grimoria.client.guide.GuidePages;
import io.github.santiagosantofimio.grimoria.platform.ForgeNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterPictureInPictureRendererEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;

public final class GrimoriaClient {

    private GrimoriaClient() {
    }

    public static void init(BusGroup modBus) {
        AddGuiOverlayLayersEvent.BUS.addListener(GrimoriaClient::addOverlayLayers);
        RegisterEvent.getBus(modBus).addListener(GrimoriaClient::registerClientEntries);
        RegisterKeyMappingsEvent.BUS.addListener(GrimoriaClient::registerKeys);
        RegisterPictureInPictureRendererEvent.BUS.addListener(GrimoriaClient::registerCreatureRenderer);
        GuidePages.paintCreaturesWith(RightPageCreatureRenderer::paint);
        TickEvent.ClientTickEvent.Post.BUS.addListener(GrimoriaClient::onClientTick);
        ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(GrimoriaClient::onLoggedOut);
    }

    private static void addOverlayLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(Constants.id("mana_hud"), (graphics, deltaTracker) -> ManaHud.render(graphics));
    }

    private static void registerClientEntries(RegisterEvent event) {
        event.register(ClientRegistries.MENU_SCREEN, helper ->
                helper.register(BuiltInRegistries.MENU.getKey(ModRegistries.ALTAR_MENU.get()), (MenuScreens.ScreenConstructor<AltarMenu, AltarScreen>) AltarScreen::new));
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> ClientEntities.blockRenderers(new ClientEntities.BlockRendererSink() {
            @Override
            public <T extends BlockEntity, S extends BlockEntityRenderState> void accept(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
                helper.register(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), provider);
            }
        }));
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> ClientEntities.renderers(new ClientEntities.RendererSink() {
            @Override
            public <T extends Entity> void accept(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                helper.register(BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
            }
        }));
    }

    private static void registerCreatureRenderer(RegisterPictureInPictureRendererEvent event) {
        event.register(new RightPageCreatureRenderer(Minecraft.getInstance().getEntityRenderDispatcher()));
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(ModKeys.CYCLE_SPELL);
        event.register(ModKeys.FAMILIAR);
    }

    private static void onClientTick(TickEvent.ClientTickEvent.Post event) {
        while (ModKeys.CYCLE_SPELL.consumeClick()) {
            if (Minecraft.getInstance().player != null) {
                ForgeNetwork.sendCycleSpell();
            }
        }
        while (ModKeys.FAMILIAR.consumeClick()) {
            if (Minecraft.getInstance().player != null) {
                ForgeNetwork.sendFamiliarKey();
            }
        }
    }

    private static void onLoggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientMana.reset();
    }
}
