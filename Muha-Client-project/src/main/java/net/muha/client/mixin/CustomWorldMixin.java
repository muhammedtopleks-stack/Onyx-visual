package net.muha.client.mixin;

import net.minecraft.class_243;
import net.muha.client.MuhaModules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * CustomWorld blends the sky with the selected accent.
 * TimeChanger applies a smooth local-clock sky tint; it does not alter server world time.
 */
@Mixin(targets = "net.minecraft.class_638", remap = false)
public abstract class CustomWorldMixin {
    @Inject(method = "method_23777(Lnet/minecraft/class_243;F)Lnet/minecraft/class_243;", at = @At("RETURN"), cancellable = true, remap = false)
    private void muha$tintSky(class_243 cameraPos, float tickDelta, CallbackInfoReturnable<class_243> cir) {
        boolean custom = MuhaModules.customWorldActive();
        boolean time = MuhaModules.timeChangerActive();
        if (!custom && !time) return;
        class_243 original = cir.getReturnValue();
        int color = time ? muha$clockTint() : MuhaModules.accentColor();
        double strength = time ? 0.34 : 0.45;
        double red = ((color >> 16) & 255) / 255.0;
        double green = ((color >> 8) & 255) / 255.0;
        double blue = (color & 255) / 255.0;
        cir.setReturnValue(new class_243(original.field_1352 * (1.0-strength) + red * strength,
                original.field_1351 * (1.0-strength) + green * strength,
                original.field_1350 * (1.0-strength) + blue * strength));
    }

    /** Smoothly follows the computer's local time: dawn, day, sunset, and night. */
    private static int muha$clockTint() {
        java.time.LocalTime now = java.time.LocalTime.now();
        double hour = now.getHour() + now.getMinute() / 60.0 + now.getSecond() / 3600.0;
        int[] colors = {0xFF536B9B, 0xFF8FC8FF, 0xFFFFA05A, 0xFF29345F, 0xFF536B9B};
        double[] stops = {0.0, 7.0, 12.0, 18.0, 24.0};
        int segment = 0;
        while (segment < stops.length - 2 && hour > stops[segment + 1]) segment++;
        double t = (hour - stops[segment]) / (stops[segment + 1] - stops[segment]);
        t = Math.max(0.0, Math.min(1.0, t));
        int a = colors[segment], b = colors[segment + 1];
        int r = (int)(((a >> 16) & 255) * (1.0-t) + ((b >> 16) & 255) * t);
        int g = (int)(((a >> 8) & 255) * (1.0-t) + ((b >> 8) & 255) * t);
        int bl = (int)((a & 255) * (1.0-t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }
}
