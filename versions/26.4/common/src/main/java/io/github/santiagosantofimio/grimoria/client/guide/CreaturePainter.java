package io.github.santiagosantofimio.grimoria.client.guide;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@FunctionalInterface
public interface CreaturePainter {

    void paint(GuiGraphicsExtractor graphics, EntityRenderState state, float scale, Vector3f offset, Quaternionf rotation, int left, int top, int right, int bottom);
}
