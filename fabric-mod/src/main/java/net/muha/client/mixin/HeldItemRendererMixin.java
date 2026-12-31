package net.muha.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void muha$beginItemAnimation(AbstractClientPlayer player, float tickProgress, float pitch,
                                         InteractionHand hand, float swingProgress, ItemStack item,
                                         float equipProgress, PoseStack matrices, CallbackInfo ci) {
        if (!net.muha.client.MuhaModules.enabled("animations")) return;
        matrices.pushPose();
        float time = (System.nanoTime() % 10000000000L) / 1000000000.0F;
        matrices.translate(0.0D, Math.sin(time * 2.4F) * 0.004D, 0.0D);
        matrices.mulPose(new org.joml.Quaternionf().rotationY((float)Math.sin(time * 1.3F) * 0.018F));
    }

    @Inject(method = "renderArmWithItem", at = @At("TAIL"))
    private void muha$endItemAnimation(AbstractClientPlayer player, float tickProgress, float pitch,
                                       InteractionHand hand, float swingProgress, ItemStack item,
                                       float equipProgress, PoseStack matrices, CallbackInfo ci) {
        if (net.muha.client.MuhaModules.enabled("animations")) matrices.popPose();
    }
}
