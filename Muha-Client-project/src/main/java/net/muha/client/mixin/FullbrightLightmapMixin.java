package net.muha.client.mixin;

import net.muha.client.MuhaModules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Raises calculated lightmap brightness while Fullbright is enabled. */
@Mixin(targets = "net.minecraft.class_765")
public abstract class FullbrightLightmapMixin {
    @Inject(method = "method_62226(FI)F", at = @At("RETURN"), cancellable = true)
    private static void muha$fullbright(float ambientLight, int lightLevel, CallbackInfoReturnable<Float> cir) {
        if (!MuhaModules.fullbrightActive()) return;
        float original = cir.getReturnValueF();
        float strength = MuhaModules.fullbrightLevel() / 100.0F;
        cir.setReturnValue(original + (1.0F - original) * strength);
    }
}