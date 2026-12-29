package net.muha.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MuhaMenuScreen extends Screen {
    private String section = "Visuals";
    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;

    public MuhaMenuScreen() { super(Component.literal("Muha Client")); }

    @Override
    protected void init() {
        clearWidgets();
        panelWidth = Math.min(900, this.width - 32);
        panelHeight = Math.min(560, this.height - 32);
        panelLeft = (this.width - panelWidth) / 2;
        panelTop = (this.height - panelHeight) / 2;

        String[] sections = {"Visuals", "HUD", "PvP", "Utilities", "Cosmetics", "Configs", "Settings"};
        for (int i = 0; i < sections.length; i++) {
            final String name = sections[i];
            int y = panelTop + 86 + i * 38;
            this.addRenderableWidget(Button.builder(Component.literal(name), b -> {
                section = name;
                init();
            }).bounds(panelLeft + 16, y, 142, 28).build());
        }

        int contentX = panelLeft + 184;
        int contentW = panelWidth - 208;
        if (section.equals("Visuals")) {
            addModule("Fullbright", "fullbright", contentX, panelTop + 154, contentW);
            addModule("Zoom", "zoom", contentX, panelTop + 222, contentW);
            addModule("No View Bobbing", "no_view_bobbing", contentX, panelTop + 290, contentW);
        }

        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(panelLeft + panelWidth - 116, panelTop + panelHeight - 42, 96, 26).build());
    }

    private void addModule(String label, String id, int x, int y, int width) {
        this.addRenderableWidget(Button.builder(moduleLabel(label, id), b -> {
            MuhaModules.toggle(id);
            b.setMessage(moduleLabel(label, id));
        }).bounds(x + 12, y + 30, Math.min(230, width - 24), 28).build());
    }

    private Component moduleLabel(String label, String id) {
        return Component.literal(label + "  •  " + (MuhaModules.enabled(id) ? "ВКЛЮЧЕНО" : "ВЫКЛЮЧЕНО"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // Avoid the vanilla blur pipeline: it conflicts with some rendering mods.
        g.fill(0, 0, this.width, this.height, 0xC9000000);
        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xF0141722);
        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 58, 0xFF1D2230);
        g.fill(panelLeft, panelTop + 58, panelLeft + 168, panelTop + panelHeight, 0xFF11151E);
        g.fill(panelLeft + 168, panelTop + 58, panelLeft + 170, panelTop + panelHeight, 0xFF343B4D);

        g.drawString(this.font, "MUHA CLIENT", panelLeft + 20, panelTop + 16, 0xFFE5E9F2, false);
        g.drawString(this.font, "FABRIC  •  1.21.11", panelLeft + 20, panelTop + 34, 0xFF929DB2, false);
        g.drawString(this.font, section.toUpperCase(), panelLeft + 190, panelTop + 82, 0xFFFFFFFF, false);
        g.drawString(this.font, "Клиентские настройки и визуальные модули", panelLeft + 190, panelTop + 101, 0xFF9AA5B8, false);

        if (section.equals("Visuals")) {
            drawModuleCard(g, panelLeft + 196, panelTop + 142, panelWidth - 220, "FULLBRIGHT", "Повышенная яркость мира");
            drawModuleCard(g, panelLeft + 196, panelTop + 210, panelWidth - 220, "ZOOM", "Приближение камеры");
            drawModuleCard(g, panelLeft + 196, panelTop + 278, panelWidth - 220, "NO VIEW BOBBING", "Отключение покачивания камеры");
            g.drawString(this.font, "Изменения сохраняются в настройках клиента.", panelLeft + 208, panelTop + 350, 0xFF929DB2, false);
        } else {
            String description = switch (section) {
                case "HUD" -> "HUD-модули и редактор расположения ещё не реализованы.";
                case "PvP" -> "Раздел предназначен только для разрешённых визуальных настроек интерфейса.";
                case "Utilities" -> "Полезные клиентские инструменты находятся в разработке.";
                case "Cosmetics" -> "Косметические эффекты пока не реализованы.";
                case "Configs" -> "Менеджер конфигураций пока не реализован.";
                case "Settings" -> "Дополнительные настройки, цвета и горячие клавиши ещё не реализованы.";
                default -> "Раздел в разработке.";
            };
            g.fill(panelLeft + 196, panelTop + 142, panelLeft + panelWidth - 24, panelTop + 214, 0xFF202635);
            g.drawString(this.font, description, panelLeft + 212, panelTop + 174, 0xFFD5DCE8, false);
        }
        super.render(g, mouseX, mouseY, delta);
    }

    private void drawModuleCard(GuiGraphics g, int x, int y, int width, String title, String subtitle) {
        g.fill(x, y, x + width, y + 62, 0xFF202635);
        g.fill(x, y, x + 3, y + 62, 0xFF8C75E8);
        g.drawString(this.font, title, x + 14, y + 12, 0xFFE5E9F2, false);
        g.drawString(this.font, subtitle, x + 14, y + 31, 0xFF9AA5B8, false);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
