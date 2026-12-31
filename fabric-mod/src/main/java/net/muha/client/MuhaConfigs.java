package net.muha.client;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public final class MuhaConfigs {
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("muha-profiles");
    private MuhaConfigs() {}

    public static List<String> all() {
        try {
            Files.createDirectories(DIR);
            try (Stream<Path> files = Files.list(DIR)) {
                return files.filter(Files::isRegularFile)
                        .map(p -> p.getFileName().toString())
                        .filter(n -> n.endsWith(".properties"))
                        .map(n -> n.substring(0, n.length() - 11))
                        .sorted(String.CASE_INSENSITIVE_ORDER)
                        .limit(100).toList();
            }
        } catch (IOException ignored) { return List.of(); }
    }

    public static boolean save(String name) { return MuhaModules.saveProfile(name); }
    public static boolean load(String name) { return MuhaModules.loadProfile(name); }

    public static boolean remove(String name) {
        if (name == null || !name.matches("[A-Za-z0-9_ -]{1,24}")) return false;
        try { return Files.deleteIfExists(DIR.resolve(name + ".properties")); }
        catch (IOException ignored) { return false; }
    }
}
