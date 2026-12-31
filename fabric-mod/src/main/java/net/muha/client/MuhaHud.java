package net.muha.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.lwjgl.glfw.GLFW;

/** Small client HUD widgets: FPS, coordinates and server ping. */
public final class MuhaHud {
    private static final java.nio.file.Path POSITION_FILE =
            net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("muha-hud-position.properties");
    private static final java.util.Map<String, int[]> WIDGET_OFFSETS = new java.util.LinkedHashMap<>();
    private static String draggingWidget;
    private static double lastMouseX, lastMouseY;
    private static final java.util.Map<String, int[]> WIDGET_ANCHORS = createAnchors();

    private static java.util.Map<String, int[]> createAnchors() {
        java.util.Map<String, int[]> map = new java.util.LinkedHashMap<>();
        String[] left = {"self_nametag",};
        for (int i = 0; i < left.length; i++) map.put(left[i], new int[]{8, 26 + i * 12, 190, 13});
        map.put( new int[]{8, 38, 190, 13});
        map.put("hud_armor", new int[]{8, 8, 90, 80});
        map.put("hud_cooldowns", new int[]{8, 250, 190, 60});
        map.put("hud_inventory", new int[]{250, 250, 150, 90});
        map.put("hud_keystrokes", new int[]{12, 170, 120, 50});
        map.put("hud_effects", new int[]{8, 8, 180, 100});
        map.put("hud_keybinds", new int[]{250, 200, 140, 100});
        map.put("better_near", new int[]{250, 8, 150, 90});
        return map;
    }

    private static void beginWidget(net.minecraft.client.gui.GuiGraphics graphics, String id) {
        int[] offset = WIDGET_OFFSETS.computeIfAbsent(id, ignored -> new int[]{0, 0});
        graphics.pose().pushMatrix();
        graphics.pose().translate(offset[0], offset[1]);
    }

    private static void endWidget(net.minecraft.client.gui.GuiGraphics graphics) {
        graphics.pose().popMatrix();
    }

    private MuhaHud() {}

    public static void loadPosition() {
        java.util.Properties properties = new java.util.Properties();
        if (!java.nio.file.Files.exists(POSITION_FILE)) return;
        try (var in = java.nio.file.Files.newInputStream(POSITION_FILE)) {
            properties.load(in);
            for (String id : WIDGET_ANCHORS.keySet()) {
                WIDGET_OFFSETS.put(id, new int[]{
                        Integer.parseInt(properties.getProperty(id + ".x", "0")),
                        Integer.parseInt(properties.getProperty(id + ".y", "0"))
                });
            }
        } catch (Exception ignored) { WIDGET_OFFSETS.clear(); }
    }

    public static void beginDrag(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_1) return;
        Minecraft client = Minecraft.getInstance();
        int width = client.getWindow().getGuiScaledWidth();
        int height = client.getWindow().getGuiScaledHeight();
        String selected = null;
        double best = Double.MAX_VALUE;
        for (var entry : WIDGET_ANCHORS.entrySet()) {
            int[] a = entry.getValue();
            int[] o = WIDGET_OFFSETS.getOrDefault(entry.getKey(), new int[]{0, 0});
            int x = a[0], y = a[1];
            if (a[0] > 200) x = width - a[2] - 8;
            if (a[1] > 160) y = height - a[3] - 8;
            x += o[0]; y += o[1];
            if (mouseX >= x - 3 && mouseX <= x + a[2] && mouseY >= y - 3 && mouseY <= y + a[3]) {
                double distance = Math.pow(mouseX - x, 2) + Math.pow(mouseY - y, 2);
                if (distance < best) { best = distance; selected = entry.getKey(); }
            }
        }
        if (selected != null) { draggingWidget = selected; lastMouseX = mouseX; lastMouseY = mouseY; }
    }

    public static void drag(double deltaX, double deltaY, int button) {
        if (draggingWidget == null || button != GLFW.GLFW_MOUSE_BUTTON_1) return;
        int[] offset = WIDGET_OFFSETS.computeIfAbsent(draggingWidget, ignored -> new int[]{0, 0});
        offset[0] += (int)Math.round(deltaX);
        offset[1] += (int)Math.round(deltaY);
        lastMouseX += deltaX; lastMouseY += deltaY;
    }

    public static void endDrag() {
        if (draggingWidget == null) return;
        draggingWidget = null;
        java.util.Properties properties = new java.util.Properties();
        for (var entry : WIDGET_OFFSETS.entrySet()) {
            properties.setProperty(entry.getKey() + ".x", Integer.toString(entry.getValue()[0]));
            properties.setProperty(entry.getKey() + ".y", Integer.toString(entry.getValue()[1]));
        }
        try {
            java.nio.file.Files.createDirectories(POSITION_FILE.getParent());
            try (var out = java.nio.file.Files.newOutputStream(POSITION_FILE)) {
                properties.store(out, "Muha Client individual HUD positions");
            }
        } catch (java.io.IOException ignored) { }
    }

    private static int countItem(Minecraft client, net.minecraft.world.item.Item item) {
        int count = 0;
        for (int slot = 0; slot < client.player.getInventory().getContainerSize(); slot++) {
            var stack = client.player.getInventory().getItem(slot);
            if (stack.is(item)) count += stack.getCount();
        }
        var offhand = client.player.getOffhandItem();
        if (offhand.is(item)) count += offhand.getCount();
        return count;
    }

    public static void register() {
        HudElementRegistry.replaceElement(
                net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements.CROSSHAIR,
                original -> (graphics, deltaTracker) -> {
                    if (!MuhaModules.enabled("custom_crosshair")) original.render(graphics, deltaTracker);
                }
        );
        HudElementRegistry.attachElementAfter(
                net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath("muha_client", "custom_crosshair"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (!MuhaModules.enabled("custom_crosshair") || client.player == null || client.options.hideGui) return;
                    int centerX = client.getWindow().getGuiScaledWidth() / 2;
                    int centerY = client.getWindow().getGuiScaledHeight() / 2;
                    int color = MuhaModules.accentColor();
                    graphics.fill(centerX - 1, centerY - 7, centerX + 1, centerY - 3, color);
                    graphics.fill(centerX - 1, centerY + 3, centerX + 1, centerY + 7, color);
                    graphics.fill(centerX - 7, centerY - 1, centerX - 3, centerY + 1, color);
                    graphics.fill(centerX + 3, centerY - 1, centerX + 7, centerY + 1, color);
                    graphics.fill(centerX - 1, centerY - 1, centerX + 1, centerY + 1, 0xFFFFFFFF);
                }
        );
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("muha_client", "info_hud"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player == null || client.options.hideGui
                            || (client.screen != null && !(client.screen instanceof net.minecraft.client.gui.screens.ChatScreen))) return;

                    int y = 26;
                    String waypointInfo = MuhaMarkers.nearestInfo(client);
                    if (waypointInfo != null) {
                        graphics.drawString(client.font, waypointInfo, 8, y, MuhaModules.accentColor(), true);
                        y += 13;
                    }
                    beginWidget(graphics, "self_nametag");
                    if (MuhaModules.enabled("self_nametag")) {
                        String name = client.player.getName().getString();
                        int x = (client.getWindow().getGuiScaledWidth() - client.font.width(name)) / 2;
                        graphics.drawString(client.font, name, x, 8, MuhaModules.accentColor(), true);
                    }
                    endWidget(graphics);
                    beginWidget(graphics, );
                    if (MuhaModules.enabled()
                            && (client.player.getMainHandItem().is(net.minecraft.world.item.Items.MACE)
                            || client.player.getOffhandItem().is(net.minecraft.world.item.Items.MACE))) {
                        String line = String.format(java.util.Locale.ROOT, "MACE DROP: %.1f", Math.max(0.0F, client.player.fallDistance));
                        graphics.drawString(client.font, line, 8, y, MuhaModules.accentColor(), true);
                        y += 12;
                    }
                    endWidget(graphics);
                    beginWidget(graphics, );
                                        endWidget(graphics);

                    beginWidget(graphics, );
                                        endWidget(graphics);

                    beginWidget(graphics, );
                    if (!MuhaModules.enabled("streamer_mode") && MuhaModules.enabled() && client.level != null) {
                        String biome = client.level.getBiome(client.player.blockPosition())
                                .unwrapKey()
                                .map(Object::toString)
                                .map(key -> key.substring(key.lastIndexOf(" / ") + 3, key.length() - 1)
                                        .replace("minecraft:", "").replace('_', ' ').toUpperCase(java.util.Locale.ROOT))
                                .orElse("НЕИЗВЕСТНО");
                        graphics.drawString(client.font, "БИОМ: " + biome, 8, y, MuhaModules.accentColor(), true);
                        y += 12;
                    }
                    endWidget(graphics);

                    beginWidget(graphics, );
                                        endWidget(graphics);

                    beginWidget(graphics, );
                                        endWidget(graphics);

                    beginWidget(graphics, );
                                        endWidget(graphics);

                    beginWidget(graphics, );
                                        endWidget(graphics);
                    beginWidget(graphics, );
                                        endWidget(graphics);
                    beginWidget(graphics, );
                                        endWidget(graphics);
                    beginWidget(graphics, );
                                        endWidget(graphics);
                    beginWidget(graphics, );
                                        endWidget(graphics);
                    beginWidget(graphics, );
                                        endWidget(graphics);

                    beginWidget(graphics, );
                    if (MuhaModules.enabled() && client.level != null) {
                        long ticks = Math.floorMod(client.level.getDayTime(), 24000L);
                        int hours = (int)((ticks / 1000L + 6L) % 24L);
                        int minutes = (int)((ticks % 1000L) * 60L / 1000L);
                        String worldTime = String.format(java.util.Locale.ROOT, "МИР: %02d:%02d", hours, minutes);
                        graphics.drawString(client.font, worldTime, 8, y, MuhaModules.accentColor(), true);
                        y += 12;
                    }
                    endWidget(graphics);

                    beginWidget(graphics, );
                    if (MuhaModules.enabled() && client.level != null) {
                        String dimension = client.level.dimension().toString().replace("minecraft:", "").toUpperCase(java.util.Locale.ROOT);
                        graphics.drawString(client.font, "ИЗМЕРЕНИЕ: " + dimension, 8, y, MuhaModules.accentColor(), true);
                        y += 12;
                    }
                    endWidget(graphics);

                    beginWidget(graphics, );
                                        endWidget(graphics);

                    beginWidget(graphics, );
                                        endWidget(graphics);

                    beginWidget(graphics, );
                                        endWidget(graphics);

                    beginWidget(graphics, );
                    if (MuhaModules.enabled() && client.level != null) {
                        long day = Math.floorDiv(client.level.getDayTime(), 24000L) + 1L;
                        graphics.drawString(client.font, "ДЕНЬ МИРА: " + Math.max(1L, day), 8, y,
                                MuhaModules.accentColor(), true);
                        y += 12;
                    }
                    endWidget(graphics);

                    beginWidget(graphics, );
                                        endWidget(graphics);
                    beginWidget(graphics, );
                    if (!MuhaModules.enabled("streamer_mode") && MuhaModules.enabled()) {
                        var connection = client.getConnection();
                        var info = connection == null ? null : connection.getPlayerInfo(client.player.getUUID());
                        String ping = info == null ? "PING: --" : "PING: " + info.getLatency() + " ms";
                        graphics.drawString(client.font, ping, 8, y, 0xFFFFFFFF, true);
                        y += 12;
                    }
                    endWidget(graphics);
                    beginWidget(graphics, );
                    if (!MuhaModules.enabled("streamer_mode") && MuhaModules.enabled()) {
                        var pos = client.player.position();
                        String coords = String.format(java.util.Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                                pos.x, pos.y, pos.z);
                        graphics.drawString(client.font, coords, 8, y, 0xFFFFFFFF, true);
                    }
                    endWidget(graphics);

                    beginWidget(graphics, "hud_armor");
                    if (MuhaModules.enabled("hud_armor")) {
                        int armorX = 8;
                        int armorY = 8;
                        net.minecraft.world.entity.EquipmentSlot[] slots = {
                                net.minecraft.world.entity.EquipmentSlot.FEET,
                                net.minecraft.world.entity.EquipmentSlot.LEGS,
                                net.minecraft.world.entity.EquipmentSlot.CHEST,
                                net.minecraft.world.entity.EquipmentSlot.HEAD
                        };
                        for (var slot : slots) {
                            var stack = client.player.getItemBySlot(slot);
                            if (stack.isEmpty()) continue;
                            int percent = stack.isDamageableItem()
                                    ? Math.max(0, 100 - (int)Math.round(100.0 * stack.getDamageValue() / stack.getMaxDamage()))
                                    : 100;
                            graphics.renderItem(stack, armorX, armorY - 2);
                            graphics.drawString(client.font, percent + "%", armorX + 20, armorY + 3, 0xFFFFFFFF, true);
                            armorY += 20;
                        }
                    }
                    endWidget(graphics);

                    beginWidget(graphics, "hud_cooldowns");
                    if (MuhaModules.enabled("hud_cooldowns")) {
                        int cooldownY = client.getWindow().getGuiScaledHeight() - 22;
                        int cooldownX = 8;
                        int shown = 0;
                        for (int slot = 0; slot < 9; slot++) {
                            var stack = client.player.getInventory().getItem(slot);
                            if (stack.isEmpty()) continue;
                            float remaining = client.player.getCooldowns().getCooldownPercent(stack, 0.0F);
                            if (remaining <= 0.001F) continue;
                            String label = stack.getHoverName().getString() + "  " + Math.round(remaining * 100.0F) + "%";
                            graphics.drawString(client.font, label, cooldownX, cooldownY - shown * 12,
                                    0xFFFFC46B, true);
                            shown++;
                        }
                        if (shown > 0) {
                            graphics.drawString(client.font, "COOLDOWNS", cooldownX, cooldownY - shown * 12 - 13,
                                    0xFFB98BFF, true);
                        }
                    }
                    endWidget(graphics);

                    beginWidget(graphics, "hud_inventory");
                    if (MuhaModules.enabled("hud_inventory")) {
                        int inventoryX = client.getWindow().getGuiScaledWidth() - 150;
                        int inventoryY = client.getWindow().getGuiScaledHeight() - 92;
                        graphics.drawString(client.font, "INVENTORY", inventoryX, inventoryY, 0xFFB98BFF, true);
                        int shown = 0;
                        for (int slot = 9; slot < 36 && shown < 6; slot++) {
                            var stack = client.player.getInventory().getItem(slot);
                            if (stack.isEmpty()) continue;
                            String label = stack.getHoverName().getString() + " x" + stack.getCount();
                            graphics.drawString(client.font, label, inventoryX, inventoryY + 12 + shown * 11, 0xFFFFFFFF, true);
                            shown++;
                        }
                        if (shown == 0) {
                            graphics.drawString(client.font, "Пусто", inventoryX, inventoryY + 12, 0xFF9BA7BB, true);
                        }
                    }
                    endWidget(graphics);

                    beginWidget(graphics, "hud_keystrokes");
                    if (MuhaModules.enabled("hud_keystrokes")) {
                        long window = client.getWindow().handle();
                        int baseX = 12;
                        int baseY = client.getWindow().getGuiScaledHeight() - 70;
                        String[] labels = {"W", "A", "S", "D", "SPACE"};
                        int[] keys = {GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_S, GLFW.GLFW_KEY_D, GLFW.GLFW_KEY_SPACE};
                        int[] xs = {baseX + 22, baseX, baseX + 22, baseX + 44, baseX + 66};
                        int[] ys = {baseY, baseY + 22, baseY + 22, baseY + 22, baseY};
                        int[] widths = {20, 20, 20, 20, 48};
                        for (int i = 0; i < labels.length; i++) {
                            boolean pressed = GLFW.glfwGetKey(window, keys[i]) == GLFW.GLFW_PRESS;
                            int color = pressed ? 0xFF7654B8 : 0xCC171E2B;
                            graphics.fill(xs[i], ys[i], xs[i] + widths[i], ys[i] + 19, color);
                            int textX = xs[i] + (widths[i] - client.font.width(labels[i])) / 2;
                            graphics.drawString(client.font, labels[i], textX, ys[i] + 5, 0xFFFFFFFF, false);
                        }
                    }
                    endWidget(graphics);

                    beginWidget(graphics, "hud_effects");
                    if (MuhaModules.enabled("hud_effects")) {
                        int effectsY = 8;
                        var effects = client.player.getActiveEffects();
                        if (!effects.isEmpty()) {
                            graphics.drawString(client.font, "ЭФФЕКТЫ", 8, effectsY, MuhaModules.accentColor(), true);
                            effectsY += 12;
                            for (var effect : effects) {
                                String name = effect.getEffect().value().getDisplayName().getString();
                                int duration = Math.max(0, effect.getDuration());
                                String time = duration == 32767 ? "∞" : String.format(java.util.Locale.ROOT, "%d:%02d", duration / 1200, (duration / 20) % 60);
                                graphics.drawString(client.font, name + "  " + time, 8, effectsY, 0xFFFFFFFF, true);
                                effectsY += 11;
                                if (effectsY > client.getWindow().getGuiScaledHeight() / 2) break;
                            }
                        }
                    }
                    endWidget(graphics);

                    beginWidget(graphics, "hud_keybinds");
                    if (!MuhaModules.enabled("streamer_mode") && MuhaModules.enabled("hud_keybinds")) {
                        var binds = MuhaModules.activeBindLabels();
                        int bx = client.getWindow().getGuiScaledWidth() - 120;
                        int by = client.getWindow().getGuiScaledHeight() - 18 - binds.size() * 11;
                        if (!binds.isEmpty()) {
                            graphics.drawString(client.font, "KEYBINDS", bx, by - 13, MuhaModules.accentColor(), true);
                            for (String bind : binds) {
                                int split = bind.indexOf("|");
                                String line = (split < 0 ? bind : bind.substring(0, split)) + "  [" + (split < 0 ? "" : bind.substring(split + 1)) + "]";
                                if (client.font.width(line) > 116) line = line.substring(0, Math.min(line.length(), 18)) + "...";
                                graphics.drawString(client.font, line, bx, by, 0xFFFFFFFF, true);
                                by += 11;
                            }
                        }
                    }
                    endWidget(graphics);

                    beginWidget(graphics, "better_near");
                    if (MuhaModules.enabled("better_near") && client.level != null) {
                        List<net.minecraft.client.player.AbstractClientPlayer> nearby = new ArrayList<>();
                        for (var other : client.level.players()) {
                            if (other == client.player || !other.isAlive() || other.isInvisible()) continue;
                            if (client.player.distanceTo(other) > 64.0f) continue;
                            if (client.player.hasLineOfSight(other)) nearby.add(other);
                        }
                        nearby.sort(Comparator.comparingDouble(client.player::distanceTo));
                        int nearY = 8;
                        graphics.drawString(client.font, "BETTER NEAR", client.getWindow().getGuiScaledWidth() - 112,
                                nearY, 0xFFB98BFF, true);
                        nearY += 12;
                        int shown = 0;
                        for (var other : nearby) {
                            if (shown++ >= 5) break;
                            int distance = Math.round(client.player.distanceTo(other));
                            String line = other.getName().getString() + "  " + distance + "m";
                            int x = client.getWindow().getGuiScaledWidth() - 8 - client.font.width(line);
                            graphics.drawString(client.font, line, x, nearY, 0xFFFFFFFF, true);
                            nearY += 11;
                        }
                        if (nearby.isEmpty()) {
                            String empty = "Никого рядом";
                            graphics.drawString(client.font, empty,
                                    client.getWindow().getGuiScaledWidth() - 8 - client.font.width(empty),
                                    nearY, 0xFF9BA7BB, true);
                        }
                    }
                    endWidget(graphics);
                }
        );
    }
}
