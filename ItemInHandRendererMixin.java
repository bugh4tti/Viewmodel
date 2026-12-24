package me.bughatti.viewmodel.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import me.bughatti.viewmodel.Profiles;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    // Envuelve todo el render de la mano: brazo e ítem se mueven juntos
    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void viewmodel$start(AbstractClientPlayer player, float partialTick, float pitch,
                                 InteractionHand hand, float swing, ItemStack stack, float equip,
                                 PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        boolean right = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
        float side = right ? 1 : -1;
        float[] v = Profiles.active().v;

        pose.pushPose();
        pose.translate(v[0] * side, v[1], v[2]);
        // Rotar y escalar alrededor de la mano, no de la cámara
        pose.translate(0.56f * side, -0.52f, -0.72f);
        pose.mulPose(Axis.XP.rotationDegrees(v[3]));
        pose.mulPose(Axis.YP.rotationDegrees(v[4] * side));
        pose.mulPose(Axis.ZP.rotationDegrees(v[5] * side));
        pose.scale(v[6], v[6], v[6]);
        pose.translate(-0.56f * side, 0.52f, 0.72f);
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void viewmodel$end(AbstractClientPlayer player, float partialTick, float pitch,
                               InteractionHand hand, float swing, ItemStack stack, float equip,
                               PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
