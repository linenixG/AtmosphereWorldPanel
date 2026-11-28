package com.example.awp.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.Identifier;
import com.example.awp.AWPMod;
import org.lwjgl.glfw.GLFW;

public class KeybindHandler {
    public static KeyMapping openPanelKey;

    public static void register() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(AWPMod.MOD_ID, "custom_category")
        );

        openPanelKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.awp.open_panel",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPanelKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new PanelScreen());
                }
            }
        });
    }
}
