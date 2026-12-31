package net.muha.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Client-only cosmetic effects requested for Muha Client. */
public final class MuhaRequestedEffects {
    private record Ring(Vec3 position, int age, boolean kill) {}
    private static final List<Ring> RINGS = new ArrayList<>();
    private static final Set<UUID> SEEN_DEATHS = new HashSet<>();
    private static boolean wasOnGround = true;
    private MuhaRequestedEffects() {}

    public static void register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("muha_client", "hit_color"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (!MuhaModules.enabled("hit_color") || client.player == null
                            || client.options.hideGui || !(client.crosshairPickEntity instanceof LivingEntity target)
                            || target.hurtTime <= 0) return;
                    int color = MuhaModules.accentColor();
                    int cx = client.getWindow().getGuiScaledWidth() / 2;
                    int cy = client.getWindow().getGuiScaledHeight() / 2;
                    graphics.fill(cx - 5, cy - 5, cx + 5, cy - 3, color);
                    graphics.fill(cx - 5, cy + 3, cx + 5, cy + 5, color);
                    graphics.fill(cx - 5, cy - 3, cx - 3, cy + 3, color);
                    graphics.fill(cx + 3, cy - 3, cx + 5, cy + 3, color);
                });
        WorldRenderEvents.AFTER_ENTITIES.register(context -> renderRings(context));
    }

    public static void tick(Minecraft client) {
        if (client == null || client.player == null || client.level == null) {
            wasOnGround = true;
            SEEN_DEATHS.clear();
            return;
        }
        var player = client.player;
        boolean grounded = player.onGround();
        if (MuhaModules.enabled("jump_circles") && wasOnGround && !grounded
                && player.getDeltaMovement().y > 0.12D) {
            RINGS.add(new Ring(player.position().add(0.0D, 0.04D, 0.0D), 0, false));
        }
        wasOnGround = grounded;

        if (MuhaModules.enabled("kill_effect")) {
            var nearby = client.level.getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(24.0D),
                    entity -> entity != player && entity.isDeadOrDying()
                            && entity.getLastHurtByMob() == player);
            for (LivingEntity entity : nearby) {
                if (SEEN_DEATHS.add(entity.getUUID())) {
                    RINGS.add(new Ring(entity.position().add(0.0D, 0.05D, 0.0D), 0, true));
                }
            }
        }
        if (SEEN_DEATHS.size() > 512) SEEN_DEATHS.clear();

        for (int i = 0; i < RINGS.size(); i++) {
            Ring ring = RINGS.get(i);
            RINGS.set(i, new Ring(ring.position(), ring.age() + 1, ring.kill()));
        }
        RINGS.removeIf(ring -> ring.age() > (ring.kill() ? 28 : 36));
        if (!MuhaModules.enabled("jump_circles") && !MuhaModules.enabled("kill_effect")) {
            RINGS.clear();
        }
    }

    private static void renderRings(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        if ((!MuhaModules.enabled("jump_circles") && !MuhaModules.enabled("kill_effect")) || RINGS.isEmpty()) return;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;
        Vec3 camera = client.gameRenderer.getMainCamera().position();
        PoseStack matrices = context.matrices();
        VertexConsumer lines = context.consumers().getBuffer(
                net.minecraft.client.renderer.rendertype.RenderTypes.LINES);
        matrices.pushPose();
        PoseStack.Pose pose = matrices.last();
        lines.setLineWidth(2.0F);
        for (Ring ring : RINGS) {
            if ((ring.kill() && !MuhaModules.enabled("kill_effect"))
                    || (!ring.kill() && !MuhaModules.enabled("jump_circles"))) continue;
            float progress = ring.age() / (ring.kill() ? 28.0F : 36.0F);
            float radius = ring.kill() ? 0.22F + ring.age() * 0.025F : 0.16F + ring.age() * 0.022F;
            int alpha = Math.max(0, Math.min(255, (int)(255.0F * (1.0F - progress))));
            int color = (alpha << 24) | (MuhaModules.accentColor() & 0x00FFFFFF);
            double y = ring.position().y() + (ring.kill() ? ring.age() * 0.006D : 0.0D) - camera.y;
            double x = ring.position().x() - camera.x;
            double z = ring.position().z() - camera.z;
            int segments = 40;
            for (int i = 0; i < segments; i++) {
                double a1 = Math.PI * 2.0D * i / segments;
                double a2 = Math.PI * 2.0D * (i + 1) / segments;
                line(lines, pose, (float)(x + Math.cos(a1) * radius), (float)y,
                        (float)(z + Math.sin(a1) * radius),
                        (float)(x + Math.cos(a2) * radius), (float)y,
                        (float)(z + Math.sin(a2) * radius), color);
            }
        }
        matrices.popPose();
    }

    private static void line(VertexConsumer lines, PoseStack.Pose pose,
                             float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        lines.addVertex(pose, x1, y1, z1).setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F);
        lines.addVertex(pose, x2, y2, z2).setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
