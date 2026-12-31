package slimeknights.tconstruct.mixin;

//? if (<1.18.2) || (>=1.19 <1.19.3) {
/*import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.compat.OldFabricItem;

// Leaves what our items say in the crafting table
@Mixin(Recipe.class)
public interface RecipeRemainderMixin<C extends Container> {
  @Inject(method = "getRemainingItems", at = @At("RETURN"))
  private void tconstruct$addRemainders(C container, CallbackInfoReturnable<NonNullList<ItemStack>> cir) {
    NonNullList<ItemStack> items = cir.getReturnValue();
    for (int i = 0; i < items.size(); i++) {
      ItemStack stack = container.getItem(i);
      if (stack.getItem() instanceof OldFabricItem item) {
        items.set(i, item.getRecipeRemainder(stack));
      }
    }
  }
}
*///?}
