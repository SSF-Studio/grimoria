package io.github.santiagosantofimio.grimoria.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.rendertype.RenderTypes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VoxelModel extends EntityModel<VoxelRenderState> {

    private final VoxelMesh mesh;
    private final VoxelPose pose;

    private VoxelModel(ModelPart root, VoxelMesh mesh, VoxelPose pose) {
        super(root, RenderTypes::entityCutoutNoCull);
        this.mesh = mesh;
        this.pose = pose;
    }

    public static VoxelModel of(VoxelMesh mesh, VoxelPose pose, boolean glowOnly) {
        Map<String, ModelPart> parts = new LinkedHashMap<>();
        for (VoxelMesh.Part part : mesh.parts()) {
            parts.put(part.name, bake(part, glowOnly));
        }
        return new VoxelModel(new ModelPart(List.of(), parts), mesh, pose);
    }

    private static ModelPart bake(VoxelMesh.Part part, boolean glowOnly) {
        List<VoxelMesh.Quad> quads = new ArrayList<>();
        for (VoxelMesh.Quad quad : part.quads) {
            if (!glowOnly || quad.glowing) {
                quads.add(quad);
            }
        }
        List<ModelPart.Cube> cubes = quads.isEmpty() ? List.of() : List.of(new VoxelCube(part, quads));
        ModelPart baked = new ModelPart(cubes, Map.of());
        baked.setInitialPose(PartPose.offset(part.pivotX, part.pivotY, part.pivotZ));
        baked.resetPose();
        return baked;
    }

    @Override
    public void setupAnim(VoxelRenderState state) {
        super.setupAnim(state);
        for (VoxelMesh.Part part : mesh.parts()) {
            part.xRot = 0.0F;
            part.yRot = 0.0F;
            part.zRot = 0.0F;
            part.lift = 0.0F;
            pose.apply(part, state.aggressive, state.walkAnimationPos, state.walkAnimationSpeed, state.ageInTicks, state.attackTime);
            ModelPart baked = root().getChild(part.name);
            baked.xRot = part.xRot;
            baked.yRot = part.yRot;
            baked.zRot = part.zRot;
            baked.y += part.lift;
        }
    }
}
