package net.muha.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_310;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Properties;

/** One persistent personal coordinate marker. It is informational only. */
public final class MuhaWaypoint {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("muha-waypoint.properties");
    private static boolean present;
    private static double x, y, z;
    private static String status = "Метка не создана";

    private MuhaWaypoint() {}
    static Path file() { return FILE; }

    public static void load() {
        present = false; x = y = z = 0; status = "Метка не создана";
        if (!Files.isRegularFile(FILE)) return;
        Properties data = new Properties();
        try (var in = Files.newInputStream(FILE)) {
            data.load(in);
            double loadedX = Double.parseDouble(data.getProperty("x"));
            double loadedY = Double.parseDouble(data.getProperty("y"));
            double loadedZ = Double.parseDouble(data.getProperty("z"));
            if (!Double.isFinite(loadedX) || !Double.isFinite(loadedY) || !Double.isFinite(loadedZ)) {
                status = "Файл метки повреждён"; return;
            }
            x = loadedX; y = loadedY; z = loadedZ; present = true; status = "Метка загружена";
        } catch (IOException | NumberFormatException | NullPointerException ex) {
            status = "Не удалось прочитать метку";
        }
    }

    public static boolean createAtPlayer() {
        class_310 client = class_310.method_1551();
        if (client == null || client.field_1724 == null) { status = "Войди в мир или на сервер"; return false; }
        var pos = client.field_1724.method_73189();
        double newX = Math.floor(pos.field_1352), newY = Math.floor(pos.field_1351), newZ = Math.floor(pos.field_1350);
        if (!save(newX, newY, newZ)) { status = "Не удалось сохранить метку"; return false; }
        x = newX; y = newY; z = newZ; present = true; status = "Метка создана и сохранена"; return true;
    }

    public static boolean clear() {
        try {
            Files.deleteIfExists(FILE); present = false; x = y = z = 0; status = "Метка удалена"; return true;
        } catch (IOException ex) { status = "Не удалось удалить файл метки"; return false; }
    }

    public static boolean exists() { return present; }
    public static String status() { return status; }
    public static String coordinates() {
        return present ? String.format(Locale.ROOT, "X %.0f  Y %.0f  Z %.0f", x, y, z) : "Метка не создана";
    }

    public static String distanceText() {
        class_310 client = class_310.method_1551();
        if (!present || client == null || client.field_1724 == null) return "МЕТКА: НЕТ";
        var p = client.field_1724.method_73189();
        double dx = p.field_1352 - x, dy = p.field_1351 - y, dz = p.field_1350 - z;
        return "МЕТКА: " + Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz)) + "м";
    }

    private static boolean save(double saveX, double saveY, double saveZ) {
        Properties data = new Properties();
        data.setProperty("x", Double.toString(saveX)); data.setProperty("y", Double.toString(saveY)); data.setProperty("z", Double.toString(saveZ));
        Path temp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
        try {
            Files.createDirectories(FILE.getParent());
            try (var out = Files.newOutputStream(temp)) { data.store(out, "Muha Client waypoint coordinates"); }
            try { Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (java.nio.file.AtomicMoveNotSupportedException ex) { Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING); }
            return true;
        } catch (IOException ex) { return false; }
        finally { try { Files.deleteIfExists(temp); } catch (IOException ignored) { } }
    }
}