package net.muha.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.class_759", remap = false)
public abstract class HeldItemRendererMixin {
    @Inject(method = "method_3228", at = @At("HEAD"), remap = false)
    private void muha$beginItemAnimation(AbstractClientPlayer player, float tickProgress, float pitch,
                                         InteractionHand hand, float swingProgress, ItemStack item,
                                         float equipProgress, PoseStack matrices, CallbackInfo ci) {
        boolean animations = net.muha.client.MuhaModules.enabled("animations");
        boolean customHand = net.muha.client.MuhaModules.enabled("custom_hand");
        boolean customSword = net.muha.client.MuhaModules.enabled("custom_swords")
                && item.getItem() instanceof net.minecraft.world.item.SwordItem;
        if (!animations && !customHand && !customSword) return;
        matrices.pushPose();
        if (animations) {
            float time = (System.nanoTime() % 10000000000L) / 1000000000.0F;
            matrices.translate(0.0D, Math.sin(time * 2.4F) * 0.004D, 0.0D);
            matrices.mulPose(new org.joml.Quaternionf().rotationY((float)Math.sin(time * 1.3F) * 0.018F));
        }
        if (customHand) {
            matrices.translate(-0.018D, 0.018D, 0.0D);
            matrices.mulPose(new org.joml.Quaternionf().rotationX(-0.055F));
        }
        if (customSword) {
            matrices.translate(0.0D, -0.035D, 0.025D);
            matrices.mulPose(new org.joml.Quaternionf().rotationZ(0.10F));
            matrices.mulPose(new org.joml.Quaternionf().rotationX(-0.075F));
        }
    }

    @Inject(method = "method_3228", at = @At("TAIL"), remap = false)
    private void muha$endItemAnimation(AbstractClientPlayer player, float tickProgress, float pitch,
                                       InteractionHand hand, float swingProgress, ItemStack item,
                                       float equipProgress, PoseStack matrices, CallbackInfo ci) {
        boolean active = net.muha.client.MuhaModules.enabled("animations")
                || net.muha.client.MuhaModules.enabled("custom_hand")
                || (net.muha.client.MuhaModules.enabled("custom_swords")
                    && item.getItem() instanceof net.minecraft.world.item.SwordItem);
        if (active) matrices.popPose();
    }
}
