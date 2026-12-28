package io.github.santiagosantofimio.grimoria.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.santiagosantofimio.grimoria.client.model.VoxelPose;
import io.github.santiagosantofimio.grimoria.client.model.VoxelRenderState;
import io.github.santiagosantofimio.grimoria.entity.Familiar;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;

public class FamiliarRenderer<T extends Familiar> extends VoxelMobRenderer<T> {

    private final float size;
    private final int minimumLight;

    public FamiliarRenderer(EntityRendererProvider.Context context, String mesh, float shadow, VoxelPose pose, float size, int minimumLight) {
        super(context, mesh, shadow, pose);
        this.size = size;
        this.minimumLight = minimumLight;
    }

    @Override
    protected void scale(VoxelRenderState state, PoseStack poseStack) {
        poseStack.scale(size, size, size);
    }

    @Override
    protected int getBlockLightLevel(T familiar, BlockPos pos) {
        return Math.max(minimumLight, super.getBlockLightLevel(familiar, pos));
    }
}
