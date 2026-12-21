package io.github.santiagosantofimio.grimoria.client.render;

import io.github.santiagosantofimio.grimoria.client.model.VoxelPoses;
import io.github.santiagosantofimio.grimoria.entity.WanderingTome;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;

public class TomeRenderer extends VoxelMobRenderer<WanderingTome> {

    public TomeRenderer(EntityRendererProvider.Context context) {
        super(context, "wandering_tome", 0.2F, VoxelPoses.tome());
    }

    @Override
    protected int getBlockLightLevel(WanderingTome tome, BlockPos pos) {
        return 12;
    }
}
