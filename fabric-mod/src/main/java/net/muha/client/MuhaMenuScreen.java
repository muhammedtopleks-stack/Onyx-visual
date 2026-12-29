package net.muha.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.ArrayList;
import java.util.List;

public final class MuhaMenuScreen extends Screen {
    private EditBox search;
    private int left, top, panelWidth, panelHeight;
    private final List<ModuleEntry> moduleEntries = new ArrayList<>();

    private record ModuleEntry(Button button, String searchableText) {}

    public MuhaMenuScreen() { super(Component.literal("Muha Client")); }

    @Override
    protected void init() {
        clearWidgets();
        moduleEntries.clear();
        panelWidth = Math.min(960, super.width - 24);
        panelHeight = Math.min(570, super.height - 24);
        left = (super.width - panelWidth) / 2;
        top = (super.height - panelHeight) / 2;

        int gap = 12;
        int columnWidth = (panelWidth - 40 - gap * 3) / 4;
        int x1 = left + 20;
        int x2 = x1 + columnWidth + gap;
        int x3 = x2 + columnWidth + gap;
        int x4 = x3 + columnWidth + gap;
        int cardTop = top + 94;

        // RealVisual-inspired ClickGUI: compact category columns, module rows and bottom search.
        addColumnHeader("VISUALS", x1, cardTop, columnWidth);
        addColumnHeader("HUD", x2, cardTop, columnWidth);
        addColumnHeader("COSMETICS", x3, cardTop, columnWidth);
        addColumnHeader("UTILITIES", x4, cardTop, columnWidth);

        addWorkingModule("Fullbright", "fullbright", "Яркость мира", x1, cardTop + 38, columnWidth);
        addWorkingModule("Zoom", "zoom", "Приближение камеры", x1, cardTop + 78, columnWidth);
        addWorkingModule("No View Bobbing", "no_view_bobbing", "Без покачивания камеры", x1, cardTop + 118, columnWidth);
        addPlannedModule("Block Overlay", "Обводка выбранного блока", x1, cardTop + 158, columnWidth);
        addPlannedModule("Chunk Animator", "Анимация загрузки чанков", x1, cardTop + 198, columnWidth);
        addPlannedModule("Item Physics", "Физика выпавших предметов", x1, cardTop + 238, columnWidth);
        addPlannedModule("Freelook", "Свободный обзор камеры", x1, cardTop + 278, columnWidth);
        addPlannedModule("Custom Sky", "Время суток и небо", x1, cardTop + 318, columnWidth);

        addPlannedModule("FPS", "Счётчик кадров", x2, cardTop + 38, columnWidth);
        addPlannedModule("Ping", "Задержка соединения", x2, cardTop + 78, columnWidth);
        addPlannedModule("Coordinates", "Координаты игрока", x2, cardTop + 118, columnWidth);
        addPlannedModule("Keystrokes", "Отображение нажатий", x2, cardTop + 158, columnWidth);
        addPlannedModule("Crosshair", "Настраиваемый прицел", x2, cardTop + 198, columnWidth);
        addPlannedModule("Inventory HUD", "Слоты инвентаря на экране", x2, cardTop + 238, columnWidth);

        addPlannedModule("Trails", "Декоративные шлейфы", x3, cardTop + 38, columnWidth);
        addPlannedModule("Jump Circles", "Круги при прыжке", x3, cardTop + 78, columnWidth);
        addPlannedModule("World Particles", "Декоративные частицы", x3, cardTop + 118, columnWidth);
        addPlannedModule("China Hat", "Косметический аксессуар", x3, cardTop + 158, columnWidth);
        addPlannedModule("Visual Studio", "Темы и палитры клиента", x3, cardTop + 198, columnWidth);

        addPlannedModule("Shulker Preview", "Просмотр содержимого шалкера", x4, cardTop + 38, columnWidth);
        addPlannedModule("Streamer Mode", "Скрытие личных данных на HUD", x4, cardTop + 78, columnWidth);
        addPlannedModule("Configs", "Локальные профили настроек", x4, cardTop + 118, columnWidth);
        addPlannedModule("Mention Alert", "Звук при упоминании ника", x4, cardTop + 158, columnWidth);

        search = new EditBox(this.font, left + 20, top + panelHeight - 54, panelWidth - 40, 30,
                Component.literal("Поиск модулей"));
        search.setHint(Component.literal("Поиск модулей..."));
        search.setResponder(this::filterModules);
        addRenderableWidget(search);
        addRenderableWidget(Button.builder(Component.literal("×"), b -> onClose())
                .bounds(left + panelWidth - 42, top + 12, 28, 26).build());
    }

    private void addColumnHeader(String title, int x, int y, int w) {
        // Header is drawn in render; no widget needed.
    }

    private void addWorkingModule(String title, String id, String subtitle, int x, int y, int w) {
        addRenderableWidget(Button.builder(moduleText(title, id), b -> {
            MuhaModules.toggle(id);
            b.setMessage(moduleText(title, id));
        }).bounds(x, y, w, 34).build());
    }

    private Component moduleText(String title, String id) {
        return Component.literal(title + "   " + (MuhaModules.enabled(id) ? "●" : "○"));
    }

    private void addPlannedModule(String title, String subtitle, int x, int y, int w) {
        addRenderableWidget(Button.builder(Component.literal(title + "   ···"), b -> {})
                .bounds(x, y, w, 34).build());
    }

    private void filterModules(String value) {
        String query = value.toLowerCase(Locale.ROOT).trim();
        for (var child : children()) {
            if (child instanceof Button button) {
                String label = button.getMessage().getString();
                if (label.equals("×")) continue;
                boolean isModule = label.contains("●") || label.contains("○") || label.contains("(скоро)");
                if (isModule) {
                    boolean matches = query.isEmpty() || label.toLowerCase(Locale.ROOT).contains(query);
                    button.visible = matches;
                    button.active = matches && !label.contains("(скоро)");
                }
            }
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, this.width, this.height, 0xD9000000);
        g.fill(left, top, left + panelWidth, top + panelHeight, 0xFF10141E);
        g.fill(left, top, left + panelWidth, top + 48, 0xFF191F2C);
        g.drawString(this.font, "MUHA CLIENT", left + 20, top + 12, 0xFFF0F2FA, false);
        g.drawString(this.font, "FABRIC  •  VISUAL CLIENT", left + 150, top + 16, 0xFF8F9BB1, false);
        g.drawString(this.font, "RIGHT SHIFT", left + panelWidth - 112, top + 16, 0xFF8F9BB1, false);

        int gap = 12;
        int cw = (panelWidth - 40 - gap * 3) / 4;
        int[] xs = {left + 20, left + 20 + cw + gap, left + 20 + (cw + gap) * 2, left + 20 + (cw + gap) * 3};
        String[] heads = {"VISUALS", "HUD", "COSMETICS", "UTILITIES"};
        for (int i = 0; i < 4; i++) {
            int x = xs[i];
            g.fill(x, top + 82, x + cw, top + panelHeight - 66, 0xFF171D29);
            g.fill(x, top + 82, x + cw, top + 113, 0xFF222B3B);
            g.drawString(this.font, heads[i], x + 10, top + 94, 0xFFDDE3F0, false);
        }
        g.drawString(this.font, "Поиск по функциям", left + 20, top + panelHeight - 68, 0xFF8995AA, false);
        g.drawString(this.font, "ЛКМ — переключить  •  дополнительные настройки появятся вместе с модулями",
                left + 20, top + panelHeight - 16, 0xFF77849A, false);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
