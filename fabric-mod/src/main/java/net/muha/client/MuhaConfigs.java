package net.muha.client;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public final class MuhaConfigs {
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("muha-profiles");
    private static List<String> cachedProfiles = List.of();
    private static boolean cacheLoaded;
    private MuhaConfigs() {}

    public static List<String> all() {
        if (cacheLoaded) return cachedProfiles;
        refresh();
        return cachedProfiles;
    }

    private static void refresh() {
        try {
            Files.createDirectories(DIR);
            try (Stream<Path> files = Files.list(DIR)) {
                cachedProfiles = files.filter(Files::isRegularFile)
                        .map(p -> p.getFileName().toString())
                        .filter(n -> n.endsWith(".properties"))
                        .map(n -> n.substring(0, n.length() - 11))
                        .sorted(String.CASE_INSENSITIVE_ORDER)
                        .limit(100).toList();
                cacheLoaded = true;
            }
        } catch (IOException ignored) { cachedProfiles = List.of(); cacheLoaded = true; }
    }

    public static boolean save(String name) {
        boolean saved = MuhaModules.saveProfile(name);
        if (saved) refresh();
        return saved;
    }
    public static boolean load(String name) { return MuhaModules.loadProfile(name); }

    public static boolean remove(String name) {
        if (name == null || !name.matches("[A-Za-z0-9_ -]{1,24}")) return false;
        try {
            boolean removed = Files.deleteIfExists(DIR.resolve(name + ".properties"));
            if (removed) refresh();
            return removed;
        } catch (IOException ignored) { return false; }
    }
}
