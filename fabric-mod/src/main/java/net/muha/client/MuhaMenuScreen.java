package net.muha.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MuhaMenuScreen extends Screen {
    private static final String[] CATEGORIES = {"Визуалы", "HUD", "Утилиты", "Метки", "Друзья", "Конфиги"};
    private static final String[] COLORS = {"purple", "blue", "cyan", "pink", "red", "green"};
    private static final int[] COLOR_VALUES = {0xFF9B5CFF, 0xFF579BFF, 0xFF43D6D0, 0xFFFF70B7, 0xFFFF6868, 0xFF71D69A};
    private final List<Module> modules = new ArrayList<>();
    private final java.util.Map<String, String> searchIndex = new java.util.HashMap<>();
    private List<Module> filteredCache = List.of();
    private String cachedCategory = "";
    private String cachedQuery = null;
    private EditBox search;
    private int left, top, panelWidth, panelHeight, scroll;
    private float smoothScroll, scrollTarget;
    private String category = "Визуалы";
    private Module settingsModule;
    private boolean listeningBind;
    private String hoveredDescription = "Выберите функцию.";
    private boolean showColors;
    private boolean sortAlphabetically;
    private boolean enabledOnly;

    private record Module(String id, String name, String description, String category) {}

    public MuhaMenuScreen() {
        super(Component.literal("Muha Client"));
        add("fullbright", "Полная яркость", "Повышает яркость мира. Переключатель сохраняет настройку между запусками.", "Визуалы");
        add("animations", "Animations", "Плавная анимация предмета в руке от Muha Client.", "Визуалы");
        add("aspect_ratio", "AspectRatio", "Меняет соотношение сторон игрового изображения.", "Визуалы");
        add("block_overlay", "BlockOverlay", "Подсвечивает контур выбранного блока цветом интерфейса.", "Визуалы");
        add("china_hat", "ChinaHat", "Отображает декоративную шляпу над вашим персонажем.", "Визуалы");
        add("chunk_animator", "ChunkAnimator", "Плавное появление загружаемых чанков.", "Визуалы");
        add("zoom", "Приближение", "Приближает изображение, временно сужая поле зрения.", "Визуалы");
        add("no_view_bobbing", "Без покачивания камеры", "Отключает покачивание камеры во время движения.", "Визуалы");
        add("auto_sprint", "Авто-бег", "Удерживает клавишу бега, пока функция включена. Работает в обычном игровом управлении.", "Утилиты");
        add("auto_sneak", "Авто-шифт", "Удерживает клавишу приседания, пока функция включена.", "Утилиты");
        add("hide_hud", "Скрыть интерфейс", "Скрывает стандартный HUD Minecraft. Отключите функцию, чтобы вернуть интерфейс.", "HUD");
        add("disable_auto_jump", "Отключить авто-прыжок", "Отключает автоматический прыжок при столкновении с блоком и возвращает исходную настройку после выключения.", "Утилиты");
        add("hud_fps", "FPS", "Показывает текущую частоту кадров в левом верхнем углу.", "HUD");
        add("hud_ping", "Пинг", "Показывает задержку соединения с сервером в миллисекундах.", "HUD");
        add("hud_coordinates", "Координаты", "Показывает текущие координаты игрока X, Y и Z.", "HUD");
        add("better_near", "Better Near", "Показывает игроков в радиусе 64 блоков, только если между вами есть прямая видимость. Скрытых игроков не обнаруживает.", "HUD");
        add("hud_armor", "Armor", "Показывает надетые части брони и остаток их прочности в процентах.", "HUD");
        add("hud_cooldowns", "Cooldowns", "Показывает активную перезарядку предметов на панели быстрого доступа и оставшееся время в процентах.", "HUD");
        add("hud_inventory", "Inventory", "Показывает список предметов из инвентаря и их количество в правой нижней части экрана.", "HUD");
        add("hud_keystrokes", "Keystrokes", "Показывает нажатия WASD и пробела в небольшом HUD-блоке.", "HUD");
        add("hud_clock", "Часы", "Показывает текущее системное время в левом верхнем углу.", "HUD");
        add("hud_direction", "Направление", "Показывает сторону света и текущий угол поворота камеры.", "HUD");
        add("hud_biome", "Биом", "Показывает название биома, в котором находится игрок.", "HUD");
        add("hud_world_time", "Время мира", "Показывает игровое время текущего мира, а не системные часы компьютера.", "HUD");
        add("hud_effects", "Эффекты", "Показывает активные эффекты зелий и оставшееся время.", "HUD");
        add("hud_keybinds", "Keybinds HUD", "Показывает включённые модули и назначенные на них клавиши.", "HUD");
        add("hud_health", "Health HUD", "Показывает текущее и максимальное здоровье игрока.", "HUD");
        add("hud_hunger", "Hunger HUD", "Показывает уровень сытости от 0 до 20.", "HUD");
        add("hud_speed", "Speed HUD", "Показывает текущую горизонтальную скорость игрока в метрах в секунду.", "HUD");
        add("hud_experience", "Experience HUD", "Показывает уровень опыта и заполнение текущей полосы опыта.", "HUD");
        add("hud_air", "Air HUD", "Показывает оставшийся запас воздуха под водой в процентах.", "HUD");
        add("hud_saturation", "Saturation HUD", "Показывает текущий уровень насыщения еды.", "HUD");
        add("mace_smash", "Mace Smash", "Показывает высоту падения, пока булава находится в руке. Это только информационный HUD.", "Визуалы");
        add("self_nametag", "Self Nametag", "Показывает ваш ник сверху экрана.", "Визуалы");
        add("arrow_swap", "Arrow Swap", "По назначенной клавише выбирает первый слот панели быстрого доступа со стрелами. Не использует предмет автоматически.", "Утилиты");
        add("pearl_swap", "Pearl Swap", "По назначенной клавише выбирает слот с эндер-жемчугом на панели быстрого доступа.", "Утилиты");
        add("totem_counter", "Totem Counter", "Показывает общее количество тотемов в инвентаре и второй руке.", "HUD");
        add("pearl_counter", "Pearl Counter", "Показывает общее количество эндер-жемчуга в инвентаре.", "HUD");
        add("arrow_counter", "Arrow Counter", "Показывает общее количество стрел в инвентаре.", "HUD");
        add("golden_apple_swap", "Golden Apple Swap", "По назначенной клавише выбирает слот с золотым яблоком на панели быстрого доступа.", "Утилиты");
        add("streamer_mode", "Streamer Mode", "Скрывает координаты, пинг, биом, ближайших игроков и активные бинды из HUD-трансляции.", "HUD");
        add("hud_dimension", "Измерение", "Показывает текущее измерение: обычный мир, Незер или Энд.", "HUD");
        add("hud_chunk", "Координаты чанка", "Показывает координаты чанка, в котором находится игрок.", "HUD");
        add("hud_held_item", "Предмет в руке", "Показывает название предмета в основной руке и количество в стаке.", "HUD");
        add("hud_durability", "Прочность предмета", "Показывает процент прочности предмета в основной руке, если он изнашивается.", "HUD");
        add("hud_day_counter", "День мира", "Показывает номер игрового дня в текущем мире.", "HUD");
        add("custom_crosshair", "Crosshair", "Добавляет поверх стандартного прицела тонкий цветной прицел Muha по центру экрана.", "Визуалы");
        add("clear_sky", "Чистое небо", "Локально убирает дождь и грозу только на вашем клиенте. Погоду сервера не меняет.", "Визуалы");
        add("custom_world", "CustomWorld", "Добавляет мягкое локальное осветление мира; не меняет серверное время или погоду.", "Визуалы");
        add("custom_hand", "CustomHand", "Меняет положение и наклон предметов в руках от первого лица.", "Визуалы");
        add("custom_swords", "CustomSwords", "Отдельная анимация и положение мечей в руках от первого лица.", "Визуалы");
        add("entity_boxes", "EntityBoxes", "Рисует рамки вокруг игроков, которых вы видите напрямую; не показывает скрытых за стенами.", "Визуалы");
        add("friend_esp", "FriendESP", "Выделяет рамками добавленных в список друзей игроков, только если они находятся в прямой видимости.", "Визуалы");
        add("hit_color", "HitColor", "Меняет цвет короткого индикатора прицела, когда выбранная цель получает урон. Цвет берётся из акцента меню.", "Визуалы");
        add("jump_circles", "JumpCircles", "Показывает затухающий круг под ногами при прыжке. Эффект виден только локально.", "Визуалы");
        add("kill_effect", "KillEffect", "Показывает затухающий круг на месте существа, побеждённого вами. Только косметический эффект.", "Визуалы");
        add("time_changer", "TimeChanger", "Локально устанавливает визуальное время мира на полдень; время сервера не меняется.", "Визуалы");
        add("accent_color", "Цвет интерфейса", "Выберите цвет акцента меню: фиолетовый, синий, бирюзовый и другие.", "Визуалы");
    }

    private void add(String id, String name, String description, String category) {
        Module module = new Module(id, name, description, category);
        modules.add(module);
        searchIndex.put(id, (name + " " + description).toLowerCase(Locale.ROOT));
        cachedQuery = null;
    }

    @Override protected void init() {
        panelWidth = Math.min(650, width - 28);
        panelHeight = Math.min(390, height - 28);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        search = new EditBox(font, left + 178, top + 17, Math.max(100, panelWidth - 430), 20, Component.literal("Поиск"));
        search.setHint(Component.literal("Поиск функций"));
        addRenderableWidget(search);
        scroll = 0;
        smoothScroll = 0;
        scrollTarget = 0;
    }

    private static void round(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
        if (w <= 0 || h <= 0) return;
        int r = Math.max(0, Math.min(radius, Math.min(w / 2, h / 2)));
        for (int row = 0; row < h; row++) {
            int inset = 0;
            if (row < r) {
                double dy = r - row - 0.5;
                inset = r - (int)Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)));
            } else if (row >= h - r) {
                double dy = row - (h - r) + 0.5;
                inset = r - (int)Math.floor(Math.sqrt(Math.max(0, r * r - dy * dy)));
            }
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    private int accent() { return MuhaModules.accentColor(); }
    private int enabledCount() {
        int count = 0;
        for (Module module : modules) if (!module.id.equals("accent_color") && MuhaModules.enabled(module.id)) count++;
        return count;
    }
    private int categoryCount(String name) {
        int count = 0;
        for (Module module : modules) if (module.category.equals(name)) count++;
        return count;
    }
    private List<Module> visibleModules() {
        String query = search == null ? "" : search.getValue().toLowerCase(Locale.ROOT).trim();
        if (!category.equals(cachedCategory) || !query.equals(cachedQuery)) {
            List<Module> result = new ArrayList<>();
            for (Module module : modules) {
                if (module.category.equals(category)
                        && (!enabledOnly || MuhaModules.enabled(module.id))
                        && (query.isEmpty() || searchIndex.getOrDefault(module.id, "").contains(query))) {
                    result.add(module);
                }
            }
            if (sortAlphabetically) result.sort(java.util.Comparator.comparing(Module::name, String.CASE_INSENSITIVE_ORDER));
            filteredCache = List.copyOf(result);
            cachedCategory = category;
            cachedQuery = query;
            scrollTarget = 0;
            smoothScroll = 0;
            scroll = 0;
        }
        return filteredCache;
    }


    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x99060A12);
        round(g, left, top, panelWidth, panelHeight, 18, 0xF5101420);
        round(g, left + 1, top + 1, panelWidth - 2, 48, 17, 0xFF171D2B);
        g.fill(left + 1, top + 43, left + panelWidth - 1, top + 49, 0xFF171D2B);
        round(g, left + 12, top + 12, 4, 27, 2, accent());
        g.drawString(font, "MUHA CLIENT", left + 25, top + 13, 0xFFF5F1FF, false);
        g.drawString(font, "v0.1  •  FABRIC", left + panelWidth - 222, top + 27, 0xFF78869D, false);
        g.drawString(font, "CLIENT EDITION  •  FABRIC", left + 25, top + 27, 0xFF9BA7BD, false);

        int colorX = left + panelWidth - 132;
        round(g, colorX, top + 14, 82, 26, 8, 0xFF252D3E);
        round(g, colorX + 7, top + 20, 14, 14, 7, accent());
        g.drawString(font, "ЦВЕТ", colorX + 27, top + 23, 0xFFE9EAF2, false);
        round(g, left + panelWidth - 40, top + 14, 26, 26, 8, 0xFF252D3E);
        g.drawString(font, "×", left + panelWidth - 32, top + 20, 0xFFE9EAF2, false);

        if (showColors) {
            round(g, colorX - 3, top + 46, 122, 30, 9, 0xFF20283A);
            for (int i = 0; i < COLORS.length; i++) {
                round(g, colorX + 5 + i * 18, top + 53, 13, 13, 6, COLOR_VALUES[i]);
                if (COLORS[i].equals(MuhaModules.accentName())) {
                    g.fill(colorX + 8 + i * 18, top + 68, colorX + 15 + i * 18, top + 70, 0xFFFFFFFF);
                }
            }
        }

        int sideW = 145;
        round(g, left + 12, top + 58, sideW, panelHeight - 108, 13, 0xFF171E2C);
        g.drawString(font, "НАВИГАЦИЯ", left + 22, top + 72, accent(), false);
        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = top + 96 + i * 39;
            boolean selected = category.equals(CATEGORIES[i]);
            if (selected) round(g, left + 19, y - 6, sideW - 14, 30, 9, 0xFF303047);
            if (selected) round(g, left + 19, y + 1, 3, 17, 2, accent());
            g.drawString(font, CATEGORIES[i], left + 31, y + 4, selected ? 0xFFFFFFFF : 0xFF9DA8BB, false);
            String categoryTotal = Integer.toString(categoryCount(CATEGORIES[i]));
            g.drawString(font, categoryTotal, left + 19 + sideW - 34 - font.width(categoryTotal), y + 4, selected ? accent() : 0xFF68758B, false);
        }

        int cx = left + 167, cy = top + 65, cw = panelWidth - 185;
        g.drawString(font, category.toUpperCase(Locale.ROOT), cx + 2, top + 70, accent(), false);
        String activeLabel = "ВКЛЮЧЕНО: " + enabledCount();
        g.drawString(font, activeLabel, cx + cw - font.width(activeLabel) - 2, top + 70, 0xFF9BA7BB, false);
        round(g, cx + cw - 186, top + 64, 38, 18, 6, sortAlphabetically ? accent() : 0xFF293346);
        g.drawString(font, "A-Z", cx + cw - 179, top + 69, 0xFFFFFFFF, false);
        round(g, cx + cw - 143, top + 64, 42, 18, 6, enabledOnly ? accent() : 0xFF293346);
        g.drawString(font, "ВКЛ", cx + cw - 136, top + 69, 0xFFFFFFFF, false);
        round(g, cx, top + 91, cw, panelHeight - 143, 14, 0xFF171E2B);

        List<Module> visible = visibleModules();

        int rowY = top + 101, rowH = 39;
        int listBottom = top + panelHeight - 62;
        if (category.equals("Метки")) {
            round(g, cx + 8, top + 66, cw - 16, 28, 8, 0xFF202939);
            g.drawString(font, "+ ДОБАВИТЬ", cx + cw - 94, top + 76, accent(), false);
            g.drawString(font, "Название X Y Z (или только название — текущая позиция)", cx + 14, top + 75, 0xFFB9C5D9, false);
            List<MuhaMarkers.Marker> markers = MuhaMarkers.all();
            int markerY = rowY;
            for (int i = 0; i < markers.size() && markerY + 32 < listBottom; i++) {
                MuhaMarkers.Marker marker = markers.get(i);
                round(g, cx + 8, markerY, cw - 16, 32, 9, 0xFF202939);
                g.drawString(font, marker.name(), cx + 18, markerY + 5, 0xFFF0F1F7, false);
                String dimension = marker.dimension().isEmpty() ? "любое измерение" : marker.dimension();
                g.drawString(font, "XYZ: " + marker.x() + " / " + marker.y() + " / " + marker.z() + "  •  " + dimension, cx + 18, markerY + 18, 0xFF9BA7BB, false);
                g.drawString(font, "КОПИР.", cx + cw - 82, markerY + 10, accent(), false);
                g.drawString(font, "×", cx + cw - 28, markerY + 9, 0xFFFF9BA8, false);
                markerY += 37;
            }
            if (markers.isEmpty()) g.drawString(font, "Пока нет меток. Добавь первую через +.", cx + 16, rowY + 12, 0xFF9BA7BB, false);
            String nearest = MuhaMarkers.nearestInfo(net.minecraft.client.Minecraft.getInstance());
            if (nearest != null) g.drawString(font, nearest, cx + 10, listBottom - 14, accent(), false);
        } else if (category.equals("Друзья")) {
            round(g, cx + 8, top + 66, cw - 16, 28, 8, 0xFF202939);
            g.drawString(font, "+ ДОБАВИТЬ", cx + cw - 94, top + 76, accent(), false);
            g.drawString(font, "Ник игрока (латиница, до 16 символов)", cx + 14, top + 75, 0xFFB9C5D9, false);
            List<String> friends = MuhaFriends.all();
            int friendY = rowY;
            for (int i = 0; i < friends.size() && friendY + 32 < listBottom; i++) {
                round(g, cx + 8, friendY, cw - 16, 32, 9, 0xFF202939);
                g.drawString(font, friends.get(i), cx + 18, friendY + 10, 0xFFF0F1F7, false);
                g.drawString(font, "КОПИР.", cx + cw - 82, friendY + 10, accent(), false);
                g.drawString(font, "×", cx + cw - 28, friendY + 9, 0xFFFF9BA8, false);
                friendY += 37;
            }
            if (friends.isEmpty()) g.drawString(font, "Список пуст. Введи ник и нажми +.", cx + 16, rowY + 12, 0xFF9BA7BB, false);
            g.drawString(font, "Друзей: " + friends.size() + "  •  Список сохраняется после перезапуска.", cx + 10, listBottom - 14, accent(), false);
        } else if (category.equals("Конфиги")) {
            round(g, cx + 8, top + 66, cw - 16, 28, 8, 0xFF202939);
            g.drawString(font, "+ СОХРАНИТЬ", cx + cw - 100, top + 76, accent(), false);
            g.drawString(font, "Имя профиля (до 24 символов)", cx + 14, top + 75, 0xFFB9C5D9, false);
            List<String> profiles = MuhaConfigs.all();
            int profileY = rowY;
            for (String profile : profiles) {
                if (profileY + 32 >= listBottom) break;
                round(g, cx + 8, profileY, cw - 16, 32, 9, 0xFF202939);
                g.drawString(font, profile, cx + 18, profileY + 10, 0xFFF0F1F7, false);
                g.drawString(font, "ЗАГРУЗИТЬ", cx + cw - 105, profileY + 10, accent(), false);
                g.drawString(font, "×", cx + cw - 28, profileY + 9, 0xFFFF9BA8, false);
                profileY += 37;
            }
            if (profiles.isEmpty()) g.drawString(font, "Пока нет профилей. Введи имя и нажми +.", cx + 16, rowY + 12, 0xFF9BA7BB, false);
            g.drawString(font, "Сохраняются включённые функции, бинды и цвет меню.", cx + 10, listBottom - 14, accent(), false);
        } else {
        g.enableScissor(cx + 2, rowY, cx + cw - 13, listBottom);
        int maxRows = Math.max(1, (panelHeight - 168) / rowH);
        int maxScroll = Math.max(0, visible.size() - maxRows);
        scrollTarget = Math.max(0, Math.min(scrollTarget, maxScroll));
        smoothScroll += (scrollTarget - smoothScroll) * Math.min(1.0F, Math.max(0.12F, delta * 0.28F));
        scroll = Math.max(0, Math.min(maxScroll, (int)Math.floor(smoothScroll)));
        hoveredDescription = visible.isEmpty() ? "По запросу ничего не найдено. Измени поисковый запрос." : "Наведите на функцию, чтобы увидеть описание.";
        if (visible.isEmpty()) {
            String emptyText = "Ничего не найдено";
            g.drawString(font, emptyText, cx + (cw - font.width(emptyText)) / 2, rowY + 44, 0xFF9BA7BB, false);
        }
        for (int i = scroll; i < visible.size() && i < scroll + maxRows; i++) {
            Module m = visible.get(i);
            int y = rowY + Math.round((i - smoothScroll) * rowH);
            boolean hover = mouseX >= cx + 8 && mouseX <= cx + cw - 8 && mouseY >= y && mouseY <= y + 33;
            round(g, cx + 8, y, cw - 16, 33, 10, hover ? 0xFF2A3448 : 0xFF202939);
            g.drawString(font, m.name, cx + 20, y + 7, 0xFFF0F1F7, false);
            String state = m.id.equals("accent_color") ? MuhaModules.accentName().toUpperCase(Locale.ROOT) : (MuhaModules.enabled(m.id) ? "ВКЛ" : "ВЫКЛ");
            int stateColor = m.id.equals("accent_color") ? accent() : (MuhaModules.enabled(m.id) ? 0xFF78D6A3 : 0xFF9BA7BB);
            g.drawString(font, state, cx + cw - 72, y + 7, stateColor, false);
            if (hover) hoveredDescription = m.description;
        }
        g.disableScissor();
        if (visible.size() > maxRows) {
            int trackX = cx + cw - 8;
            int trackTop = rowY + 2;
            int trackBottom = listBottom - 2;
            int trackHeight = Math.max(1, trackBottom - trackTop);
            round(g, trackX, trackTop, 3, trackHeight, 2, 0xFF30394B);
            int thumbHeight = Math.max(24, (int)(trackHeight * (maxRows / (float)visible.size())));
            int thumbTravel = Math.max(0, trackHeight - thumbHeight);
            int thumbY = trackTop + (int)(thumbTravel * (smoothScroll / Math.max(1, visible.size() - maxRows)));
            round(g, trackX - 1, thumbY, 5, thumbHeight, 3, accent());
            if (scrollTarget > 0.01F) g.drawString(font, "⌃", trackX - 3, trackTop - 11, 0xFF9BA7BB, false);
            if (scrollTarget < maxScroll - 0.01F) g.drawString(font, "⌄", trackX - 3, trackBottom + 1, 0xFF9BA7BB, false);
        }

        round(g, cx, top + 48, cw, 19, 7, 0xFF20283A);
        String tip = hoveredDescription.length() > 76 ? hoveredDescription.substring(0, 73) + "..." : hoveredDescription;
        g.drawString(font, tip, cx + 8, top + 54, 0xFFB9C5D9, false);
        if (settingsModule != null) {
            round(g, left + 170, top + 105, panelWidth - 190, 150, 12, 0xFF252D40);
            g.drawString(font, "НАСТРОЙКИ: " + settingsModule.name, left + 188, top + 122, accent(), false);
            g.drawString(font, "Клавиша включения / выключения", left + 188, top + 151, 0xFFE9EAF2, false);
            round(g, left + 188, top + 171, 170, 30, 8, listeningBind ? accent() : 0xFF343F55);
            g.drawString(font, listeningBind ? "НАЖМИТЕ КЛАВИШУ..." : "БИНД: " + MuhaModules.bindName(settingsModule.id), left + 198, top + 182, 0xFFFFFFFF, false);
            round(g, left + 367, top + 175, 66, 22, 6, 0xFF49313B);
            g.drawString(font, "Разбинд", left + 374, top + 182, 0xFFFFC1C8, false);
            g.drawString(font, "Нажмите клавишу или кнопку мыши для бинда.", left + 188, top + 220, 0xFFB2BBD0, false);
        }
        }
        g.drawString(font, "ЛКМ — переключить     ПКМ — настройки и бинд     RIGHT SHIFT — меню", cx + 2, top + panelHeight - 20, 0xFF77849B, false);
        super.render(g, mouseX, mouseY, delta);
        if (search != null && !search.getValue().isEmpty()) {
            int clearX = left + 178 + Math.max(100, panelWidth - 430) - 16;
            g.drawString(font, "×", clearX, top + 22, 0xFFB9C5D9, false);
        }
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int button = event.button();
        if (listeningBind && settingsModule != null) {
            MuhaModules.setBind(settingsModule.id, -(button + 2));
            listeningBind = false;
            return true;
        }
        if (button == 1) {
            int cx = left + 167, cw = panelWidth - 185;
            if (mx >= cx + 8 && mx <= cx + cw - 8 && my >= top + 101) {
                List<Module> visible = visibleModules();
                int rowY = top + 101;
                int relativeY = (int) my - rowY;
                int index = scroll + relativeY / 39;
                int withinRow = relativeY % 39;
                int maxRows = Math.max(1, (panelHeight - 168) / 39);
                if (relativeY >= 0 && withinRow <= 33 && index >= 0 && index < visible.size()
                        && index < scroll + maxRows) {
                    Module m = visible.get(index);
                    if (!m.id.equals("accent_color")) { settingsModule = m; listeningBind = false; }
                    return true;
                }
            }
        }
        if (button == 0 && mx >= left + 178 && mx <= left + 178 + Math.max(100, panelWidth - 430) && my >= top + 17 && my <= top + 37) {
            int clearX = left + 178 + Math.max(100, panelWidth - 430) - 18;
            if (mx >= clearX) { search.setValue(""); return true; }
        }
        if (button == 0) {
            int cx = left + 167, cw = panelWidth - 185;
            if (my >= top + 64 && my <= top + 84 && mx >= cx + cw - 188 && mx <= cx + cw - 145) {
                sortAlphabetically = !sortAlphabetically; cachedQuery = null; return true;
            }
            if (my >= top + 64 && my <= top + 84 && mx >= cx + cw - 145 && mx <= cx + cw - 98) {
                enabledOnly = !enabledOnly; cachedQuery = null; return true;
            }
        }
        if (button == 0 && category.equals("Конфиги")) {
            int cx = left + 167, cw = panelWidth - 185;
            if (mx >= cx + cw - 110 && mx <= cx + cw - 8 && my >= top + 66 && my <= top + 94) {
                String name = search.getValue().trim();
                if (MuhaConfigs.save(name)) search.setValue("");
                else hoveredDescription = "Имя: латиница, цифры, пробел, _ или -, максимум 24 символа.";
                return true;
            }
            int rowY = top + 101;
            int index = ((int)my - rowY) / 37;
            List<String> profiles = MuhaConfigs.all();
            if (index >= 0 && index < profiles.size() && my >= rowY && my < top + panelHeight - 62) {
                String name = profiles.get(index);
                if (mx >= cx + cw - 38) MuhaConfigs.remove(name);
                else if (mx >= cx + cw - 116) {
                    if (!MuhaConfigs.load(name)) hoveredDescription = "Не удалось загрузить профиль.";
                }
                return true;
            }
        }
        if (button == 0 && category.equals("Друзья")) {
            int cx = left + 167, cw = panelWidth - 185;
            if (mx >= cx + cw - 104 && mx <= cx + cw - 8 && my >= top + 66 && my <= top + 94) {
                String name = search.getValue().trim();
                if (MuhaFriends.add(name)) search.setValue("");
                else hoveredDescription = "Ник должен быть уникальным: латиница, цифры и _, максимум 16 символов.";
                return true;
            }
            int rowY = top + 101;
            int index = ((int)my - rowY) / 37;
            List<String> friends = MuhaFriends.all();
            if (index >= 0 && index < friends.size() && my >= rowY && my < top + panelHeight - 62) {
                if (mx >= cx + cw - 38) MuhaFriends.remove(index);
                else if (mx >= cx + cw - 94) {
                    net.minecraft.client.Minecraft.getInstance().keyboardHandler.setClipboard(friends.get(index));
                    hoveredDescription = "Ник друга скопирован.";
                }
                return true;
            }
        }
        if (button == 0 && category.equals("Метки")) {
            int cx = left + 167, cw = panelWidth - 185;
            if (mx >= cx + cw - 104 && mx <= cx + cw - 8 && my >= top + 66 && my <= top + 94) {
                String value = search.getValue().trim();
                String[] parts = value.split("\\s+");
                try {
                    var player = net.minecraft.client.Minecraft.getInstance().player;
                    if (parts.length >= 4) {
                        int z = Integer.parseInt(parts[parts.length - 1]);
                        int y = Integer.parseInt(parts[parts.length - 2]);
                        int x = Integer.parseInt(parts[parts.length - 3]);
                        String name = String.join(" ", java.util.Arrays.copyOf(parts, parts.length - 3));
                        MuhaMarkers.add(name, x, y, z, player == null || player.level() == null ? "" : player.level().dimension().toString());
                    } else if (player != null) {
                        MuhaMarkers.add(value, player.blockPosition().getX(), player.blockPosition().getY(), player.blockPosition().getZ(), player.level().dimension().toString());
                    }
                    search.setValue("");
                } catch (NumberFormatException ignored) { hoveredDescription = "Координаты должны быть целыми числами: Название X Y Z"; }
                return true;
            }
            int rowY = top + 101;
            List<MuhaMarkers.Marker> markers = MuhaMarkers.all();
            int index = ((int)my - rowY) / 37;
            if (index >= 0 && index < markers.size() && my >= rowY && my < top + panelHeight - 62) {
                if (mx >= cx + cw - 38) MuhaMarkers.remove(index);
                else if (mx >= cx + cw - 94) {
                    var marker = markers.get(index);
                    net.minecraft.client.Minecraft.getInstance().keyboardHandler.setClipboard(marker.x() + " " + marker.y() + " " + marker.z());
                    hoveredDescription = "Координаты метки скопированы.";
                }
                return true;
            }
        }
        if (button == 0) {
            if (settingsModule != null) {
                int bx = left + 188, by = top + 171;
                if (mx >= bx && mx <= bx + 175 && my >= by && my <= by + 34) { listeningBind = true; return true; }
                if (mx >= left + 367 && mx <= left + 433 && my >= top + 175 && my <= top + 197) {
                    MuhaModules.setBind(settingsModule.id, 0);
                    listeningBind = false;
                    return true;
                }
                if (mx < left + 165 || mx > left + panelWidth - 12 || my < top + 95 || my > top + 265) { settingsModule = null; listeningBind = false; return true; }
                return true;
            }
            int colorX = left + panelWidth - 132;
            if (mx >= left + panelWidth - 42 && mx <= left + panelWidth - 10 && my >= top + 10 && my <= top + 44) {
                onClose(); return true;
            }
            if (mx >= colorX && mx <= colorX + 84 && my >= top + 10 && my <= top + 44) {
                showColors = !showColors; return true;
            }
            if (showColors && my >= top + 46 && my <= top + 80 && mx >= colorX && mx <= colorX + 116) {
                int index = (int)((mx - (colorX + 5)) / 18);
                if (index >= 0 && index < COLORS.length) MuhaModules.setAccent(COLORS[index]);
                showColors = false; return true;
            }
            if (mx >= left + 15 && mx <= left + 140) {
                for (int i = 0; i < CATEGORIES.length; i++) {
                    int y = top + 91 + i * 39;
                    if (my >= y - 6 && my <= y + 24) { category = CATEGORIES[i]; scroll = 0; return true; }
                }
            }
            int cx = left + 167, cw = panelWidth - 185;
            if (mx >= cx + 8 && mx <= cx + cw - 8) {
                List<Module> visible = new ArrayList<>();
                String q = search.getValue().toLowerCase(Locale.ROOT).trim();
                for (Module m : modules) if (m.category.equals(category) && (q.isEmpty() || (m.name + " " + m.description).toLowerCase(Locale.ROOT).contains(q))) visible.add(m);
                int rowY = top + 101;
                int relativeY = (int) my - rowY;
                int index = scroll + relativeY / 39;
                int withinRow = relativeY % 39;
                int maxRows = Math.max(1, (panelHeight - 168) / 39);
                if (relativeY >= 0 && withinRow <= 33 && index >= 0 && index < visible.size()
                        && index < scroll + maxRows) {
                    Module m = visible.get(index);
                    if (m.id.equals("accent_color")) showColors = !showColors;
                    else MuhaModules.toggle(m.id);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (listeningBind && settingsModule != null) {
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
                listeningBind = false;
                return true;
            }
            MuhaModules.setBind(settingsModule.id, key);
            listeningBind = false;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollTarget = Math.max(0, scrollTarget - (float)verticalAmount * 2.4F);
        int maxRows = Math.max(1, (panelHeight - 168) / 39);
        int count = visibleModules().size();
        scrollTarget = Math.min(scrollTarget, Math.max(0, count - maxRows));
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }
}
