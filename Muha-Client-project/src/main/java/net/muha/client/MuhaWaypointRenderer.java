package net.muha.client;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.class_1921;
import net.minecraft.class_4588;

/** Draws the selected waypoint as a visible gold beacon outline in the world. */
public final class MuhaWaypointRenderer {
    private static final double MAX_DISTANCE_SQUARED = 256.0 * 256.0;
    private MuhaWaypointRenderer() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(MuhaWaypointRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        if (!MuhaWaypoint.exists()) return;
        var gameRenderer = context.gameRenderer();
        if (gameRenderer == null) return;
        var camera = gameRenderer.method_19418();
        if (camera == null) return;
        var cameraPos = camera.method_19326();
        double x = MuhaWaypoint.selectedX();
        double y = MuhaWaypoint.selectedY();
        double z = MuhaWaypoint.selectedZ();
        double dx = x - cameraPos.field_1352;
        double dy = y - cameraPos.field_1351;
        double dz = z - cameraPos.field_1350;
        if (dx * dx + dy * dy + dz * dz > MAX_DISTANCE_SQUARED) return;

        // All coordinates passed to the world consumer are camera-relative.
        double bx = x - cameraPos.field_1352 + 0.5;
        double by = y - cameraPos.field_1351;
        double bz = z - cameraPos.field_1350 + 0.5;
        class_4588 lines = context.consumers().method_73477(class_1921.method_23594());
        int color = 0xFFFFC94A;
        double half = 0.42;
        double top = 3.0;

        line(lines, bx, by, bz, bx, by + top, bz, color);
        line(lines, bx-half, by+0.03, bz-half, bx+half, by+0.03, bz-half, color);
        line(lines, bx+half, by+0.03, bz-half, bx+half, by+0.03, bz+half, color);
        line(lines, bx+half, by+0.03, bz+half, bx-half, by+0.03, bz+half, color);
        line(lines, bx-half, by+0.03, bz+half, bx-half, by+0.03, bz-half, color);
        line(lines, bx-half, by+top, bz-half, bx+half, by+top, bz-half, color);
        line(lines, bx+half, by+top, bz-half, bx+half, by+top, bz+half, color);
        line(lines, bx+half, by+top, bz+half, bx-half, by+top, bz+half, color);
        line(lines, bx-half, by+top, bz+half, bx-half, by+top, bz-half, color);
    }

    private static void line(class_4588 out, double x1, double y1, double z1,
                             double x2, double y2, double z2, int argb) {
        int a = (argb >>> 24) & 255;
        int r = (argb >>> 16) & 255;
        int g = (argb >>> 8) & 255;
        int b = argb & 255;
        out.method_22912((float)x1, (float)y1, (float)z1)
           .method_1336(r, g, b, a)
           .method_22914(0.0F, 1.0F, 0.0F);
        out.method_22912((float)x2, (float)y2, (float)z2)
           .method_1336(r, g, b, a)
           .method_22914(0.0F, 1.0F, 0.0F);
    }
}
