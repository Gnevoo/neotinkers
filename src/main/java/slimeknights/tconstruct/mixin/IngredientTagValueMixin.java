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
@Mixin(/*? if >=1.21.2 {*//*net.minecraft.world.item.crafting.Ingredient.class*//*?} else {*/targets = "net.minecraft.world.item.crafting.Ingredient$TagValue"/*?}*/)
public abstract class IngredientTagValueMixin {
  //? if >=1.21.2 {
  /*/^* The items are not listed before sending the ingredient since Minecraft 1.21.2, so just the empty slots are left ^/
  @Inject(method = "test(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
  private void tconstruct$skipEmptyStacks(ItemStack stack, CallbackInfoReturnable<Boolean> callback) {
    if (stack.isEmpty()) {
      callback.setReturnValue(false);
    }
  }
  *///?} else {
  @Inject(method = "getItems", at = @At("RETURN"))
  private void tconstruct$skipEmptyStacks(CallbackInfoReturnable<Collection<ItemStack>> callback) {
    callback.getReturnValue().removeIf(ItemStack::isEmpty);
  }
  //?}
}
