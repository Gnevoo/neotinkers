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
  @Inject(method = "computeResult", at = @At("HEAD"), cancellable = true)
  private void tconstruct$computeResult(ItemStack input, ItemStack additional, CallbackInfoReturnable<ItemStack> cir) {
    if (input.getItem() instanceof DurableToolItem || additional.getItem() instanceof DurableToolItem) {
      cir.setReturnValue(ItemStack.EMPTY);
    }
  }
}
