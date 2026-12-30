package net.muha.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Small client HUD widgets: FPS, coordinates and server ping. */
public final class MuhaHud {
    private MuhaHud() {}

    public static void register() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("muha_client", "info_hud"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player == null || client.options.hideGui || client.screen != null) return;

                    int y = 8;
                    if (MuhaModules.enabled("hud_fps")) {
                        graphics.drawString(client.font, "FPS: " + client.getFps(), 8, y, 0xFFFFFFFF, true);
                        y += 12;
                    }
                    if (MuhaModules.enabled("hud_ping")) {
                        var connection = client.getConnection();
                        var info = connection == null ? null : connection.getPlayerInfo(client.player.getUUID());
                        String ping = info == null ? "PING: --" : "PING: " + info.getLatency() + " ms";
                        graphics.drawString(client.font, ping, 8, y, 0xFFFFFFFF, true);
                        y += 12;
                    }
                    if (MuhaModules.enabled("hud_coordinates")) {
                        var pos = client.player.position();
                        String coords = String.format(java.util.Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                                pos.x, pos.y, pos.z);
                        graphics.drawString(client.font, coords, 8, y, 0xFFFFFFFF, true);
                    }

                    if (MuhaModules.enabled("hud_armor")) {
                        int armorY = 8;
                        graphics.drawString(client.font, "ARMOR", 8, armorY, 0xFFB98BFF, true);
                        armorY += 12;
                        String[] slots = {"Ботинки", "Поножи", "Нагрудник", "Шлем"};
                        for (int i = 0; i < client.player.getInventory().armor.size(); i++) {
                            var stack = client.player.getInventory().armor.get(i);
                            if (stack.isEmpty()) continue;
                            int percent = stack.isDamageableItem()
                                    ? Math.max(0, 100 - (int)Math.round(100.0 * stack.getDamageValue() / stack.getMaxDamage()))
                                    : 100;
                            String line = slots[i] + ": " + percent + "%";
                            graphics.drawString(client.font, line, 8, armorY, percent <= 20 ? 0xFFFF7777 : 0xFFFFFFFF, true);
                            armorY += 11;
                        }
                    }

                    if (MuhaModules.enabled("hud_cooldowns")) {
                        int cooldownY = client.getWindow().getGuiScaledHeight() - 22;
                        int cooldownX = 8;
                        int shown = 0;
                        for (int slot = 0; slot < 9; slot++) {
                            var stack = client.player.getInventory().getItem(slot);
                            if (stack.isEmpty()) continue;
                            float remaining = client.player.getCooldowns().getCooldownPercent(stack.getItem(), 0.0F);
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
                }
        );
    }
}
