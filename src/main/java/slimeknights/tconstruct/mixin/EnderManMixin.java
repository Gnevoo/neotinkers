package slimeknights.tconstruct.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.item.EnderMaskItem;

/** Implements masks other than the carved pumpkin */
@Mixin(EnderMan.class)
public abstract class EnderManMixin {
  @Inject(method = /*? if >=1.21.2 {*//*"isBeingStaredBy"*//*?} else {*/"isLookingAtMe"/*?}*/, at = @At("HEAD"), cancellable = true)
  private void tconstruct$enderMask(Player player, CallbackInfoReturnable<Boolean> cir) {
    ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
    if (helmet.getItem() instanceof EnderMaskItem mask && mask.isEnderMask(helmet)) {
      cir.setReturnValue(false);
    }
  }
}
