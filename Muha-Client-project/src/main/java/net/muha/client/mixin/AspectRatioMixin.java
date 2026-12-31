package net.muha.client.mixin;

import net.muha.client.MuhaModules;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.class_757", remap = false)
public abstract class AspectRatioMixin {
    @Inject(method = "method_22973(F)Lorg/joml/Matrix4f;", at = @At("RETURN"), cancellable = true, remap = false)
    private void muha$aspectRatio(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (!MuhaModules.aspectRatioActive()) return;
        Matrix4f projection = cir.getReturnValue();
        if (projection != null) projection.scale(0.75F, 1.0F, 1.0F);
    }
}
