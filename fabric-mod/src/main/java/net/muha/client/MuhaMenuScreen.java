package net.muha.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public final class MuhaMenuScreen extends Screen {
    private String section = "Visuals";
    private EditBox search;
    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;

    public MuhaMenuScreen() { super(Component.literal("Muha Client")); }

    @Override
    protected void init() {
        clearWidgets();
        panelWidth = Math.min(920, this.width - 28);
        panelHeight = Math.min(570, this.height - 28);
        panelLeft = (this.width - panelWidth) / 2;
        panelTop = (this.height - panelHeight) / 2;

        String[] sections = {"Visuals", "HUD", "Cosmetics", "Utilities", "Configs", "Settings"};
        for (int i = 0; i < sections.length; i++) {
            final String name = sections[i];
            int y = panelTop + 94 + i * 42;
            this.addRenderableWidget(Button.builder(Component.literal(name), b -> {
                section = name;
                init();
            }).bounds(panelLeft + 18, y, 154, 32).build());
        }

        search = new EditBox(this.font, panelLeft + 202, panelTop + 70, panelWidth - 230, 30,
                Component.literal("Поиск модулей"));
        search.setHint(Component.literal("Поиск модулей..."));
        this.addRenderableWidget(search);

        if (section.equals("Visuals")) {
            addModule("Fullbright", "fullbright", "Повышенная яркость мира", panelTop + 166);
            addModule("Zoom", "zoom", "Приближение камеры", panelTop + 244);
            addModule("No View Bobbing", "no_view_bobbing", "Отключение покачивания камеры", panelTop + 322);
        }

        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(panelLeft + panelWidth - 112, panelTop + panelHeight - 42, 92, 28).build());
    }

    private void addModule(String label, String id, String description, int y) {
        String query = search == null ? "" : search.getValue().toLowerCase(Locale.ROOT);
        if (!query.isBlank() && !label.toLowerCase(Locale.ROOT).contains(query)
                && !description.toLowerCase(Locale.ROOT).contains(query)) return;

        int x = panelLeft + 198;
        int width = panelWidth - 222;
        this.addRenderableWidget(Button.builder(moduleLabel(label, id), b -> {
            MuhaModules.toggle(id);
            b.setMessage(moduleLabel(label, id));
        }).bounds(x + width - 150, y + 18, 132, 30).build());
    }

    private Component moduleLabel(String label, String id) {
        return Component.literal(label + "  •  " + (MuhaModules.enabled(id) ? "ВКЛ" : "ВЫКЛ"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // Solid background avoids conflicts with third-party blur renderers.
        g.fill(0, 0, this.width, this.height, 0xD9000000);
        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xFF11141D);
        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 54, 0xFF191E2A);
        g.fill(panelLeft, panelTop + 54, panelLeft + 184, panelTop + panelHeight, 0xFF0D1018);
        g.fill(panelLeft + 183, panelTop + 54, panelLeft + 185, panelTop + panelHeight, 0xFF293142);
        g.fill(panelLeft + 18, panelTop + 52, panelLeft + 166, panelTop + 54, 0xFF8B78F0);

        g.drawString(this.font, "MUHA CLIENT", panelLeft + 20, panelTop + 13, 0xFFF0F2FA, false);
        g.drawString(this.font, "FABRIC  /  1.21.11", panelLeft + 20, panelTop + 31, 0xFF8994AA, false);
        g.drawString(this.font, section.toUpperCase(Locale.ROOT), panelLeft + 202, panelTop + 16, 0xFFF0F2FA, false);
        g.drawString(this.font, "Right Shift  •  меню клиента", panelLeft + 202, panelTop + 35, 0xFF8994AA, false);

        if (section.equals("Visuals")) {
            drawModuleCard(g, panelLeft + 198, panelTop + 154, panelWidth - 222, "FULLBRIGHT", "Повышенная яркость мира", "VISUAL");
            drawModuleCard(g, panelLeft + 198, panelTop + 232, panelWidth - 222, "ZOOM", "Приближение камеры", "CAMERA");
            drawModuleCard(g, panelLeft + 198, panelTop + 310, panelWidth - 222, "NO VIEW BOBBING", "Отключение покачивания камеры", "CAMERA");
            g.drawString(this.font, "Настройки модулей сохраняются автоматически.", panelLeft + 202, panelTop + 392, 0xFF8994AA, false);
        } else {
            String description = switch (section) {
                case "HUD" -> "Редактор HUD и информационные виджеты будут добавляться отдельными этапами.";
                case "Cosmetics" -> "Декоративные эффекты и косметика будут добавляться отдельными этапами.";
                case "Utilities" -> "Здесь будут безопасные клиентские инструменты и удобства.";
                case "Configs" -> "Здесь появится локальное сохранение и загрузка конфигураций.";
                case "Settings" -> "Здесь будут темы, цвета, анимации и горячие клавиши.";
                default -> "Раздел в разработке.";
            };
            g.fill(panelLeft + 198, panelTop + 154, panelLeft + panelWidth - 24, panelTop + 226, 0xFF1B2230);
            g.drawString(this.font, description, panelLeft + 214, panelTop + 183, 0xFFD7DCE8, false);
        }
        super.render(g, mouseX, mouseY, delta);
    }

    private void drawModuleCard(GuiGraphics g, int x, int y, int width, String title, String subtitle, String tag) {
        g.fill(x, y, x + width, y + 66, 0xFF1B2230);
        g.fill(x, y, x + 3, y + 66, 0xFF8B78F0);
        g.drawString(this.font, title, x + 14, y + 12, 0xFFF0F2FA, false);
        g.drawString(this.font, subtitle, x + 14, y + 32, 0xFF9AA5B8, false);
        g.drawString(this.font, tag, x + width - 62, y + 12, 0xFF8F9BB1, false);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
