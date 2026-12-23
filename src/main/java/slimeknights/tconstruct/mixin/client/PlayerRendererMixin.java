package slimeknights.tconstruct.mixin.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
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
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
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
}
