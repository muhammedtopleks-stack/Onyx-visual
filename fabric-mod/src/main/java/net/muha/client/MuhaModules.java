package net.muha.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Small, deliberately client-side module registry with persistent settings. */
public final class MuhaModules {
    private static final Properties SETTINGS = new Properties();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("muha-client.properties");
    private static boolean fullbright;
    private static boolean zoom;
    private static double previousGamma = -1;
    private static int previousFov = -1;

    private MuhaModules() {}

    public static void load() {
        if (Files.exists(FILE)) {
            try (var in = Files.newInputStream(FILE)) { SETTINGS.load(in); }
            catch (IOException ignored) { }
        }
        fullbright = Boolean.parseBoolean(SETTINGS.getProperty("fullbright", "false"));
        zoom = Boolean.parseBoolean(SETTINGS.getProperty("zoom", "false"));
        apply(Minecraft.getInstance());
    }

    public static void tick(Minecraft client) {
        if (client == null || client.options == null) return;
        if (fullbright) {
            if (previousGamma < 0) previousGamma = client.options.gamma().get();
            client.options.gamma().set(1.0);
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
    }

    private static void apply(Minecraft client) { tick(client); }

    public static boolean enabled(String id) {
        return switch (id) {
            case "fullbright" -> fullbright;
            case "zoom" -> zoom;
            default -> false;
        };
    }

    public static boolean toggle(String id) {
        switch (id) {
            case "fullbright" -> fullbright = !fullbright;
            case "zoom" -> zoom = !zoom;
            default -> { return false; }
        }
        SETTINGS.setProperty(id, Boolean.toString(enabled(id)));
        save();
        tick(Minecraft.getInstance());
        return true;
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
