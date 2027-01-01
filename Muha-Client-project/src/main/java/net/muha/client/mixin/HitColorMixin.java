package net.muha.client.mixin;

import net.minecraft.class_10042;
import net.muha.client.MuhaModules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Replaces the vanilla red hurt overlay with the chosen accent tint. */
@Mixin(targets = "net.minecraft.class_922", remap = false)
public abstract class HitColorMixin {
    @Inject(method = "method_62484(Lnet/minecraft/class_10042;)I", at = @At("RETURN"), cancellable = true, remap = false)
    private void muha$changeHurtTint(class_10042 state, CallbackInfoReturnable<Integer> cir) {
        if (MuhaModules.hitColorActive() && state.field_53460) cir.setReturnValue(MuhaModules.accentColor());
    }
}