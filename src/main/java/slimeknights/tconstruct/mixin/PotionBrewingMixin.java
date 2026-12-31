//? if <26.3 {
package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.fluids.util.BottleBrewingRecipe;

/** Adds {@link BottleBrewingRecipe} to the brewing stand */
@Mixin(PotionBrewing.class)
public class PotionBrewingMixin {
  @ModifyReturnValue(method = "isIngredient", at = @At("RETURN"))
  private /*? if <1.20.5 {*//*static *//*?}*/boolean tconstruct$isIngredient(boolean original, ItemStack stack) {
    return original || BottleBrewingRecipe.isAnyIngredient(stack);
  }

  @ModifyReturnValue(method = "hasMix", at = @At("RETURN"))
  private /*? if <1.20.5 {*//*static *//*?}*/boolean tconstruct$hasMix(boolean original, ItemStack input, ItemStack ingredient) {
    return original || !BottleBrewingRecipe.getResult(input, ingredient).isEmpty();
  }

  @Inject(method = "mix", at = @At("HEAD"), cancellable = true)
  private /*? if <1.20.5 {*//*static *//*?}*/void tconstruct$mix(ItemStack ingredient, ItemStack input, CallbackInfoReturnable<ItemStack> cir) {
    ItemStack result = BottleBrewingRecipe.getResult(input, ingredient);
    if (!result.isEmpty()) {
      cir.setReturnValue(result);
    }
  }
}
//?}
