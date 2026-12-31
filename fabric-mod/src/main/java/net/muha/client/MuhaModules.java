package net.muha.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.glfw.GLFW;

/** Client-only visual options. Original game settings are restored when a module is disabled. */
// Muha menu accent and visual settings
public final class MuhaModules {
    private static final Properties SETTINGS = new Properties();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("muha-client.properties");
    private static boolean fullbright;
    private static boolean zoom;
    private static boolean autoSprint;
    private static boolean betterNear;
    private static boolean hudArmor;
    private static boolean hudCooldowns;
    private static boolean hudInventory;
    private static boolean hudKeystrokes;
    private static boolean customCrosshair;
    private static boolean hudEffects;
    private static boolean hudKeybinds;
    private static boolean selfNametag;
    private static boolean arrowSwap;
    private static boolean pearlSwap;
    private static boolean streamerMode;
    private static Boolean previousHideGui;
    private static Boolean previousAutoJump;
    private static String accentName = "purple";
    private static Double previousGamma;
    private static int previousFov = -1;
    private static Boolean previousViewBobbing;
    private static final Map<String, Integer> BINDS = new HashMap<>();
    private static final Map<String, Boolean> KEY_STATES = new HashMap<>();

    private MuhaModules() {}

    public static void load() {
        SETTINGS.clear();
        if (Files.exists(FILE)) {
            try (var in = Files.newInputStream(FILE)) { SETTINGS.load(in); }
            catch (IOException ignored) { }
        }
        fullbright = Boolean.parseBoolean(SETTINGS.getProperty("fullbright", "false"));
        zoom = Boolean.parseBoolean(SETTINGS.getProperty("zoom", "false"));
        autoSprint = Boolean.parseBoolean(SETTINGS.getProperty("auto_sprint", "false"));
        betterNear = Boolean.parseBoolean(SETTINGS.getProperty("better_near", "false"));
        hudArmor = Boolean.parseBoolean(SETTINGS.getProperty("hud_armor", "false"));
        hudCooldowns = Boolean.parseBoolean(SETTINGS.getProperty("hud_cooldowns", "false"));
        hudInventory = Boolean.parseBoolean(SETTINGS.getProperty("hud_inventory", "false"));
        hudKeystrokes = Boolean.parseBoolean(SETTINGS.getProperty("hud_keystrokes", "false"));
        customCrosshair = Boolean.parseBoolean(SETTINGS.getProperty("custom_crosshair", "false"));
        hudEffects = Boolean.parseBoolean(SETTINGS.getProperty("hud_effects", "false"));
        hudKeybinds = Boolean.parseBoolean(SETTINGS.getProperty("hud_keybinds", "false"));
        selfNametag = Boolean.parseBoolean(SETTINGS.getProperty("self_nametag", "false"));
        arrowSwap = Boolean.parseBoolean(SETTINGS.getProperty("arrow_swap", "false"));
        pearlSwap = Boolean.parseBoolean(SETTINGS.getProperty("pearl_swap", "false"));
        streamerMode = Boolean.parseBoolean(SETTINGS.getProperty("streamer_mode", "false"));
        accentName = SETTINGS.getProperty("accent_color", "purple");
        if (!java.util.Set.of("purple", "blue", "cyan", "pink", "red", "green").contains(accentName)) accentName = "purple";
        for (String id : new String[] {"fullbright", "zoom",  "auto_sprint",       "better_near", "hud_armor", "hud_cooldowns", "hud_inventory", "hud_keystrokes", "custom_crosshair",      "hud_effects", "hud_keybinds",        "self_nametag", "streamer_mode", "arrow_swap", "pearl_swap",         }) {
            try { BINDS.put(id, Integer.parseInt(SETTINGS.getProperty("bind." + id, "-1"))); }
            catch (NumberFormatException ignored) { BINDS.put(id, -1); }
        }
        apply(Minecraft.getInstance());
    }

    public static void tick(Minecraft client) {
        if (client == null || client.options == null) return;
        long window = client.getWindow().handle();
        for (String id : new String[] {"fullbright", "zoom",  "auto_sprint",       "better_near", "hud_armor", "hud_cooldowns", "hud_inventory", "hud_keystrokes", "custom_crosshair",      "hud_effects", "hud_keybinds",            "arrow_swap", "pearl_swap", }) {
            int key = bind(id);
            if (key == -1) continue;
            boolean down = key <= -2
                    ? GLFW.glfwGetMouseButton(window, -key - 2) == GLFW.GLFW_PRESS
                    : GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
            boolean wasDown = KEY_STATES.getOrDefault(id, false);
            KEY_STATES.put(id, down);
            if (down && !wasDown && client.screen == null) {
                if (id.equals("arrow_swap")) selectHotbarItem(client, net.minecraft.world.item.Items.ARROW);
                else if (id.equals("pearl_swap")) selectHotbarItem(client, net.minecraft.world.item.Items.ENDER_PEARL);
                else if (id.equals()) selectHotbarItem(client, net.minecraft.world.item.Items.GOLDEN_APPLE);
                else toggle(id);
            }
        }
                // Fullbright is applied through the client's brightness option, never through a potion effect.
        if (fullbright) {
            if (previousGamma == null) previousGamma = client.options.gamma().get();
            client.options.gamma().set(100.0);
        } else if (previousGamma != null) {
            client.options.gamma().set(previousGamma);
            previousGamma = null;
        }
        if (zoom) {
            if (previousFov < 0) previousFov = client.options.fov().get();
            client.options.fov().set(30);
        } else if (previousFov >= 0) {
            client.options.fov().set(previousFov);
            previousFov = -1;
        }
        client.options.keySprint.setDown(autoSprint && client.player != null && client.screen == null);
        boolean physicalShift = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        client.options.keyShift.setDown(physicalShift || (autoSneak && client.player != null && client.screen == null));
         else if (previousHideGui != null) {
            client.options.hideGui = previousHideGui;
            previousHideGui = null;
        }
         else if (previousAutoJump != null) {
            client.options.autoJump().set(previousAutoJump);
            previousAutoJump = null;
        }
         else if (previousViewBobbing != null) {
            client.options.bobView().set(previousViewBobbing);
            previousViewBobbing = null;
        }
    }

    private static void apply(Minecraft client) { tick(client); }

    public static boolean enabled(String id) {
        return switch (id) {
            case "fullbright" -> fullbright;
            case "zoom" -> zoom;
            case "auto_sprint" -> autoSprint;
            case "better_near" -> betterNear;
            case "hud_armor" -> hudArmor;
            case "hud_cooldowns" -> hudCooldowns;
            case "hud_inventory" -> hudInventory;
            case "hud_keystrokes" -> hudKeystrokes;
            case "custom_crosshair" -> customCrosshair;
            case "hud_effects" -> hudEffects;
            case "hud_keybinds" -> hudKeybinds;
            case "self_nametag" -> selfNametag;
            case "arrow_swap" -> arrowSwap;
            case "pearl_swap" -> pearlSwap;
            case "streamer_mode" -> streamerMode;
            default -> false;
        };
    }

    public static boolean toggle(String id) {
        switch (id) {
            case "fullbright" -> fullbright = !fullbright;
            case "zoom" -> zoom = !zoom;
            case "auto_sprint" -> autoSprint = !autoSprint;
            case "better_near" -> betterNear = !betterNear;
            case "hud_armor" -> hudArmor = !hudArmor;
            case "hud_cooldowns" -> hudCooldowns = !hudCooldowns;
            case "hud_inventory" -> hudInventory = !hudInventory;
            case "hud_keystrokes" -> hudKeystrokes = !hudKeystrokes;
            case "custom_crosshair" -> customCrosshair = !customCrosshair;
            case "hud_effects" -> hudEffects = !hudEffects;
            case "hud_keybinds" -> hudKeybinds = !hudKeybinds;
            case "self_nametag" -> selfNametag = !selfNametag;
            case "arrow_swap" -> arrowSwap = !arrowSwap;
            case "pearl_swap" -> pearlSwap = !pearlSwap;
            case "streamer_mode" -> streamerMode = !streamerMode;
            default -> { return false; }
        }
        SETTINGS.setProperty(id, Boolean.toString(enabled(id)));
        save();
        tick(Minecraft.getInstance());
        return true;
    }

    private static void selectHotbarItem(Minecraft client, net.minecraft.world.item.Item item) {
        if (client.player == null || client.screen != null) return;
        for (int slot = 0; slot < 9; slot++) {
            if (client.player.getInventory().getItem(slot).is(item)) {
                client.player.getInventory().setSelectedSlot(slot);
                return;
            }
        }
    }

    public static int bind(String id) { return BINDS.getOrDefault(id, -1); }

    public static String bindName(String id) {
        int key = bind(id);
        if (key == -1 || key == 0) return "НЕТ";
        if (key <= -2) {
            int button = -key - 2;
            return switch (button) {
                case 0 -> "ЛКМ";
                case 1 -> "ПКМ";
                case 2 -> "СКМ";
                default -> "МЫШЬ " + (button + 1);
            };
        }
        String name = GLFW.glfwGetKeyName(key, 0);
        if (key == GLFW.GLFW_KEY_SPACE) return "ПРОБЕЛ";
        if (key == GLFW.GLFW_KEY_LEFT_SHIFT) return "ЛЕВ. SHIFT";
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) return "ПРАВ. SHIFT";
        if (key == GLFW.GLFW_KEY_LEFT_CONTROL) return "ЛЕВ. CTRL";
        if (key == GLFW.GLFW_KEY_RIGHT_CONTROL) return "ПРАВ. CTRL";
        return name == null ? "КЛАВИША " + key : name.toUpperCase(java.util.Locale.ROOT);
    }

    public static void setBind(String id, int key) {
        if (!java.util.Set.of("fullbright", "zoom",  "auto_sprint",       "better_near", "hud_armor", "hud_cooldowns", "hud_inventory", "hud_keystrokes", "custom_crosshair",      "hud_effects", "hud_keybinds",       "arrow_swap", "pearl_swap",         ).contains(id)) return;
        if (key == 0) key = -1;
        BINDS.put(id, key);
        SETTINGS.setProperty("bind." + id, Integer.toString(key));
        KEY_STATES.remove(id);
        save();
    }

    public static java.util.List<String> activeBindLabels() {
        java.util.List<String> labels = new java.util.ArrayList<>();
        for (String id : new String[] {"fullbright", "zoom",  "auto_sprint",       "better_near", "hud_armor", "hud_cooldowns", "hud_inventory", "hud_keystrokes", "custom_crosshair",      "hud_effects", "hud_keybinds",           }) {
            if (enabled(id) && bind(id) != -1 && bind(id) != 0) labels.add(id + "|" + bindName(id));
        }
        return labels;
    }

    public static String accentName() { return accentName; }

    public static int accentColor() {
        return switch (accentName) {
            case "blue" -> 0xFF579BFF;
            case "cyan" -> 0xFF43D6D0;
            case "pink" -> 0xFFFF70B7;
            case "red" -> 0xFFFF6868;
            case "green" -> 0xFF71D69A;
            default -> 0xFF9B5CFF;
        };
    }

    public static void setAccent(String color) {
        if (!java.util.Set.of("purple", "blue", "cyan", "pink", "red", "green").contains(color)) return;
        accentName = color;
        SETTINGS.setProperty("accent_color", color);
        save();
    }


    public static boolean saveProfile(String name) {
        if (!name.matches("[A-Za-z0-9_ -]{1,24}")) return false;
        try {
            Path dir = FabricLoader.getInstance().getConfigDir().resolve("muha-profiles");
            Files.createDirectories(dir);
            try (var out = Files.newOutputStream(dir.resolve(name + ".properties"))) {
                SETTINGS.store(out, "Muha Client profile");
            }
            return true;
        } catch (IOException ignored) { return false; }
    }

    public static boolean loadProfile(String name) {
        if (!name.matches("[A-Za-z0-9_ -]{1,24}")) return false;
        Path profile = FabricLoader.getInstance().getConfigDir().resolve("muha-profiles").resolve(name + ".properties");
        if (!Files.isRegularFile(profile)) return false;
        try {
            Files.copy(profile, FILE, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            load();
            return true;
        } catch (IOException ignored) { return false; }
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (var out = Files.newOutputStream(FILE)) {
                SETTINGS.store(out, "Muha Client settings");
            }
        } catch (IOException ignored) { }
    }
}
