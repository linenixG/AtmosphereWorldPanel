package com.example.awp.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.client.Minecraft;

public class PanelScreen extends Screen {
    private int currentTab = 0; 

    private boolean nightVision = false;
    private boolean invisible = false;
    private boolean speed = false;

    public PanelScreen() {
        super(Component.literal("AWP - Atmosphere World Panel"));
    }

    @Override
    protected void init() {
        super.init();
        this.clearWidgets();
        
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
                    b -> { nightVision = !nightVision; applyEffects(); this.init(); }
            ).bounds(x + 20, y + 50, 130, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal(invisible ? "Невидимость: ВКЛ" : "Невидимость: ВЫКЛ"),
                    b -> { invisible = !invisible; applyEffects(); this.init(); }
            ).bounds(x + 170, y + 50, 130, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal(speed ? "Скорость: ВКЛ" : "Скорость: ВЫКЛ"),
                    b -> { speed = !speed; applyEffects(); this.init(); }
            ).bounds(x + 20, y + 80, 130, 20).build());
            
            this.addRenderableWidget(Button.builder(Component.literal("Исцелить"), b -> {
                if (Minecraft.getInstance().player != null) Minecraft.getInstance().player.setHealth(20.0F);
            }).bounds(x + 170, y + 80, 130, 20).build());
        }

        if (currentTab == 1) {
            // ОШИБКА 1 ИСПРАВЛЕНА: setDayTime требует long (добавили L в конце)
            this.addRenderableWidget(Button.builder(Component.literal("Утро / День"), b -> {
                if (Minecraft.getInstance().level != null) Minecraft.getInstance().level.setDayTime(1000L);
            }).bounds(x + 20, y + 50, 130, 20).build());

            this.addRenderableWidget(Button.builder(Component.literal("Ночь"), b -> {
                if (Minecraft.getInstance().level != null) Minecraft.getInstance().level.setDayTime(13000L);
            }).bounds(x + 170, y + 50, 130, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal(KeybindHandler.freezeTime ? "Время замерло: ВКЛ" : "Время замерло: ВЫКЛ"),
                    b -> {
                        KeybindHandler.freezeTime = !KeybindHandler.freezeTime;
                        this.init();
                    }
            ).bounds(x + 20, y + 80, 280, 20).build());
        }
    }

    private void applyEffects() {
        if (Minecraft.getInstance().player == null) return;
        var player = Minecraft.getInstance().player;

        if (nightVision) player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false));
        else player.removeEffect(MobEffects.NIGHT_VISION);

        if (invisible) player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, -1, 0, false, false));
        else player.removeEffect(MobEffects.INVISIBILITY);

        // ОШИБКА 2 ИСПРАВЛЕНА: MOVEMENT_SPEED заменен на SPEED
        if (speed) player.addEffect(new MobEffectInstance(MobEffects.SPEED, -1, 1, false, false));
        else player.removeEffect(MobEffects.SPEED);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        
        int panelWidth = 320;
        int panelHeight = 220;
        int x = (this.width - panelWidth) / 2;
        int y = (this.height - panelHeight) / 2;
        
        guiGraphics.fill(x, y, x + panelWidth, y + panelHeight, 0xEE101010); 
        int frameColor = (currentTab == 0) ? 0xFF00FF00 : 0xFF00FFFF; 
        guiGraphics.fill(x - 2, y - 2, x + panelWidth + 2, y + panelHeight + 2, frameColor); 

        String title = (currentTab == 0) ? "Настройки игрока" : "Настройки мира";
        guiGraphics.drawCenteredString(this.font, title, this.width / 2, y - 15, 0xFFFFFF);

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false; 
    }
}
