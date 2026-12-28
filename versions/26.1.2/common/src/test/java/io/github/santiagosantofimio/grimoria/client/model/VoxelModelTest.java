package io.github.santiagosantofimio.grimoria.client.model;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

class VoxelModelTest {

    private static final float PIXEL = 1.0F / 16.0F;
    private static final int LIGHT = 7;
    private static final int OVERLAY = 9;
    private static final int COLOR = 0x80402010;

    @ParameterizedTest
    @ValueSource(strings = {"wisp", "rogue_mage", "grimoire_warden", "wandering_tome", "ink_golem", "archivist", "familiar_tome", "familiar_golem"})
    void bodyDrawsEveryQuadInPlace(String name) {
        assertDrawsMesh(VoxelMesh.load(name), false);
    }

    @ParameterizedTest
    @ValueSource(strings = {"wisp", "rogue_mage", "grimoire_warden", "wandering_tome", "ink_golem", "archivist", "familiar_tome", "familiar_golem"})
    void glowDrawsOnlyGlowingQuadsInPlace(String name) {
        assertDrawsMesh(VoxelMesh.load(name), true);
    }

    @ParameterizedTest
    @ValueSource(strings = {"wisp", "rogue_mage", "grimoire_warden", "wandering_tome", "ink_golem", "archivist", "familiar_tome", "familiar_golem"})
    void geometryNeverDependsOnVanillaCubeFaces(String name) {
        VoxelModel model = VoxelModel.of(VoxelMesh.load(name), VoxelModelTest::still, false);

        model.root().visit(new PoseStack(), (pose, path, index, cube) -> {
            assertEquals(VoxelCube.class, cube.getClass(), path);
            assertEquals(0, cube.polygons.length, path);
        });
    }

    private static void assertDrawsMesh(VoxelMesh mesh, boolean glowOnly) {
        PoseStack stack = new PoseStack();
        stack.translate(1.0F, 2.0F, 3.0F);
        stack.last().rotate(new Quaternionf().rotationZYX(0.4F, 0.7F, -0.3F));
        PoseStack.Pose pose = stack.last();
        List<float[]> expected = new ArrayList<>();
        for (VoxelMesh.Part part : mesh.parts()) {
            for (VoxelMesh.Quad quad : part.quads) {
                if (glowOnly && !quad.glowing) {
                    continue;
                }
                Vector3f normal = pose.transformNormal(quad.normalX, quad.normalY, quad.normalZ, new Vector3f());
                for (int at = 0; at < quad.corners.length; at += 5) {
                    Vector3f corner = pose.pose().transformPosition(quad.corners[at] * PIXEL, quad.corners[at + 1] * PIXEL,
                            quad.corners[at + 2] * PIXEL, new Vector3f());
                    expected.add(new float[]{corner.x(), corner.y(), corner.z(), COLOR, quad.corners[at + 3], quad.corners[at + 4],
                            OVERLAY, LIGHT, normal.x(), normal.y(), normal.z()});
                }
            }
        }

        List<float[]> drawn = draw(VoxelModel.of(mesh, VoxelModelTest::still, glowOnly), stack);

        assertEquals(expected.size(), drawn.size());
        for (int i = 0; i < expected.size(); i++) {
            assertArrayEquals(expected.get(i), drawn.get(i), 1.0E-4F);
        }
    }

    private static List<float[]> draw(VoxelModel model, PoseStack stack) {
        List<float[]> vertices = new ArrayList<>();
        VertexConsumer consumer = (VertexConsumer) Proxy.newProxyInstance(VertexConsumer.class.getClassLoader(), new Class<?>[]{VertexConsumer.class},
                (proxy, method, arguments) -> {
                    if (arguments.length != 11) {
                        throw new AssertionError(method.toString());
                    }
                    float[] values = new float[arguments.length];
                    for (int i = 0; i < values.length; i++) {
                        values[i] = ((Number) arguments[i]).floatValue();
                    }
                    vertices.add(values);
                    return null;
                });
        model.renderToBuffer(stack, consumer, LIGHT, OVERLAY, COLOR);
        return vertices;
    }

    private static void still(VoxelMesh.Part part, boolean aggressive, float limbSwing, float limbSwingAmount, float age, float attackTime) {
    }
}
