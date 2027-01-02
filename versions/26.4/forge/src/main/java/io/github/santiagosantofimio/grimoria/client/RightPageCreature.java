package io.github.santiagosantofimio.grimoria.client;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

public record RightPageCreature(GuiEntityRenderState creature) implements PictureInPictureRenderState {

    @Override
    public int x0() {
        return creature.x0();
    }

    @Override
    public int x1() {
        return creature.x1();
    }

    @Override
    public int y0() {
        return creature.y0();
    }

    @Override
    public int y1() {
        return creature.y1();
    }

    @Override
    public float scale() {
        return creature.scale();
    }

    @Override
    public ScreenRectangle scissorArea() {
        return creature.scissorArea();
    }

    @Override
    public ScreenRectangle bounds() {
        return creature.bounds();
    }
}
