package net.muha.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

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
                }
        );
    }
}
