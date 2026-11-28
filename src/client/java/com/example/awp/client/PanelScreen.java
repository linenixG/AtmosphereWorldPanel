package com.example.awp.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;

public class PanelScreen extends Screen {
    private int currentTab = 0; 

    // Теперь мы просто храним инфу, а не применяем эффекты напрямую
    private boolean nightVision = false;
    private boolean invisible = false;
    private boolean speed = false;
    private static boolean timeFrozen = false; // Статик, чтобы помнить состояние

    public PanelScreen() {
        super(Component.literal("AWP - Atmosphere World Panel"));
    }

    @Override
    protected void init() {
        super.init();
        this.clearWidgets();
        
        // Проверяем, какие эффекты уже висят на игроке (чтобы кнопки не сбрасывались)
        if (Minecraft.getInstance().player != null) {
            nightVision = Minecraft.getInstance().player.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
            invisible = Minecraft.getInstance().player.hasEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY);
            speed = Minecraft.getInstance().player.hasEffect(net.minecraft.world.effect.MobEffects.SPEED);
        }

        int panelWidth = 320;
        int panelHeight = 220;
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - panelHeight) / 2;

        this.addRenderableWidget(Button.builder(Component.literal("Игрок"), b -> {
            this.currentTab = 0;
            this.init();
        }).bounds(x + 10, y + 10, 80, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Мир"), b -> {
            this.currentTab = 1;
            this.init();
        }).bounds(x + 100, y + 10, 80, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("X"), b -> this.onClose())
                .bounds(x + panelWidth - 25, y + 5, 20, 20).build());

        if (currentTab == 0) {
            this.addRenderableWidget(Button.builder(
                    Component.literal(nightVision ? "Ночное зрение: ВКЛ" : "Ночное зрение: ВЫКЛ"),
                    b -> {
                        nightVision = !nightVision;
                        // Отправляем команду серверу
                        sendCommand(nightVision ? "effect give @s minecraft:night_vision infinite 1 true" : "effect clear @s minecraft:night_vision");
                        this.init();
                    }
            ).bounds(x + 20, y + 50, 130, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal(invisible ? "Невидимость: ВКЛ" : "Невидимость: ВЫКЛ"),
                    b -> {
                        invisible = !invisible;
                        sendCommand(invisible ? "effect give @s minecraft:invisibility infinite 1 true" : "effect clear @s minecraft:invisibility");
                        this.init();
                    }
            ).bounds(x + 170, y + 50, 130, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal(speed ? "Скорость: ВКЛ" : "Скорость: ВЫКЛ"),
                    b -> {
                        speed = !speed;
                        // Даем 2 уровень скорости (amplifier 1)
                        sendCommand(speed ? "effect give @s minecraft:speed infinite 1 true" : "effect clear @s minecraft:speed");
                        this.init();
                    }
            ).bounds(x + 20, y + 80, 130, 20).build());
            
            this.addRenderableWidget(Button.builder(Component.literal("Исцелить"), b -> {
                // Мгновенное лечение
                sendCommand("effect give @s minecraft:instant_health 1 10 true");
            }).bounds(x + 170, y + 80, 130, 20).build());
        }

        if (currentTab == 1) {
            this.addRenderableWidget(Button.builder(Component.literal("Утро / День"), b -> {
                sendCommand("time set day");
            }).bounds(x + 20, y + 50, 130, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("Ночь"), b -> {
                sendCommand("time set midnight");
            }).bounds(x + 170, y + 50, 130, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal(timeFrozen ? "Время замерло: ВКЛ" : "Время замерло: ВЫКЛ"),
                    b -> {
                        timeFrozen = !timeFrozen;
                        // Замораживаем/размораживаем смену времени
                        sendCommand(timeFrozen ? "gamerule doDaylightCycle false" : "gamerule doDaylightCycle true");
                        this.init();
                    }
            ).bounds(x + 20, y + 80, 280, 20).build());
        }
    }

    // Вспомогательный метод для отправки команд
    private void sendCommand(String cmd) {
        if (Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.connection.sendCommand(cmd);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Темный прозрачный фон (без размытия)
        guiGraphics.fill(0, 0, this.width, this.height, 0x80000000); 
        
        int panelWidth = 320;
        int panelHeight = 220;
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - panelHeight) / 2;
        
        // ЧЕРНО-БЕЛЫЙ ДИЗАЙН
        guiGraphics.fill(x, y, x + panelWidth, y + panelHeight, 0xEE101010); // Темный фон панели
        guiGraphics.fill(x - 2, y - 2, x + panelWidth + 2, y + panelHeight + 2, 0xFFFFFFFF); // Белая рамка

        String title = (currentTab == 0) ? "Настройки игрока" : "Настройки мира";
        guiGraphics.drawCenteredString(this.font, title, this.width / 2, y - 15, 0xFFFFFF);

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false; 
    }
}
