package net.muha.client.mixin;

import net.minecraft.class_2338;
import net.muha.client.MuhaModules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Animates each rebuilt render section upward from below over a short interval. */
@Mixin(targets = "net.minecraft.class_846$class_851", remap = false)
public abstract class ChunkAnimatorMixin {
    @Unique private long muha$animationStartedAt;

    @Inject(method = "method_62973(J)V", at = @At("HEAD"), remap = false)
    private void muha$beginSectionAnimation(long sectionPos, CallbackInfo ci) {
        muha$animationStartedAt = System.nanoTime();
    }

    @Inject(
        method = "method_3670()Lnet/minecraft/class_2338;",
        at = @At("RETURN"),
        cancellable = true,
        remap = false
    )
    private void muha$animateSectionOrigin(CallbackInfoReturnable<class_2338> cir) {
        if (!MuhaModules.chunkAnimatorActive()) return;
        long now = System.nanoTime();
        if (muha$animationStartedAt == 0L) muha$animationStartedAt = now;
        long elapsed = now - muha$animationStartedAt;
        final long duration = 620_000_000L;
        if (elapsed < 0L || elapsed >= duration) return;

        double progress = (double) elapsed / (double) duration;
        double eased = 1.0 - progress * progress * (3.0 - 2.0 * progress);
        int verticalOffset = (int) Math.ceil(16.0 * eased);
        if (verticalOffset <= 0) return;

        class_2338 origin = cir.getReturnValue();
        cir.setReturnValue(new class_2338(
            origin.method_10263(),
            origin.method_10264() - verticalOffset,
            origin.method_10260()
        ));
    }
}
