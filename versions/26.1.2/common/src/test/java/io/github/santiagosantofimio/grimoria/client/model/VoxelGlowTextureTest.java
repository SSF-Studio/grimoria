package io.github.santiagosantofimio.grimoria.client.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

class VoxelGlowTextureTest {

    @ParameterizedTest
    @ValueSource(strings = {"rogue_mage", "grimoire_warden", "wandering_tome", "ink_golem", "archivist", "familiar_tome", "familiar_golem"})
    void glowNeverDarkensTheBody(String name) throws IOException {
        BufferedImage body = texture(name);
        BufferedImage glow = texture(name + "_glow");

        int lit = 0;
        for (int y = 0; y < glow.getHeight(); y++) {
            for (int x = 0; x < glow.getWidth(); x++) {
                if (glow.getRGB(x, y) >>> 24 != 0) {
                    assertEquals(body.getRGB(x, y), glow.getRGB(x, y), x + "," + y);
                    lit++;
                }
            }
        }
        assertNotEquals(0, lit);
    }

    private static BufferedImage texture(String name) throws IOException {
        try (InputStream input = VoxelGlowTextureTest.class.getResourceAsStream("/assets/grimoria/textures/entity/" + name + ".png")) {
            return ImageIO.read(input);
        }
    }
}
