package net.muha.client;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.class_12249;
import net.minecraft.class_4588;

/** Draws every saved waypoint as a gold world-space beacon outline. */
public final class MuhaWaypointRenderer {
    private static final double MAX_DISTANCE_SQUARED = 256.0 * 256.0;
    private MuhaWaypointRenderer() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(MuhaWaypointRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        var gameRenderer = context.gameRenderer();
        if (gameRenderer == null || !MuhaWaypoint.visible()) return;
        var camera = gameRenderer.method_19418();
        if (camera == null) return;
        var cameraPos = camera.method_71156();
        class_4588 lines = context.consumers().method_73477(class_12249.field_64042);
        for (MuhaWaypoint.MarkerView marker : MuhaWaypoint.allMarkers()) {
            double dx = marker.x() - cameraPos.field_1352;
            double dy = marker.y() - cameraPos.field_1351;
            double dz = marker.z() - cameraPos.field_1350;
            if (dx * dx + dy * dy + dz * dz > MAX_DISTANCE_SQUARED) continue;
            double x = dx + 0.5, y = dy, z = dz + 0.5;
            int color = 0xFFFFC94A;
            double half = 0.42, top = 3.0;
            line(lines,x,y,z,x,y+top,z,color);
            line(lines,x-half,y+0.03,z-half,x+half,y+0.03,z-half,color);
            line(lines,x+half,y+0.03,z-half,x+half,y+0.03,z+half,color);
            line(lines,x+half,y+0.03,z+half,x-half,y+0.03,z+half,color);
            line(lines,x-half,y+0.03,z+half,x-half,y+0.03,z-half,color);
            line(lines,x-half,y+top,z-half,x+half,y+top,z-half,color);
            line(lines,x+half,y+top,z-half,x+half,y+top,z+half,color);
            line(lines,x+half,y+top,z+half,x-half,y+top,z+half,color);
            line(lines,x-half,y+top,z+half,x-half,y+top,z-half,color);
        }
    }

    private static void line(class_4588 out,double x1,double y1,double z1,
                             double x2,double y2,double z2,int argb) {
        int a=(argb>>>24)&255,r=(argb>>>16)&255,g=(argb>>>8)&255,b=argb&255;
        out.method_22912((float)x1,(float)y1,(float)z1).method_1336(r,g,b,a).method_22914(0.0F,1.0F,0.0F);
        out.method_22912((float)x2,(float)y2,(float)z2).method_1336(r,g,b,a).method_22914(0.0F,1.0F,0.0F);
    }
}
