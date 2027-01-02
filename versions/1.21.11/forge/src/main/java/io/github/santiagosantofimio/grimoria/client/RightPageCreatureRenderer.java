package io.github.santiagosantofimio.grimoria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.pip.GuiEntityRenderer;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.gui.render.state.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class RightPageCreatureRenderer extends PictureInPictureRenderer<RightPageCreature> {

    private final CreatureDrawer drawer;

    public RightPageCreatureRenderer(MultiBufferSource.BufferSource buffers, EntityRenderDispatcher dispatcher) {
        super(buffers);
        drawer = new CreatureDrawer(buffers, dispatcher);
    }

    public static void paint(GuiGraphics graphics, EntityRenderState state, float scale, Vector3f offset, Quaternionf rotation, int left, int top, int right, int bottom) {
        if (left + right <= graphics.guiWidth()) {
            graphics.submitEntityRenderState(state, scale, offset, rotation, null, left, top, right, bottom);
            return;
        }
        graphics.getRenderState().submitPicturesInPictureState(new RightPageCreature(
                new GuiEntityRenderState(state, offset, rotation, null, left, top, right, bottom, scale, null)));
    }

    @Override
    public Class<RightPageCreature> getRenderStateClass() {
        return RightPageCreature.class;
    }

    @Override
    protected void renderToTexture(RightPageCreature state, PoseStack pose) {
        drawer.renderToTexture(state.creature(), pose);
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2.0F;
    }

    @Override
    protected String getTextureLabel() {
        return "grimoria right page creature";
    }

    @Override
    public void close() {
        super.close();
        drawer.close();
    }

    private static final class CreatureDrawer extends GuiEntityRenderer {

        private CreatureDrawer(MultiBufferSource.BufferSource buffers, EntityRenderDispatcher dispatcher) {
            super(buffers, dispatcher);
        }

        @Override
        protected void renderToTexture(GuiEntityRenderState state, PoseStack pose) {
            super.renderToTexture(state, pose);
        }
    }
}
