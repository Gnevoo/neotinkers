package slimeknights.tconstruct.mixin.client;

import slimeknights.tconstruct.tools.client.ModifierClientEvents;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
//? if <26.3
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
@Mixin(/*? if >=26.3 {*//*net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer*//*?} else {*/ItemInHandRenderer/*?}*/.class)
public abstract class ItemInHandRendererMixin {
  //? if >=26.3 {
  /*@Shadow
  protected abstract void /^? if >=26.4 {^//^submitPlayerArm^//^?} else {^/renderPlayerArm/^?}^/(PoseStack poseStack, net.minecraft.client.renderer.SubmitNodeCollector collector, int light, float equipProgress, float swingProgress, /^? if >=26.4 {^//^InteractionHand hand, ^//^?}^/HumanoidArm arm, net.minecraft.client.renderer.state.level.PlayerRenderState state);

  @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
  private void tconstruct$renderTool(net.minecraft.client.renderer.state.level.PlayerRenderState playerState, net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState handsState, float partialTicks, float pitch, InteractionHand hand, float swingProgress, ItemStack stack, float equipProgress, PoseStack poseStack, net.minecraft.client.renderer.SubmitNodeCollector buffer, int light, CallbackInfo ci) {
    LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
    if (player == null) {
      return;
    }
    if (ModifierClientEvents.renderHand(player, hand, stack, poseStack, arm -> /^? if >=26.4 {^//^submitPlayerArm^//^?} else {^/renderPlayerArm/^?}^/(poseStack, buffer, light, equipProgress, swingProgress, /^? if >=26.4 {^//^hand, ^//^?}^/arm, playerState))) {
      ci.cancel();
      return;
    }
    if (!player.isScoping() && (stack.getItem() instanceof ModifiableItem || stack.getItem() instanceof ModifiableLauncherItem)) {
      HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
      poseStack.pushPose();
      ToolHandTransform.apply(poseStack, player, hand, arm, stack, partialTicks, equipProgress, swingProgress);
      net.minecraft.client.renderer.item.ItemStackRenderState state = new net.minecraft.client.renderer.item.ItemStackRenderState();
      net.minecraft.client.Minecraft.getInstance().getItemModelResolver().updateForLiving(state, stack, arm == HumanoidArm.RIGHT ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, player);
      state.submit(poseStack, buffer, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
      poseStack.popPose();
      ci.cancel();
    }
  }
  *///?} else {
  @Shadow
  public abstract void renderItem(LivingEntity entity, ItemStack stack, ItemDisplayContext display, /*? if <1.21.5 {*/boolean leftHand, /*?}*/PoseStack poseStack, /*? if >=1.21.9 {*//*net.minecraft.client.renderer.SubmitNodeCollector*//*?} else {*/MultiBufferSource/*?}*/ buffer, int light);

  @Inject(method = /*? if >=26.2 {*//*"submitArmWithItem"*//*?} else {*/"renderArmWithItem"/*?}*/, at = @At("HEAD"), cancellable = true)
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
  //?}
}
