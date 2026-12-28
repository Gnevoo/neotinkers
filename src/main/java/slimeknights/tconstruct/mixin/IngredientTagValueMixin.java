package slimeknights.tconstruct.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

/**
 * Item tags can hold minecraft:air when a mod adds a block without an item to an item tag. An ingredient with an empty stack
 * can't be sent to clients, so every recipe using that tag broke joining a world with "Empty ItemStack not allowed", and the
 * empty stack would also match empty slots. Tag ingredients leave those entries out.
 */
@Mixin(targets = "net.minecraft.world.item.crafting.Ingredient$TagValue")
public abstract class IngredientTagValueMixin {
  @Inject(method = "getItems", at = @At("RETURN"))
  private void tconstruct$skipEmptyStacks(CallbackInfoReturnable<Collection<ItemStack>> callback) {
    callback.getReturnValue().removeIf(ItemStack::isEmpty);
  }
}
