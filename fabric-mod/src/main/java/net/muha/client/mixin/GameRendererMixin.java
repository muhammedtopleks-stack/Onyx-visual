package net.muha.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void muha$applyAspectRatio(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (!net.muha.client.MuhaModules.enabled("aspect_ratio")) return;
        Minecraft client = Minecraft.getInstance();
        if (client.getWindow() == null || client.getWindow().getHeight() <= 0) return;
        float currentAspect = (float) client.getWindow().getWidth() / (float) client.getWindow().getHeight();
        float targetAspect = 16.0F / 9.0F;
        Matrix4f projection = new Matrix4f(cir.getReturnValue());
        projection.m00(projection.m00() * currentAspect / targetAspect);
        cir.setReturnValue(projection);
    }
}
