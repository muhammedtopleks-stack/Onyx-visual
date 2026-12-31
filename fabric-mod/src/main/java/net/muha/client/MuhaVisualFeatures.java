package net.muha.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.BlockOutlineRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Render hooks for the requested block outline and ChinaHat visuals. */
public final class MuhaVisualFeatures {
    private MuhaVisualFeatures() {}

    public static void register() {
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, state) -> {
            if (!MuhaModules.enabled("block_overlay")) return true;
            Minecraft client = Minecraft.getInstance();
            Vec3 camera = client.gameRenderer.getMainCamera().position();
            BlockPos pos = state.pos();
            PoseStack matrices = context.matrices();
            matrices.pushPose();
            matrices.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
            VertexConsumer lines = context.consumers().getBuffer(RenderTypes.LINES);
            PoseStack.Pose pose = matrices.last();
            int color = MuhaModules.accentColor();
            lines.setLineWidth(2.0F);
            state.shape().forAllEdges((x1, y1, z1, x2, y2, z2) -> {
                lines.addVertex(pose, (float)x1, (float)y1, (float)z1).setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F);
                lines.addVertex(pose, (float)x2, (float)y2, (float)z2).setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F);
            });
            matrices.popPose();
            return false;
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (!MuhaModules.enabled("china_hat")) return;
            Minecraft client = Minecraft.getInstance();
            Player player = client.player;
            if (player == null || client.level == null || player.isSpectator()) return;

            Vec3 camera = client.gameRenderer.getMainCamera().getPosition();
            double px = player.getX() - camera.x;
            double py = player.getY() + player.getBbHeight() + 0.12 - camera.y;
            double pz = player.getZ() - camera.z;
            double radius = 0.62;
            double apexY = py + 0.24;
            int color = MuhaModules.accentColor();

            PoseStack matrices = context.matrices();
            matrices.pushPose();
            VertexConsumer lines = context.consumers().getBuffer(RenderType.lines());
            PoseStack.Pose pose = matrices.last();
            lines.setLineWidth(2.0F);
            int segments = 48;
            for (int i = 0; i < segments; i++) {
                double a1 = Math.PI * 2.0 * i / segments;
                double a2 = Math.PI * 2.0 * (i + 1) / segments;
                float x1 = (float)(px + Math.cos(a1) * radius);
                float z1 = (float)(pz + Math.sin(a1) * radius);
                float x2 = (float)(px + Math.cos(a2) * radius);
                float z2 = (float)(pz + Math.sin(a2) * radius);
                line(lines, pose, x1, (float)py, z1, x2, (float)py, z2, color);
                if (i % 3 == 0) line(lines, pose, x1, (float)py, z1, (float)px, (float)apexY, (float)pz, color);
            }
            matrices.popPose();
        });
    }

    private static void line(VertexConsumer consumer, PoseStack.Pose pose,
                             float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        consumer.addVertex(pose, x1, y1, z1).setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F);
        consumer.addVertex(pose, x2, y2, z2).setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
