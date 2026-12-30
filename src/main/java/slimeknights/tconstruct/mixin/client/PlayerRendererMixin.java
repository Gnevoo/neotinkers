package slimeknights.tconstruct.mixin.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
//? if >=1.21.9 {
/*import net.minecraft.client.renderer.entity.player.AvatarRenderer;
*///?} else {
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
//?}
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableCrossbowItem;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** Holds our charged crossbows as the vanilla one */
@Mixin(/*? if >=1.21.9 {*//*AvatarRenderer*//*?} else {*/PlayerRenderer/*?}*/.class)
public abstract class PlayerRendererMixin {
  //? if >=1.21.9 {
  /*@Inject(method = "getArmPose(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;", at = @At("RETURN"), cancellable = true)
  private static void tconstruct$crossbowPose(net.minecraft.world.entity.Avatar player, ItemStack stack, InteractionHand hand, CallbackInfoReturnable<HumanoidModel.ArmPose> cir) {
    // must have ammo in persistent data
    if (cir.getReturnValue() == HumanoidModel.ArmPose.ITEM && !player.swinging && stack.getItem() instanceof ModifiableCrossbowItem
        && ToolStack.from(stack).getPersistentData().contains(ModifiableCrossbowItem.KEY_CROSSBOW_AMMO, Tag.TAG_COMPOUND)) {
      cir.setReturnValue(HumanoidModel.ArmPose.CROSSBOW_HOLD);
    }
  }
  *///?} elif >=1.21.4 {
  /*@Inject(method = "getArmPose(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/client/model/HumanoidModel$ArmPose;", at = @At("RETURN"), cancellable = true)
  private static void tconstruct$crossbowPose(net.minecraft.world.entity.player.Player player, ItemStack stack, InteractionHand hand, CallbackInfoReturnable<HumanoidModel.ArmPose> cir) {
    // must have ammo in persistent data
    if (cir.getReturnValue() == HumanoidModel.ArmPose.ITEM && !player.swinging && stack.getItem() instanceof ModifiableCrossbowItem
        && ToolStack.from(stack).getPersistentData().contains(ModifiableCrossbowItem.KEY_CROSSBOW_AMMO, Tag.TAG_COMPOUND)) {
      cir.setReturnValue(HumanoidModel.ArmPose.CROSSBOW_HOLD);
    }
  }
  *///?} elif >=1.21.2 {
  /*@Inject(method = "extractHandState", at = @At("RETURN"))
  private void tconstruct$crossbowPose(AbstractClientPlayer player, net.minecraft.client.renderer.entity.state.PlayerRenderState.HandState state, InteractionHand hand, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
    ItemStack stack = player.getItemInHand(hand);
    // must have ammo in persistent data
    if (stack.getItem() instanceof ModifiableCrossbowItem && ToolStack.from(stack).getPersistentData().contains(ModifiableCrossbowItem.KEY_CROSSBOW_AMMO, Tag.TAG_COMPOUND)) {
      state.holdsChargedCrossbow = true;
    }
  }
  *///?} else {
  @Inject(method = "getArmPose", at = @At("RETURN"), cancellable = true)
  private static void tconstruct$crossbowPose(AbstractClientPlayer player, InteractionHand hand, CallbackInfoReturnable<HumanoidModel.ArmPose> cir) {
    if (cir.getReturnValue() == HumanoidModel.ArmPose.ITEM && !player.swinging) {
      ItemStack stack = player.getItemInHand(hand);
      // must have ammo in persistent data
      if (stack.getItem() instanceof ModifiableCrossbowItem && ToolStack.from(stack).getPersistentData().contains(ModifiableCrossbowItem.KEY_CROSSBOW_AMMO, Tag.TAG_COMPOUND)) {
        cir.setReturnValue(HumanoidModel.ArmPose.CROSSBOW_HOLD);
      }
    }
  }
  //?}
}
