package slimeknights.tconstruct.mixin.client;

import slimeknights.tconstruct.tools.client.ModifierClientEvents;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.client.item.ToolHandTransform;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableLauncherItem;

/** Animates our tools in first person following their use action and draw speed */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
  @Shadow
  public abstract void renderItem(LivingEntity entity, ItemStack stack, ItemDisplayContext display, /*? if <1.21.5 {*/boolean leftHand, /*?}*/PoseStack poseStack, /*? if >=1.21.9 {*//*net.minecraft.client.renderer.SubmitNodeCollector*//*?} else {*/MultiBufferSource/*?}*/ buffer, int light);

  @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
  private void tconstruct$renderTool(AbstractClientPlayer player, float partialTicks, float pitch, InteractionHand hand, float swingProgress, ItemStack stack, float equipProgress, PoseStack poseStack, /*? if >=1.21.9 {*//*net.minecraft.client.renderer.SubmitNodeCollector*//*?} else {*/MultiBufferSource/*?}*/ buffer, int light, CallbackInfo ci) {
    if (ModifierClientEvents.renderHand(player, hand, stack, poseStack, buffer, light, equipProgress, swingProgress)) {
      ci.cancel();
      return;
    }
    if (player instanceof LocalPlayer localPlayer && !player.isScoping() && (stack.getItem() instanceof ModifiableItem || stack.getItem() instanceof ModifiableLauncherItem)) {
      HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
      boolean right = arm == HumanoidArm.RIGHT;
      poseStack.pushPose();
      ToolHandTransform.apply(poseStack, localPlayer, hand, arm, stack, partialTicks, equipProgress, swingProgress);
      renderItem(player, stack, right ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, /*? if <1.21.5 {*/!right, /*?}*/poseStack, buffer, light);
      poseStack.popPose();
      ci.cancel();
    }
  }
}
