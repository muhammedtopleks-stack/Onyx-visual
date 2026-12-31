package net.muha.client.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_742;
import net.muha.client.MuhaFriends;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Cancels the local player's attack action when the target is on the local friend list. */
@Mixin(targets = "net.minecraft.class_636", remap = false)
public abstract class FriendAttackGuardMixin {
    @Inject(method = "method_2918", at = @At("HEAD"), cancellable = true, remap = false)
    private void muha$protectFriends(class_1657 player, class_1297 target, CallbackInfo ci) {
        if (target instanceof class_742 && MuhaFriends.isFriend(target.method_5667())) {
            ci.cancel();
        }
    }
}
