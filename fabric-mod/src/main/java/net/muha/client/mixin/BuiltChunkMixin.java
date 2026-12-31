package net.muha.client.mixin;

import net.minecraft.client.renderer.chunk.ChunkBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChunkBuilder.BuiltChunk.class)
public abstract class BuiltChunkMixin {
    @ModifyVariable(method = "setFadeDuration(J)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private long muha$extendChunkFade(long duration) {
        if (!net.muha.client.MuhaModules.enabled("chunk_animator")) return duration;
        return Math.max(duration, 850L);
    }
}
