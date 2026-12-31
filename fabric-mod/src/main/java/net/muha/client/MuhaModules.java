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
    private static boolean animations;
    private static boolean aspectRatio;
    private static boolean blockOverlay;
    private static boolean chinaHat;
    private static boolean chunkAnimator;
    private static boolean zoom;
    private static boolean noViewBobbing;
    private static boolean autoSprint;
    private static boolean autoSneak;
    private static boolean hideHud;
    private static boolean disableAutoJump;
    private static boolean hudFps;
    private static boolean hudCoordinates;
    private static boolean hudPing;
    private static boolean betterNear;
    private static boolean hudArmor;
    private static boolean hudCooldowns;
    private static boolean hudInventory;
    private static boolean hudKeystrokes;
    private static boolean customCrosshair;
    private static boolean hudClock;
    private static boolean clearSky;
    private static boolean customWorld;
    private static boolean customHand;
    private static boolean customSwords;
    private static boolean entityBoxes;
    private static boolean friendEsp;
    private static boolean hitColor;
    private static boolean jumpCircles;
    private static boolean killEffect;
    private static boolean timeChanger;
    private static net.minecraft.client.multiplayer.ClientLevel previousTimeLevel;
    private static long previousWorldTime;
    private static boolean hudDirection;
    private static boolean hudBiome;
    private static boolean hudWorldTime;
    private static boolean hudEffects;
    private static boolean hudKeybinds;
    private static boolean hudHealth;
    private static boolean hudHunger;
    private static boolean hudSpeed;
    private static boolean hudExperience;
    private static boolean hudAir;
    private static boolean hudSaturation;
    private static boolean maceSmash;
    private static boolean selfNametag;
    private static boolean arrowSwap;
    private static boolean pearlSwap;
    private static boolean totemCounter;
    private static boolean pearlCounter;
    private static boolean arrowCounter;
    private static boolean goldenAppleSwap;
    private static boolean streamerMode;
    private static boolean hudDimension;
    private static boolean hudChunk;
    private static boolean hudHeldItem;
    private static boolean hudDurability;
    private static boolean hudDayCounter;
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
        animations = Boolean.parseBoolean(SETTINGS.getProperty("animations", "false"));
        aspectRatio = Boolean.parseBoolean(SETTINGS.getProperty("aspect_ratio", "false"));
        blockOverlay = Boolean.parseBoolean(SETTINGS.getProperty("block_overlay", "false"));
        chinaHat = Boolean.parseBoolean(SETTINGS.getProperty("china_hat", "false"));
        chunkAnimator = Boolean.parseBoolean(SETTINGS.getProperty("chunk_animator", "false"));
        zoom = Boolean.parseBoolean(SETTINGS.getProperty("zoom", "false"));
        noViewBobbing = Boolean.parseBoolean(SETTINGS.getProperty("no_view_bobbing", "false"));
        autoSprint = Boolean.parseBoolean(SETTINGS.getProperty("auto_sprint", "false"));
        autoSneak = Boolean.parseBoolean(SETTINGS.getProperty("auto_sneak", "false"));
        hideHud = Boolean.parseBoolean(SETTINGS.getProperty("hide_hud", "false"));
        disableAutoJump = Boolean.parseBoolean(SETTINGS.getProperty("disable_auto_jump", "false"));
        hudFps = Boolean.parseBoolean(SETTINGS.getProperty("hud_fps", "false"));
        hudCoordinates = Boolean.parseBoolean(SETTINGS.getProperty("hud_coordinates", "false"));
        hudPing = Boolean.parseBoolean(SETTINGS.getProperty("hud_ping", "false"));
        betterNear = Boolean.parseBoolean(SETTINGS.getProperty("better_near", "false"));
        hudArmor = Boolean.parseBoolean(SETTINGS.getProperty("hud_armor", "false"));
        hudCooldowns = Boolean.parseBoolean(SETTINGS.getProperty("hud_cooldowns", "false"));
        hudInventory = Boolean.parseBoolean(SETTINGS.getProperty("hud_inventory", "false"));
        hudKeystrokes = Boolean.parseBoolean(SETTINGS.getProperty("hud_keystrokes", "false"));
        customCrosshair = Boolean.parseBoolean(SETTINGS.getProperty("custom_crosshair", "false"));
        hudClock = Boolean.parseBoolean(SETTINGS.getProperty("hud_clock", "false"));
        clearSky = Boolean.parseBoolean(SETTINGS.getProperty("clear_sky", "false"));
        customWorld = Boolean.parseBoolean(SETTINGS.getProperty("custom_world", "false"));
        customHand = Boolean.parseBoolean(SETTINGS.getProperty("custom_hand", "false"));
        customSwords = Boolean.parseBoolean(SETTINGS.getProperty("custom_swords", "false"));
        entityBoxes = Boolean.parseBoolean(SETTINGS.getProperty("entity_boxes", "false"));
        friendEsp = Boolean.parseBoolean(SETTINGS.getProperty("friend_esp", "false"));
        hitColor = Boolean.parseBoolean(SETTINGS.getProperty("hit_color", "false"));
        jumpCircles = Boolean.parseBoolean(SETTINGS.getProperty("jump_circles", "false"));
        killEffect = Boolean.parseBoolean(SETTINGS.getProperty("kill_effect", "false"));
        timeChanger = Boolean.parseBoolean(SETTINGS.getProperty("time_changer", "false"));
        hudDirection = Boolean.parseBoolean(SETTINGS.getProperty("hud_direction", "false"));
        hudBiome = Boolean.parseBoolean(SETTINGS.getProperty("hud_biome", "false"));
        hudWorldTime = Boolean.parseBoolean(SETTINGS.getProperty("hud_world_time", "false"));
        hudEffects = Boolean.parseBoolean(SETTINGS.getProperty("hud_effects", "false"));
        hudKeybinds = Boolean.parseBoolean(SETTINGS.getProperty("hud_keybinds", "false"));
        hudHealth = Boolean.parseBoolean(SETTINGS.getProperty("hud_health", "false"));
        hudHunger = Boolean.parseBoolean(SETTINGS.getProperty("hud_hunger", "false"));
        hudSpeed = Boolean.parseBoolean(SETTINGS.getProperty("hud_speed", "false"));
        hudExperience = Boolean.parseBoolean(SETTINGS.getProperty("hud_experience", "false"));
        hudAir = Boolean.parseBoolean(SETTINGS.getProperty("hud_air", "false"));
        hudSaturation = Boolean.parseBoolean(SETTINGS.getProperty("hud_saturation", "false"));
        maceSmash = Boolean.parseBoolean(SETTINGS.getProperty("mace_smash", "false"));
        selfNametag = Boolean.parseBoolean(SETTINGS.getProperty("self_nametag", "false"));
        arrowSwap = Boolean.parseBoolean(SETTINGS.getProperty("arrow_swap", "false"));
        pearlSwap = Boolean.parseBoolean(SETTINGS.getProperty("pearl_swap", "false"));
        totemCounter = Boolean.parseBoolean(SETTINGS.getProperty("totem_counter", "false"));
        pearlCounter = Boolean.parseBoolean(SETTINGS.getProperty("pearl_counter", "false"));
        arrowCounter = Boolean.parseBoolean(SETTINGS.getProperty("arrow_counter", "false"));
        goldenAppleSwap = Boolean.parseBoolean(SETTINGS.getProperty("golden_apple_swap", "false"));
        streamerMode = Boolean.parseBoolean(SETTINGS.getProperty("streamer_mode", "false"));
        hudDimension = Boolean.parseBoolean(SETTINGS.getProperty("hud_dimension", "false"));
        hudChunk = Boolean.parseBoolean(SETTINGS.getProperty("hud_chunk", "false"));
        hudHeldItem = Boolean.parseBoolean(SETTINGS.getProperty("hud_held_item", "false"));
        hudDurability = Boolean.parseBoolean(SETTINGS.getProperty("hud_durability", "false"));
        hudDayCounter = Boolean.parseBoolean(SETTINGS.getProperty("hud_day_counter", "false"));
        accentName = SETTINGS.getProperty("accent_color", "purple");
        if (!java.util.Set.of("purple", "blue", "cyan", "pink", "red", "green").contains(accentName)) accentName = "purple";
        for (String id : new String[] {"animations", "aspect_ratio", "block_overlay", "china_hat", "chunk_animator", "fullbright", "zoom", "no_view_bobbing", "auto_sprint", "auto_sneak", "hide_hud", "disable_auto_jump", "hud_fps", "hud_coordinates", "hud_ping", "better_near", "hud_armor", "hud_cooldowns", "hud_inventory", "hud_keystrokes", "custom_crosshair", "hud_clock", "clear_sky", "custom_world", "custom_hand", "custom_swords", "entity_boxes", "friend_esp", "hit_color", "jump_circles", "kill_effect", "time_changer", "hud_direction", "hud_biome", "hud_world_time", "hud_effects", "hud_keybinds", "hud_health", "hud_hunger", "hud_speed", "hud_experience", "hud_air", "hud_saturation", "mace_smash", "self_nametag", "streamer_mode", "arrow_swap", "pearl_swap", "golden_apple_swap", "totem_counter", "pearl_counter", "arrow_counter", "hud_dimension", "hud_chunk", "hud_held_item", "hud_durability", "hud_day_counter"}) {
            try { BINDS.put(id, Integer.parseInt(SETTINGS.getProperty("bind." + id, "-1"))); }
            catch (NumberFormatException ignored) { BINDS.put(id, -1); }
        }
        apply(Minecraft.getInstance());
    }

    public static void tick(Minecraft client) {
        if (client == null || client.options == null) return;
        long window = client.getWindow().handle();
        for (String id : new String[] {"animations", "aspect_ratio", "block_overlay", "china_hat", "chunk_animator", "fullbright", "zoom", "no_view_bobbing", "auto_sprint", "auto_sneak", "hide_hud", "disable_auto_jump", "hud_fps", "hud_coordinates", "hud_ping", "better_near", "hud_armor", "hud_cooldowns", "hud_inventory", "hud_keystrokes", "custom_crosshair", "hud_clock", "clear_sky", "custom_world", "custom_hand", "custom_swords", "entity_boxes", "friend_esp", "hit_color", "jump_circles", "kill_effect", "time_changer", "hud_direction", "hud_biome", "hud_world_time", "hud_effects", "hud_keybinds", "hud_health", "hud_hunger", "hud_speed", "hud_experience", "hud_air", "hud_saturation", "hud_dimension", "hud_chunk", "hud_held_item", "hud_durability", "hud_day_counter", "arrow_swap", "pearl_swap", "golden_apple_swap"}) {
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
                else if (id.equals("golden_apple_swap")) selectHotbarItem(client, net.minecraft.world.item.Items.GOLDEN_APPLE);
                else toggle(id);
            }
        }
        if (timeChanger && client.level != null) {
            if (previousTimeLevel != client.level) {
                if (previousTimeLevel != null) previousTimeLevel.setDayTime(previousWorldTime);
                previousTimeLevel = client.level;
                previousWorldTime = client.level.getDayTime();
            }
            client.level.setDayTime(6000L);
        } else if (previousTimeLevel != null) {
            previousTimeLevel.setDayTime(previousWorldTime);
            previousTimeLevel = null;
        }
        MuhaRequestedEffects.tick(client);
        if (clearSky && client.level != null) {
            client.level.setRainLevel(0.0F);
            client.level.setThunderLevel(0.0F);
        }
        // Fullbright is applied through the client's brightness option, never through a potion effect.
        if (fullbright || customWorld) {
            if (previousGamma == null) previousGamma = client.options.gamma().get();
            client.options.gamma().set(fullbright ? 100.0 : 2.0);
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
        if (hideHud) {
            if (previousHideGui == null) previousHideGui = client.options.hideGui;
            client.options.hideGui = true;
        } else if (previousHideGui != null) {
            client.options.hideGui = previousHideGui;
            previousHideGui = null;
        }
        if (disableAutoJump) {
            if (previousAutoJump == null) previousAutoJump = client.options.autoJump().get();
            client.options.autoJump().set(false);
        } else if (previousAutoJump != null) {
            client.options.autoJump().set(previousAutoJump);
            previousAutoJump = null;
        }
        if (noViewBobbing) {
            if (previousViewBobbing == null) previousViewBobbing = client.options.bobView().get();
            client.options.bobView().set(false);
        } else if (previousViewBobbing != null) {
            client.options.bobView().set(previousViewBobbing);
            previousViewBobbing = null;
        }
    }

    private static void apply(Minecraft client) { tick(client); }

    public static boolean enabled(String id) {
        return switch (id) {
            case "fullbright" -> fullbright;
            case "animations" -> animations;
            case "aspect_ratio" -> aspectRatio;
            case "block_overlay" -> blockOverlay;
            case "china_hat" -> chinaHat;
            case "chunk_animator" -> chunkAnimator;
            case "zoom" -> zoom;
            case "no_view_bobbing" -> noViewBobbing;
            case "auto_sprint" -> autoSprint;
            case "auto_sneak" -> autoSneak;
            case "hide_hud" -> hideHud;
            case "disable_auto_jump" -> disableAutoJump;
            case "hud_fps" -> hudFps;
            case "hud_coordinates" -> hudCoordinates;
            case "hud_ping" -> hudPing;
            case "better_near" -> betterNear;
            case "hud_armor" -> hudArmor;
            case "hud_cooldowns" -> hudCooldowns;
            case "hud_inventory" -> hudInventory;
            case "hud_keystrokes" -> hudKeystrokes;
            case "custom_crosshair" -> customCrosshair;
            case "hud_clock" -> hudClock;
            case "clear_sky" -> clearSky;
            case "custom_world" -> customWorld;
            case "custom_hand" -> customHand;
            case "custom_swords" -> customSwords;
            case "entity_boxes" -> entityBoxes;
            case "friend_esp" -> friendEsp;
            case "hit_color" -> hitColor;
            case "jump_circles" -> jumpCircles;
            case "kill_effect" -> killEffect;
            case "time_changer" -> timeChanger;
            case "hud_direction" -> hudDirection;
            case "hud_biome" -> hudBiome;
            case "hud_world_time" -> hudWorldTime;
            case "hud_effects" -> hudEffects;
            case "hud_keybinds" -> hudKeybinds;
            case "hud_health" -> hudHealth;
            case "hud_hunger" -> hudHunger;
            case "hud_speed" -> hudSpeed;
            case "hud_experience" -> hudExperience;
            case "hud_air" -> hudAir;
            case "hud_saturation" -> hudSaturation;
            case "mace_smash" -> maceSmash;
            case "self_nametag" -> selfNametag;
            case "arrow_swap" -> arrowSwap;
            case "pearl_swap" -> pearlSwap;
            case "totem_counter" -> totemCounter;
            case "pearl_counter" -> pearlCounter;
            case "arrow_counter" -> arrowCounter;
            case "golden_apple_swap" -> goldenAppleSwap;
            case "streamer_mode" -> streamerMode;
            case "hud_dimension" -> hudDimension;
            case "hud_chunk" -> hudChunk;
            case "hud_held_item" -> hudHeldItem;
            case "hud_durability" -> hudDurability;
            case "hud_day_counter" -> hudDayCounter;
            default -> false;
        };
    }

    public static boolean toggle(String id) {
        switch (id) {
            case "fullbright" -> fullbright = !fullbright;
            case "animations" -> animations = !animations;
            case "aspect_ratio" -> aspectRatio = !aspectRatio;
            case "block_overlay" -> blockOverlay = !blockOverlay;
            case "china_hat" -> chinaHat = !chinaHat;
            case "chunk_animator" -> chunkAnimator = !chunkAnimator;
            case "zoom" -> zoom = !zoom;
            case "no_view_bobbing" -> noViewBobbing = !noViewBobbing;
            case "auto_sprint" -> autoSprint = !autoSprint;
            case "auto_sneak" -> autoSneak = !autoSneak;
            case "hide_hud" -> hideHud = !hideHud;
            case "disable_auto_jump" -> disableAutoJump = !disableAutoJump;
            case "hud_fps" -> hudFps = !hudFps;
            case "hud_coordinates" -> hudCoordinates = !hudCoordinates;
            case "hud_ping" -> hudPing = !hudPing;
            case "better_near" -> betterNear = !betterNear;
            case "hud_armor" -> hudArmor = !hudArmor;
            case "hud_cooldowns" -> hudCooldowns = !hudCooldowns;
            case "hud_inventory" -> hudInventory = !hudInventory;
            case "hud_keystrokes" -> hudKeystrokes = !hudKeystrokes;
            case "custom_crosshair" -> customCrosshair = !customCrosshair;
            case "hud_clock" -> hudClock = !hudClock;
            case "clear_sky" -> clearSky = !clearSky;
            case "custom_world" -> customWorld = !customWorld;
            case "custom_hand" -> customHand = !customHand;
            case "custom_swords" -> customSwords = !customSwords;
            case "entity_boxes" -> entityBoxes = !entityBoxes;
            case "friend_esp" -> friendEsp = !friendEsp;
            case "hit_color" -> hitColor = !hitColor;
            case "jump_circles" -> jumpCircles = !jumpCircles;
            case "kill_effect" -> killEffect = !killEffect;
            case "time_changer" -> timeChanger = !timeChanger;
            case "hud_direction" -> hudDirection = !hudDirection;
            case "hud_biome" -> hudBiome = !hudBiome;
            case "hud_world_time" -> hudWorldTime = !hudWorldTime;
            case "hud_effects" -> hudEffects = !hudEffects;
            case "hud_keybinds" -> hudKeybinds = !hudKeybinds;
            case "hud_health" -> hudHealth = !hudHealth;
            case "hud_hunger" -> hudHunger = !hudHunger;
            case "hud_speed" -> hudSpeed = !hudSpeed;
            case "hud_experience" -> hudExperience = !hudExperience;
            case "hud_air" -> hudAir = !hudAir;
            case "hud_saturation" -> hudSaturation = !hudSaturation;
            case "mace_smash" -> maceSmash = !maceSmash;
            case "self_nametag" -> selfNametag = !selfNametag;
            case "arrow_swap" -> arrowSwap = !arrowSwap;
            case "pearl_swap" -> pearlSwap = !pearlSwap;
            case "totem_counter" -> totemCounter = !totemCounter;
            case "pearl_counter" -> pearlCounter = !pearlCounter;
            case "arrow_counter" -> arrowCounter = !arrowCounter;
            case "golden_apple_swap" -> goldenAppleSwap = !goldenAppleSwap;
            case "streamer_mode" -> streamerMode = !streamerMode;
            case "hud_dimension" -> hudDimension = !hudDimension;
            case "hud_chunk" -> hudChunk = !hudChunk;
            case "hud_held_item" -> hudHeldItem = !hudHeldItem;
            case "hud_durability" -> hudDurability = !hudDurability;
            case "hud_day_counter" -> hudDayCounter = !hudDayCounter;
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
        if (!java.util.Set.of("animations", "aspect_ratio", "block_overlay", "china_hat", "chunk_animator", "fullbright", "zoom", "no_view_bobbing", "auto_sprint", "auto_sneak", "hide_hud", "disable_auto_jump", "hud_fps", "hud_coordinates", "hud_ping", "better_near", "hud_armor", "hud_cooldowns", "hud_inventory", "hud_keystrokes", "custom_crosshair", "hud_clock", "clear_sky", "custom_world", "custom_hand", "custom_swords", "entity_boxes", "friend_esp", "hit_color", "jump_circles", "kill_effect", "time_changer", "hud_direction", "hud_biome", "hud_world_time", "hud_effects", "hud_keybinds", "hud_health", "hud_hunger", "hud_speed", "hud_experience", "hud_air", "hud_saturation", "arrow_swap", "pearl_swap", "golden_apple_swap", "totem_counter", "pearl_counter", "arrow_counter", "hud_dimension", "hud_chunk", "hud_held_item", "hud_durability", "hud_day_counter").contains(id)) return;
        if (key == 0) key = -1;
        BINDS.put(id, key);
        SETTINGS.setProperty("bind." + id, Integer.toString(key));
        KEY_STATES.remove(id);
        save();
    }

    public static java.util.List<String> activeBindLabels() {
        java.util.List<String> labels = new java.util.ArrayList<>();
        for (String id : new String[] {"animations", "aspect_ratio", "block_overlay", "china_hat", "chunk_animator", "fullbright", "zoom", "no_view_bobbing", "auto_sprint", "auto_sneak", "hide_hud", "disable_auto_jump", "hud_fps", "hud_coordinates", "hud_ping", "better_near", "hud_armor", "hud_cooldowns", "hud_inventory", "hud_keystrokes", "custom_crosshair", "hud_clock", "clear_sky", "custom_world", "custom_hand", "custom_swords", "entity_boxes", "friend_esp", "hit_color", "jump_circles", "kill_effect", "time_changer", "hud_direction", "hud_biome", "hud_world_time", "hud_effects", "hud_keybinds", "hud_health", "hud_hunger", "hud_speed", "hud_experience", "hud_air", "hud_saturation", "hud_dimension", "hud_chunk", "hud_held_item", "hud_durability", "hud_day_counter"}) {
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
