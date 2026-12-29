package net.muha.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MuhaMenuScreen extends Screen {
    private EditBox search;
    private int left, top, panelWidth, panelHeight;
    private String selectedCategory = "Визуалы";
    private final List<ModuleEntry> moduleEntries = new ArrayList<>();

    private record ModuleEntry(Button button, String searchText, String category) {}

    public MuhaMenuScreen() { super(Component.literal("Muha Client")); }

    @Override
    protected void init() {
        clearWidgets();
        moduleEntries.clear();

        panelWidth = Math.min(940, super.width - 24);
        panelHeight = Math.min(540, super.height - 24);
        left = (super.width - panelWidth) / 2;
        top = (super.height - panelHeight) / 2;

        int sidebarWidth = 174;
        int contentLeft = left + sidebarWidth + 22;
        int contentWidth = panelWidth - sidebarWidth - 42;

        addRenderableWidget(Button.builder(Component.literal("◈  Визуалы"), b -> selectCategory("Визуалы"))
                .bounds(left + 14, top + 104, sidebarWidth - 28, 34)
                .tooltip(Tooltip.create(Component.literal("Графика, камера и визуальные эффекты"))).build());
        addRenderableWidget(Button.builder(Component.literal("▤  HUD"), b -> selectCategory("HUD"))
                .bounds(left + 14, top + 146, sidebarWidth - 28, 34)
                .tooltip(Tooltip.create(Component.literal("Информация и элементы интерфейса на экране"))).build());
        addRenderableWidget(Button.builder(Component.literal("⚙  Утилиты"), b -> selectCategory("Утилиты"))
                .bounds(left + 14, top + 188, sidebarWidth - 28, 34)
                .tooltip(Tooltip.create(Component.literal("Удобные локальные инструменты клиента"))).build());

        search = new EditBox(this.font, contentLeft, top + 58, contentWidth, 30,
                Component.literal("Поиск функций"));
        search.setHint(Component.literal("Поиск функций..."));
        search.setResponder(this::filterModules);
        addRenderableWidget(search);

        int gap = 10;
        int cardWidth = (contentWidth - gap) / 2;
        int y = top + 112;
        int rowHeight = 46;
        addModule("fullbright", "Полная яркость", "Делает игровой мир ярче. Изменяет настройку яркости клиента.", "Визуалы", contentLeft, y, cardWidth, true);
        addModule("zoom", "Приближение", "Приближает изображение камеры для удобного обзора.", "Визуалы", contentLeft + cardWidth + gap, y, cardWidth, true);
        addModule("no_view_bobbing", "Без покачивания", "Отключает покачивание камеры при ходьбе.", "Визуалы", contentLeft, y + rowHeight + 8, cardWidth, true);
        addModule("block_overlay", "Подсветка блока", "Выделяет блок, на который сейчас направлен прицел. Пока не реализовано.", "Визуалы", contentLeft + cardWidth + gap, y + rowHeight + 8, cardWidth, false);
        addModule("chunk_animator", "Анимация чанков", "Добавляет плавную анимацию появления загружаемых чанков. Пока не реализовано.", "Визуалы", contentLeft, y + (rowHeight + 8) * 2, cardWidth, false);
        addModule("item_physics", "Физика предметов", "Меняет отображение выпавших предметов. Пока не реализовано.", "Визуалы", contentLeft + cardWidth + gap, y + (rowHeight + 8) * 2, cardWidth, false);
        addModule("fps", "Счётчик FPS", "Показывает частоту кадров на экране. Пока не реализовано.", "HUD", contentLeft, y, cardWidth, false);
        addModule("ping", "Задержка", "Показывает задержку соединения с сервером. Пока не реализовано.", "HUD", contentLeft + cardWidth + gap, y, cardWidth, false);
        addModule("coordinates", "Координаты", "Показывает текущие координаты игрока. Пока не реализовано.", "HUD", contentLeft, y + rowHeight + 8, cardWidth, false);
        addModule("keystrokes", "Нажатия клавиш", "Показывает нажатые клавиши движения. Пока не реализовано.", "HUD", contentLeft + cardWidth + gap, y + rowHeight + 8, cardWidth, false);
        addModule("crosshair", "Настройка прицела", "Позволяет настроить внешний вид прицела. Пока не реализовано.", "HUD", contentLeft, y + (rowHeight + 8) * 2, cardWidth, false);
        addModule("inventory_hud", "Инвентарь на экране", "Показывает содержимое инвентаря в HUD. Пока не реализовано.", "HUD", contentLeft + cardWidth + gap, y + (rowHeight + 8) * 2, cardWidth, false);
        addModule("shulker_preview", "Просмотр шалкера", "Предпросмотр содержимого шалкера. Пока не реализовано.", "Утилиты", contentLeft, y, cardWidth, false);
        addModule("streamer_mode", "Режим стримера", "Скрывает выбранные личные данные из интерфейса. Пока не реализовано.", "Утилиты", contentLeft + cardWidth + gap, y, cardWidth, false);
        addModule("local_configs", "Локальные профили", "Сохраняет и загружает локальные наборы настроек. Пока не реализовано.", "Утилиты", contentLeft, y + rowHeight + 8, cardWidth, false);
        addModule("mention_alert", "Уведомление об упоминании", "Показывает уведомление, когда в чате упоминают ваш ник. Пока не реализовано.", "Утилиты", contentLeft + cardWidth + gap, y + rowHeight + 8, cardWidth, false);

        addRenderableWidget(Button.builder(Component.literal("×"), b -> onClose())
                .bounds(left + panelWidth - 42, top + 12, 28, 26)
                .tooltip(Tooltip.create(Component.literal("Закрыть меню"))).build());
        applyCategoryAndSearch();
    }

    private void selectCategory(String category) {
        selectedCategory = category;
        applyCategoryAndSearch();
    }

    private void addModule(String id, String title, String description, String category,
                           int x, int y, int w, boolean implemented) {
        Button button = Button.builder(moduleLabel(id, title, implemented), b -> {
            if (implemented && MuhaModules.toggle(id)) b.setMessage(moduleLabel(id, title, true));
        }).bounds(x, y, w, 38)
          .tooltip(Tooltip.create(Component.literal(description)))
          .build();
        if (!implemented) {
            button.active = false;
            button.setMessage(Component.literal(title + "   ···"));
        }
        addRenderableWidget(button);
        moduleEntries.add(new ModuleEntry(button, (title + " " + description).toLowerCase(Locale.ROOT), category));
    }

    private Component moduleLabel(String id, String title, boolean implemented) {
        if (!implemented) return Component.literal(title + "   ···");
        return Component.literal(title + "   " + (MuhaModules.enabled(id) ? "●" : "○"));
    }

    private void applyCategoryAndSearch() {
        String query = search == null ? "" : search.getValue().toLowerCase(Locale.ROOT).trim();
        for (ModuleEntry entry : moduleEntries) {
            boolean visible = entry.category().equals(selectedCategory)
                    && (query.isEmpty() || entry.searchText().contains(query));
            entry.button().visible = visible;
            entry.button().active = visible && !entry.button().getMessage().getString().contains("···");
        }
    }

    private void filterModules(String value) { applyCategoryAndSearch(); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, this.width, this.height, 0xB8000000);
        g.fill(left, top, left + panelWidth, top + panelHeight, 0xFF0D1018);
        g.fill(left, top, left + 174, top + panelHeight, 0xFF111622);
        g.fill(left, top, left + panelWidth, top + 46, 0xFF171D2A);
        g.fill(left + 1, top + 45, left + panelWidth - 1, top + 47, 0xFF713BDB);

        g.drawString(this.font, "MUHA CLIENT", left + 18, top + 16, 0xFFF5F1FF, false);
        g.drawString(this.font, "ВИЗУАЛЬНЫЙ КЛИЕНТ  •  FABRIC", left + 150, top + 18, 0xFF9A91B2, false);
        g.drawString(this.font, "МЕНЮ ФУНКЦИЙ", left + 190, top + 98, 0xFFF0EAFE, false);
        g.drawString(this.font, selectedCategory, left + 190, top + 82, 0xFFAA7BFF, false);

        g.drawString(this.font, "MUHA", left + 18, top + 62, 0xFFB77CFF, false);
        g.drawString(this.font, "Выбери раздел", left + 18, top + 82, 0xFF7F899D, false);
        g.fill(left + 14, top + 100, left + 160, top + 138, selectedCategory.equals("Визуалы") ? 0xFF34205D : 0xFF1A2231);
        g.fill(left + 14, top + 142, left + 160, top + 180, selectedCategory.equals("HUD") ? 0xFF34205D : 0xFF1A2231);
        g.fill(left + 14, top + 184, left + 160, top + 222, selectedCategory.equals("Утилиты") ? 0xFF34205D : 0xFF1A2231);

        int contentLeft = left + 196;
        int contentWidth = panelWidth - 218;
        g.fill(contentLeft, top + 104, contentLeft + contentWidth, top + panelHeight - 22, 0xFF121824);
        g.drawString(this.font, "ЛКМ — включить / выключить   •   Наведи курсор — описание", contentLeft + 10,
                top + panelHeight - 16, 0xFF7F899D, false);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
