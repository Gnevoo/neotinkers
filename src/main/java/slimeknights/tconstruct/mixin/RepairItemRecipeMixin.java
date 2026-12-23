package slimeknights.tconstruct.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.item.DurableToolItem;

/** Our tools are only repaired in the tinker station */
@Mixin(RepairItemRecipe.class)
public abstract class RepairItemRecipeMixin {
  @Inject(method = "canCombine", at = @At("HEAD"), cancellable = true)
  private static void tconstruct$canCombine(ItemStack first, ItemStack second, CallbackInfoReturnable<Boolean> cir) {
    if (first.getItem() instanceof DurableToolItem) {
      cir.setReturnValue(false);
    }
  }
}
