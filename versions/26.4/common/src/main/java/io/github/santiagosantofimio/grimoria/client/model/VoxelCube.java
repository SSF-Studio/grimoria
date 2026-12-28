package io.github.santiagosantofimio.grimoria.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.List;

final class VoxelCube extends ModelPart.Cube {

    private static final float PIXEL = 1.0F / 16.0F;

    private final List<VoxelMesh.Quad> quads;
    private final float pivotX;
    private final float pivotY;
    private final float pivotZ;

    VoxelCube(VoxelMesh.Part part, List<VoxelMesh.Quad> quads) {
        super(0, 0, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, false, 1.0F, 1.0F, EnumSet.noneOf(Direction.class));
        this.quads = quads;
        this.pivotX = part.pivotX;
        this.pivotY = part.pivotY;
        this.pivotZ = part.pivotZ;
    }

    @Override
    public void compile(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, int color) {
        Matrix4f position = pose.pose();
        Vector3f scratch = new Vector3f();
        for (VoxelMesh.Quad quad : quads) {
            pose.transformNormal(quad.normalX, quad.normalY, quad.normalZ, scratch);
            float normalX = scratch.x();
            float normalY = scratch.y();
            float normalZ = scratch.z();
            float[] values = quad.corners;
            for (int at = 0; at < values.length; at += 5) {
                position.transformPosition((values[at] - pivotX) * PIXEL, (values[at + 1] - pivotY) * PIXEL,
                        (values[at + 2] - pivotZ) * PIXEL, scratch);
                consumer.addVertex(scratch.x(), scratch.y(), scratch.z(), color, values[at + 3], values[at + 4], overlay, light,
                        normalX, normalY, normalZ);
            }
        }
    }
}
