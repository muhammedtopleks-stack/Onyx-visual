package net.muha.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class MuhaMarkers {
    public record Marker(String name, int x, int y, int z, String dimension) {
        public Marker(String name, int x, int y, int z) { this(name, x, y, z, ""); }
    }
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("muha-markers.properties");
    private static final List<Marker> MARKERS = new ArrayList<>();
    private MuhaMarkers() {}

    public static void load() {
        MARKERS.clear();
        Properties p = new Properties();
        if (!Files.exists(FILE)) return;
        try (var in = Files.newInputStream(FILE)) {
            p.load(in);
            int count = Math.min(200, Integer.parseInt(p.getProperty("count", "0")));
            for (int i = 0; i < count; i++) {
                String prefix = "marker." + i + ".";
                MARKERS.add(new Marker(p.getProperty(prefix + "name", "Метка " + (i + 1)),
                        Integer.parseInt(p.getProperty(prefix + "x", "0")),
                        Integer.parseInt(p.getProperty(prefix + "y", "64")),
                        Integer.parseInt(p.getProperty(prefix + "z", "0")),
                        p.getProperty(prefix + "dimension", "")));
            }
        } catch (Exception ignored) { MARKERS.clear(); }
    }

    public static List<Marker> all() { return List.copyOf(MARKERS); }

    public static boolean add(String name, int x, int y, int z) {
        return add(name, x, y, z, "");
    }

    public static boolean add(String name, int x, int y, int z, String dimension) {
        if (MARKERS.size() >= 200) return false;
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) clean = "Метка " + (MARKERS.size() + 1);
        if (clean.length() > 32) clean = clean.substring(0, 32);
        MARKERS.add(new Marker(clean, x, y, z, dimension == null ? "" : dimension));
        save();
        return true;
    }

    public static void remove(int index) {
        if (index >= 0 && index < MARKERS.size()) { MARKERS.remove(index); save(); }
    }

    private static void save() {
        Properties p = new Properties();
        p.setProperty("count", Integer.toString(MARKERS.size()));
        for (int i = 0; i < MARKERS.size(); i++) {
            Marker m = MARKERS.get(i);
            String prefix = "marker." + i + ".";
            p.setProperty(prefix + "name", m.name());
            p.setProperty(prefix + "x", Integer.toString(m.x()));
            p.setProperty(prefix + "y", Integer.toString(m.y()));
            p.setProperty(prefix + "z", Integer.toString(m.z()));
            p.setProperty(prefix + "dimension", m.dimension());
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (var out = Files.newOutputStream(FILE)) { p.store(out, "Muha Client waypoints"); }
        } catch (Exception ignored) {}
    }

    public static String nearestInfo(Minecraft client) {
        if (client.player == null || MARKERS.isEmpty()) return null;
        Marker nearest = null;
        double best = Double.MAX_VALUE;
        String currentDimension = client.level == null ? "" : client.level.dimension().toString();
        for (Marker marker : MARKERS) {
            if (!marker.dimension().isEmpty() && !marker.dimension().equals(currentDimension)) continue;
            double dx = marker.x() + 0.5 - client.player.getX();
            double dz = marker.z() + 0.5 - client.player.getZ();
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance < best) { best = distance; nearest = marker; }
        }
        if (nearest == null) return null;
        double dx = nearest.x() + 0.5 - client.player.getX();
        double dz = nearest.z() + 0.5 - client.player.getZ();
        double bearing = Math.toDegrees(Math.atan2(-dx, dz));
        double relative = Math.floorMod((int)Math.round(bearing - client.player.getYRot()), 360);
        String direction = relative < 22 || relative >= 338 ? "ВПЕРЁД" :
                relative < 67 ? "ВПРАВО" : relative < 112 ? "СПРАВА" :
                relative < 158 ? "НАЗАД-ВПРАВО" : relative < 202 ? "НАЗАД" :
                relative < 248 ? "НАЗАД-ВЛЕВО" : relative < 292 ? "СЛЕВА" : "ВЛЕВО";
        return "МЕТКА: " + nearest.name() + " • " + Math.round(best) + " м • " + direction
                + " • ΔY " + (nearest.y() - client.player.blockPosition().getY())
                + " • XYZ " + nearest.x() + " " + nearest.y() + " " + nearest.z();
    }
}
