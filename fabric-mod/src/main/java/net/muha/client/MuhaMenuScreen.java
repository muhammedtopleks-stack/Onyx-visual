package net.muha.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MuhaMenuScreen extends Screen {
    private String section = "Visuals";

    public MuhaMenuScreen() { super(Component.literal("Muha Client")); }

    @Override
    protected void init() {
        int left = this.width / 2 - 190;
        int top = Math.max(34, this.height / 2 - 125);
        addTab("Visuals", left, top);
        addTab("HUD", left + 96, top);
        addTab("Cosmetics", left + 192, top);
        addTab("Settings", left + 288, top);
        if (section.equals("Visuals")) {
            addModule("Fullbright", "fullbright", left + 5, top + 55);
            addModule("Zoom", "zoom", left + 195, top + 55);
            addModule("No View Bobbing", "no_view_bobbing", left + 5, top + 92);
        }
        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(this.width / 2 - 65, this.height - 42, 130, 24).build());
    }

    private void addTab(String name, int x, int y) {
        this.addRenderableWidget(Button.builder(Component.literal(name), b -> {
            section = name;
            clearWidgets();
            init();
        }).bounds(x, y, 88, 26).build());
    }

    private void addModule(String label, String id, int x, int y) {
        this.addRenderableWidget(Button.builder(moduleLabel(label, id), b -> {
            MuhaModules.toggle(id);
            b.setMessage(moduleLabel(label, id));
        }).bounds(x, y, 180, 28).build());
    }

    private Component moduleLabel(String label, String id) {
        return Component.literal(label + ": " + (MuhaModules.enabled(id) ? "ВКЛ" : "ВЫКЛ"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        // Do not call Screen.renderBackground(): on 1.21.11 it invokes the
        // frame blur pipeline, which can conflict with other rendering mods.
        graphics.fill(0, 0, this.width, this.height, 0xE6101018);
        graphics.drawCenteredString(this.font, "MUHA CLIENT", this.width / 2, 12, 0xC4A8FF);
        graphics.drawCenteredString(this.font, section, this.width / 2, 66, 0xFFFFFF);
        if (section.equals("Visuals")) {
            graphics.drawCenteredString(this.font, "Клиентские визуальные настройки", this.width / 2, 142, 0xA0A0B0);
            graphics.drawCenteredString(this.font, "Меню открывается клавишей Right Shift", this.width / 2, 158, 0x808090);
        } else if (section.equals("HUD")) {
            graphics.drawCenteredString(this.font, "HUD-модули будут добавлены отдельными проверенными компонентами.", this.width / 2, 112, 0xA0A0B0);
        } else if (section.equals("Cosmetics")) {
            graphics.drawCenteredString(this.font, "Локальные эффекты; видимость для других зависит от сервера и клиента.", this.width / 2, 112, 0xA0A0B0);
        } else {
            graphics.drawCenteredString(this.font, "Настройки хранятся в config/muha-client.properties.", this.width / 2, 112, 0xA0A0B0);
            graphics.drawCenteredString(this.font, "Клиентские эффекты не обходят серверные правила.", this.width / 2, 130, 0xA0A0B0);
        }
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
