package net.muha.client.mixin;

import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_1921;
import net.minecraft.class_12249;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.muha.client.MuhaModules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws a lightweight colored cone above each visible player. */
@Mixin(targets = "net.minecraft.class_1007", remap = false)
public abstract class ChinaHatMixin {
    private static final class_1921 MUHA_HAT_LAYER =
        class_12249.method_76000(class_2960.method_60655("minecraft", "textures/block/white_concrete.png"));

    @Inject(
        method = "method_4213(Lnet/minecraft/class_10055;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V",
        at = @At("HEAD"),
        remap = false
    )
    private void muha$renderChinaHat(class_10055 state, class_4587 matrices,
                                     class_11659 queue, net.minecraft.class_12075 cameraState,
                                     CallbackInfo ci) {
        if (!MuhaModules.chinaHatActive() || state.field_53330 <= 0.0F) return;

        matrices.method_22903();
        matrices.method_22904(0.0, state.field_53330 - 0.12, 0.0);
        queue.method_73483(matrices, MUHA_HAT_LAYER, (entry, vertices) -> {
            final int segments = 24;
            final float radius = 0.34F;
            final float tipY = 0.42F;
            final int red = (MuhaModules.accentColor() >> 16) & 255;
            final int green = (MuhaModules.accentColor() >> 8) & 255;
            final int blue = MuhaModules.accentColor() & 255;
            for (int i = 0; i < segments; i++) {
                double a0 = (Math.PI * 2.0 * i) / segments;
                double a1 = (Math.PI * 2.0 * (i + 1)) / segments;
                float x0 = (float) Math.cos(a0) * radius;
                float z0 = (float) Math.sin(a0) * radius;
                float x1 = (float) Math.cos(a1) * radius;
                float z1 = (float) Math.sin(a1) * radius;
                muha$vertex(vertices, entry, 0.0F, tipY, 0.0F, red, green, blue);
                muha$vertex(vertices, entry, x0, 0.0F, z0, red, green, blue);
                muha$vertex(vertices, entry, x1, 0.0F, z1, red, green, blue);
            }
        });
        matrices.method_22909();
    }

    private static void muha$vertex(class_4588 out, class_4587.class_4665 matrix,
                                    float x, float y, float z, int r, int g, int b) {
        out.method_56824(matrix, x, y, z)
            .method_1336(r, g, b, 190)
            .method_22913(0.5F, 0.5F)
            .method_60796(0, 10)
            .method_60803(15728880)
            .method_60831(matrix, 0.0F, 1.0F, 0.0F);
    }
}
