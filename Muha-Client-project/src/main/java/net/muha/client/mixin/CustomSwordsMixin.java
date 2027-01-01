package net.muha.client.mixin;

import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_1829;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_11659;
import net.muha.client.MuhaModules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cosmetic scale adjustment for first-person sword rendering only. */
@Mixin(targets = "net.minecraft.class_759", remap = false)
public abstract class CustomSwordsMixin {
    @Inject(method = "method_3228(Lnet/minecraft/class_742;FFLnet/minecraft/class_1268;FLnet/minecraft/class_1799;FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V", at = @At("HEAD"), remap = false)
    private void muha$pushSwordScale(class_742 player, float tickDelta, float pitch, class_1268 hand,
                                     float swingProgress, class_1799 item, float equipProgress,
                                     class_4587 matrices, class_11659 queue, int light, CallbackInfo ci) {
        if (MuhaModules.customSwordsActive() && item.method_7909() instanceof class_1829) {
            matrices.method_22903();
            matrices.method_22905(1.12F, 1.12F, 1.12F);
        }
    }

    @Inject(method = "method_3228(Lnet/minecraft/class_742;FFLnet/minecraft/class_1268;FLnet/minecraft/class_1799;FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V", at = @At("RETURN"), remap = false)
    private void muha$popSwordScale(class_742 player, float tickDelta, float pitch, class_1268 hand,
                                    float swingProgress, class_1799 item, float equipProgress,
                                    class_4587 matrices, class_11659 queue, int light, CallbackInfo ci) {
        if (MuhaModules.customSwordsActive() && item.method_7909() instanceof class_1829) matrices.method_22909();
    }
}