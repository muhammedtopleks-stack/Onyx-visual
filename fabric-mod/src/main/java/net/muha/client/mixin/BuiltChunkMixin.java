package net.muha.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "net.minecraft.class_846$class_851", remap = false)
public abstract class BuiltChunkMixin {
    @ModifyVariable(method = "method_76548(J)V", at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false)
    private long muha$extendChunkFade(long duration) {
        if (!net.muha.client.MuhaModules.enabled("chunk_animator")) return duration;
        return Math.max(duration, 850L);
    }
}
