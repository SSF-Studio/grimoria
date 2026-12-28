package io.github.santiagosantofimio.grimoria.client;

import io.github.santiagosantofimio.grimoria.client.render.FamiliarRenderer;
import io.github.santiagosantofimio.grimoria.ModContent;
import io.github.santiagosantofimio.grimoria.ModEntities;
import io.github.santiagosantofimio.grimoria.client.render.PedestalRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import io.github.santiagosantofimio.grimoria.client.model.VoxelPoses;
import io.github.santiagosantofimio.grimoria.client.render.TomeRenderer;
import io.github.santiagosantofimio.grimoria.client.render.VoxelMobRenderer;
import io.github.santiagosantofimio.grimoria.client.render.WispRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.function.Function;

public final class ClientEntities {

    public interface RendererSink {
        <T extends Entity> void accept(EntityType<? extends T> type, Function<EntityRenderDispatcher, EntityRenderer<T>> provider);
    }

    public interface BlockRendererSink {
        <T extends BlockEntity> void accept(BlockEntityType<T> type, Function<BlockEntityRenderDispatcher, BlockEntityRenderer<? super T>> provider);
    }

    private ClientEntities() {
    }

    public static void blockRenderers(BlockRendererSink sink) {
        sink.accept(ModContent.PEDESTAL_ENTITY.get(), PedestalRenderer::new);
    }

    public static void renderers(RendererSink sink) {
        sink.accept(ModEntities.WISP.get(), WispRenderer::new);
        sink.accept(ModEntities.ROGUE_MAGE.get(), dispatcher -> new VoxelMobRenderer<>(dispatcher, "rogue_mage", 0.5F, VoxelPoses.mage(0.0F)));
        sink.accept(ModEntities.GRIMOIRE_WARDEN.get(), dispatcher -> new VoxelMobRenderer<>(dispatcher, "grimoire_warden", 0.9F, VoxelPoses.mage(1.2F)));
        sink.accept(ModEntities.WANDERING_TOME.get(), TomeRenderer::new);
        sink.accept(ModEntities.ARCHIVIST.get(), dispatcher -> new VoxelMobRenderer<>(dispatcher, "archivist", 0.8F, VoxelPoses.mage(0.0F)));
        sink.accept(ModEntities.INK_GOLEM.get(), dispatcher -> new VoxelMobRenderer<>(dispatcher, "ink_golem", 0.9F, VoxelPoses.golem()));
        sink.accept(ModEntities.FAMILIAR_WISP.get(), dispatcher -> new FamiliarRenderer<>(dispatcher, "wisp", 0.12F, VoxelPoses.wisp(), 0.65F, 15));
        sink.accept(ModEntities.FAMILIAR_TOME.get(), dispatcher -> new FamiliarRenderer<>(dispatcher, "familiar_tome", 0.15F, VoxelPoses.tome(), 0.72F, 12));
        sink.accept(ModEntities.FAMILIAR_GOLEM.get(), dispatcher -> new FamiliarRenderer<>(dispatcher, "familiar_golem", 0.35F, VoxelPoses.golem(), 0.9F, 0));
    }
}
