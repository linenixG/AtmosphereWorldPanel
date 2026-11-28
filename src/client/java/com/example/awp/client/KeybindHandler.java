package com.example.awp.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public class KeybindHandler {
    public static KeyMapping openPanelKey;
    public static boolean freezeTime = false;
    public static long frozenTime = -1;

    public static void register() {
        // В 1.21.11 категории задаются просто строкой, но если это не работает, 
        // используем стандартную "key.categories.misc"
        openPanelKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.awp.open_panel",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "key.categories.misc"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPanelKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new PanelScreen());
            }

            if (client.level != null) {
                if (freezeTime) {
                    // Используем setDayTime напрямую к LevelData
                    if (frozenTime == -1) frozenTime = client.level.getDayTime();
                    else client.level.getLevelData().setDayTime(frozenTime);
                } else {
                    frozenTime = -1;
                }
            }
        });
    }
}
