package net.muha.client.mixin;

import net.muha.client.MuhaModules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "net.minecraft.class_761", remap = false)
public abstract class BlockOverlayMixin {
    @ModifyVariable(method = "method_22712(Lnet/minecraft/class_4587;Lnet/minecraft/class_4588;DDDLnet/minecraft/class_12074;IF)V", at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false)
    private int muha$blockOverlayColor(int original) {
        return MuhaModules.blockOverlayActive() ? 0xFF9B5CFF : original;
    }
}
