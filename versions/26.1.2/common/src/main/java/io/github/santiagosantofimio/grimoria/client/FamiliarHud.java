package io.github.santiagosantofimio.grimoria.client;

import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarLevels;
import io.github.santiagosantofimio.grimoria.familiar.FamiliarType;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

public final class FamiliarHud {

    public static final int SLOT = 20;
    private static final int PROGRESS_WIDTH = 34;
    private static final int GAP = 4;
    private static final int PANEL = 0xB0140A24;
    private static final int SHADE = 0xC0140A24;
    private static final int TEXT = 0xFFF1E6FF;
    private static final int TEXT_DIM = 0xFFB7A3DC;
    private static final int READY = 0xFFFFD257;

    private FamiliarHud() {
    }

    public static void render(GuiGraphicsExtractor graphics, Font font, int right, int bottom) {
        ClientFamiliar.shown().ifPresent(type -> draw(graphics, font, type, right - SLOT, bottom - SLOT));
    }

    private static void draw(GuiGraphicsExtractor graphics, Font font, FamiliarType type, int x, int y) {
        int resting = ClientFamiliar.restingSeconds();
        int color = 0xFF000000 | type.color();
        graphics.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, PANEL);
        graphics.outline(x, y, SLOT, SLOT, resting > 0 ? TEXT_DIM : color);
        graphics.blit(RenderPipelines.GUI_TEXTURED, Constants.id("textures/gui/familiar/" + type.id() + ".png"), x + 2, y + 2, 0.0F, 0.0F, 16, 16, 32, 32, 32, 32);
        int textRight = x - GAP;
        if (resting > 0) {
            graphics.fill(x + 2, y + 2, x + SLOT - 2, y + SLOT - 2, SHADE);
            Component time = Component.translatable("hud.grimoria.familiar.resting", resting);
            graphics.text(font, time, textRight - font.width(time), y + 6, TEXT);
            return;
        }
        if (ClientFamiliar.hasDiscountReady()) {
            graphics.fill(x + SLOT - 6, y, x + SLOT, y + 6, 0xFF000000);
            graphics.fill(x + SLOT - 5, y + 1, x + SLOT - 1, y + 5, READY);
        }
        Component level = Component.translatable("hud.grimoria.familiar.level", ClientFamiliar.level());
        boolean growing = ClientFamiliar.level() < FamiliarLevels.MAX_LEVEL;
        graphics.text(font, level, textRight - font.width(level), y + (growing ? 3 : 6), TEXT);
        if (growing) {
            int left = textRight - PROGRESS_WIDTH;
            graphics.fill(left - 1, y + 13, textRight + 1, y + 17, 0xFF000000);
            graphics.fill(left, y + 14, left + (int) Math.round(PROGRESS_WIDTH * ClientFamiliar.progress()), y + 16, color);
        }
    }
}
