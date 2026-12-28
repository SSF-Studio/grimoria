package io.github.santiagosantofimio.grimoria.client;

import io.github.santiagosantofimio.grimoria.Constants;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class ModKeys {

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Constants.id("main"));

    public static final KeyMapping CYCLE_SPELL = new KeyMapping(
            "key.grimoria.cycle_spell", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);

    public static final KeyMapping FAMILIAR = new KeyMapping(
            "key.grimoria.familiar", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, CATEGORY);

    private ModKeys() {
    }
}
