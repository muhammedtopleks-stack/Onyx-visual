package net.muha.client.mixin;

import net.minecraft.class_243;
import net.minecraft.class_638;
import net.muha.client.MuhaModules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Blends the sky toward the selected accent while leaving weather and world logic untouched. */
@Mixin(targets = "net.minecraft.class_638", remap = false)
public abstract class CustomWorldMixin {
    @Inject(method = "method_23777(Lnet/minecraft/class_243;F)Lnet/minecraft/class_243;", at = @At("RETURN"), cancellable = true, remap = false)
    private void muha$tintSky(class_243 cameraPos, float tickDelta, CallbackInfoReturnable<class_243> cir) {
        if (!MuhaModules.customWorldActive() && !MuhaModules.timeChangerActive()) return;
        class_243 original = cir.getReturnValue();
        int color = MuhaModules.timeChangerActive() ? 0xFFFFA05A : MuhaModules.accentColor();
        double red = ((color >> 16) & 255) / 255.0;
        double green = ((color >> 8) & 255) / 255.0;
        double blue = (color & 255) / 255.0;
        cir.setReturnValue(new class_243(original.field_1352 * 0.55 + red * 0.45,
                original.field_1351 * 0.55 + green * 0.45,
                original.field_1350 * 0.55 + blue * 0.45));
    }
}