package com.example.awp.client;

import com.example.awp.AWPMod;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class KeybindHandler {
    public static KeyMapping openPanelKey;
    public static boolean freezeTime = false;
    public static long frozenTime = -1;

    public static void register() {
        // 1. Создаём категорию (в 1.21.11 только через .register + Identifier)
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(AWPMod.MOD_ID, "custom_category")
        );

        // 2. Создаём саму кнопку с этой категорией
        openPanelKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.awp.open_panel",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPanelKey.consumeClick()) {
    if (client.screen == null) {
        // ВАЖНО: ставим игру на паузу, чтобы не было краша размытия
        client.pauseGame(true); 
        client.setScreen(new PanelScreen());
    }
}

            if (client.level != null) {
                if (freezeTime) {
                    if (frozenTime == -1) frozenTime = client.level.getDayTime();
                    else client.level.getLevelData().setDayTime(frozenTime);
                } else {
                    frozenTime = -1;
                }
            }
        });
    }
}
