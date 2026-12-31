package net.muha.client;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

public final class MuhaFriends {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("muha-friends.properties");
    private static final List<String> FRIENDS = new ArrayList<>();
    private static final Properties DATA = new Properties();
    private static List<String> cachedFriends = List.of();

    private static void refreshCache() { cachedFriends = List.copyOf(FRIENDS); }

    private MuhaFriends() {}

    public static void load() {
        FRIENDS.clear();
        if (Files.exists(FILE)) {
            try (var in = Files.newInputStream(FILE)) { DATA.load(in); }
            catch (IOException ignored) { return; }
        }
        int count;
        try { count = Math.min(200, Math.max(0, Integer.parseInt(DATA.getProperty("count", "0")))); }
        catch (NumberFormatException ignored) { count = 0; }
        for (int i = 0; i < count; i++) {
            String name = DATA.getProperty("friend." + i, "").trim();
            if (!name.isEmpty() && !contains(name)) FRIENDS.add(name);
        }
        refreshCache();
    }

    public static List<String> all() { return cachedFriends; }

    public static boolean add(String name) {
        String clean = name == null ? "" : name.trim();
        if (!clean.matches("[A-Za-z0-9_]{1,16}") || contains(clean) || FRIENDS.size() >= 200) return false;
        FRIENDS.add(clean);
        refreshCache();
        save();
        return true;
    }

    public static void remove(int index) {
        if (index < 0 || index >= FRIENDS.size()) return;
        FRIENDS.remove(index);
        refreshCache();
        save();
    }

    public static boolean isFriend(String name) {
        return name != null && contains(name.trim());
    }

    private static boolean contains(String name) {
        for (String friend : FRIENDS) if (friend.equalsIgnoreCase(name)) return true;
        return false;
    }

    private static void save() {
        DATA.clear();
        DATA.setProperty("count", Integer.toString(FRIENDS.size()));
        for (int i = 0; i < FRIENDS.size(); i++) DATA.setProperty("friend." + i, FRIENDS.get(i));
        try {
            Files.createDirectories(FILE.getParent());
            try (var out = Files.newOutputStream(FILE)) { DATA.store(out, "Muha Client friends"); }
        } catch (IOException ignored) {}
    }
}