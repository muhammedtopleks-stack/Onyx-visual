package net.muha.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MuhaMenuScreen extends Screen {
    public MuhaMenuScreen() { super(Component.literal("Muha Client")); }

    @Override
    protected void init() {
        int left = this.width / 2 - 150;
        int top = this.height / 2 - 105;
        this.addRenderableWidget(Button.builder(Component.literal("Visuals"), b -> {}).bounds(left, top, 145, 28).build());
        this.addRenderableWidget(Button.builder(Component.literal("HUD"), b -> {}).bounds(left + 155, top, 145, 28).build());
        this.addRenderableWidget(Button.builder(Component.literal("Cosmetics"), b -> {}).bounds(left, top + 36, 145, 28).build());
        this.addRenderableWidget(Button.builder(Component.literal("Settings"), b -> {}).bounds(left + 155, top + 36, 145, 28).build());
        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose()).bounds(left, top + 76, 300, 28).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, "MUHA CLIENT", this.width / 2, this.height / 2 - 92, 0xC4A8FF);
        graphics.drawCenteredString(this.font, "Меню открывается клавишей RIGHT SHIFT", this.width / 2, this.height / 2 + 83, 0xA0A0B0);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
