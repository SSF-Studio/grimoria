package io.github.santiagosantofimio.grimoria.client;

import io.github.santiagosantofimio.grimoria.Constants;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public final class ModKeys {

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Constants.id("main"));

    public static final KeyMapping CYCLE_SPELL = new KeyMapping(
            "key.grimoria.cycle_spell", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, CATEGORY);

    public static final KeyMapping FAMILIAR = new KeyMapping(
            "key.grimoria.familiar", InputConstants.Type.KEYBOARD, InputConstants.KEY_H, CATEGORY);

    private ModKeys() {
    }
}
