package net.muha.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Client-only visual options. Original game settings are restored when a module is disabled. */
public final class MuhaModules {
    private static final Properties SETTINGS = new Properties();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("muha-client.properties");
    private static boolean fullbright;
    private static boolean zoom;
    private static boolean noViewBobbing;\n    private static String accentName = "purple";
    private static double previousGamma = -1;
    private static int previousFov = -1;
    private static Boolean previousViewBobbing;

    private MuhaModules() {}

    public static void load() {
        if (Files.exists(FILE)) {
            try (var in = Files.newInputStream(FILE)) { SETTINGS.load(in); }
            catch (IOException ignored) { }
        }
        fullbright = Boolean.parseBoolean(SETTINGS.getProperty("fullbright", "false"));
        zoom = Boolean.parseBoolean(SETTINGS.getProperty("zoom", "false"));
        noViewBobbing = Boolean.parseBoolean(SETTINGS.getProperty("no_view_bobbing", "false"));\n        accentName = SETTINGS.getProperty("accent_color", "purple");\n        if (!java.util.Set.of("purple", "blue", "cyan", "pink", "red", "green").contains(accentName)) accentName = "purple";
        apply(Minecraft.getInstance());
    }

    public static void tick(Minecraft client) {
        if (client == null || client.options == null) return;
        if (fullbright) {
            if (previousGamma < 0) previousGamma = client.options.gamma().get();
            client.options.gamma().set(16.0);
        } else if (previousGamma >= 0) {
            client.options.gamma().set(previousGamma);
            previousGamma = -1;
        }
        if (zoom) {
            if (previousFov < 0) previousFov = client.options.fov().get();
            client.options.fov().set(30);
        } else if (previousFov >= 0) {
            client.options.fov().set(previousFov);
            previousFov = -1;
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
            case "zoom" -> zoom;
            case "no_view_bobbing" -> noViewBobbing;
            default -> false;
        };
    }

    public static boolean toggle(String id) {
        switch (id) {
            case "fullbright" -> fullbright = !fullbright;
            case "zoom" -> zoom = !zoom;
            case "no_view_bobbing" -> noViewBobbing = !noViewBobbing;
            default -> { return false; }
        }
        SETTINGS.setProperty(id, Boolean.toString(enabled(id)));
        save();
        tick(Minecraft.getInstance());
        return true;
    }

    public static String accentName() { return accentName; }\n\n    public static int accentColor() {\n        return switch (accentName) {\n            case "blue" -> 0xFF579BFF;\n            case "cyan" -> 0xFF43D6D0;\n            case "pink" -> 0xFFFF70B7;\n            case "red" -> 0xFFFF6868;\n            case "green" -> 0xFF71D69A;\n            default -> 0xFF9B5CFF;\n        };\n    }\n\n    public static void setAccent(String color) {\n        if (!java.util.Set.of("purple", "blue", "cyan", "pink", "red", "green").contains(color)) return;\n        accentName = color;\n        SETTINGS.setProperty("accent_color", color);\n        save();\n    }\n\n    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (var out = Files.newOutputStream(FILE)) {
                SETTINGS.store(out, "Muha Client settings");
            }
        } catch (IOException ignored) { }
    }
}
