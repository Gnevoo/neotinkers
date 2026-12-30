package slimeknights.tconstruct.mixin;

import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.item.DurableToolItem;

/** Our tools are only repaired in the tinker station */
@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin {
  //? if >=1.20.5 {
  @Inject(method = "computeResult", at = @At("HEAD"), cancellable = true)
  private void tconstruct$computeResult(ItemStack input, ItemStack additional, CallbackInfoReturnable<ItemStack> cir) {
    if (input.getItem() instanceof DurableToolItem || additional.getItem() instanceof DurableToolItem) {
      cir.setReturnValue(ItemStack.EMPTY);
    }
  }
  //?} else {
  /*@org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final
  private net.minecraft.world.Container resultSlots;
  @org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final
  net.minecraft.world.Container repairSlots;

  @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
  private void tconstruct$createResult(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
    if (repairSlots.getItem(0).getItem() instanceof DurableToolItem || repairSlots.getItem(1).getItem() instanceof DurableToolItem) {
      resultSlots.setItem(0, ItemStack.EMPTY);
      ((GrindstoneMenu) (Object) this).broadcastChanges();
      ci.cancel();
    }
  }
  *///?}
}
