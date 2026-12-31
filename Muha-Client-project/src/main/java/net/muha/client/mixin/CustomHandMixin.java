package net.muha.client.mixin;

import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_11659;
import net.muha.client.MuhaModules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies a reversible first-person hand/item scale while preserving the vanilla render path. */
@Mixin(targets = "net.minecraft.class_759", remap = false)
public abstract class CustomHandMixin {
    @Inject(
        method = "method_3228(Lnet/minecraft/class_742;FFLnet/minecraft/class_1268;FLnet/minecraft/class_1799;FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V",
        at = @At("HEAD"),
        remap = false
    )
    private void muha$pushHandScale(class_742 player, float tickDelta, float pitch,
                                    class_1268 hand, float swingProgress, class_1799 item,
                                    float equipProgress, class_4587 matrices,
                                    class_11659 queue, int light, CallbackInfo ci) {
        if (!MuhaModules.customHandActive()) return;
        matrices.method_22903();
        matrices.method_22907(0.88F, 0.88F, 0.88F);
    }

    @Inject(
        method = "method_3228(Lnet/minecraft/class_742;FFLnet/minecraft/class_1268;FLnet/minecraft/class_1799;FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V",
        at = @At("RETURN"),
        remap = false
    )
    private void muha$popHandScale(class_742 player, float tickDelta, float pitch,
                                   class_1268 hand, float swingProgress, class_1799 item,
                                   float equipProgress, class_4587 matrices,
                                   class_11659 queue, int light, CallbackInfo ci) {
        if (MuhaModules.customHandActive()) matrices.method_22909();
    }
}
