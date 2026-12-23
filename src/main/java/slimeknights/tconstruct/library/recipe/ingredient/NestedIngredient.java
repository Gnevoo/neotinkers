package slimeknights.tconstruct.library.recipe.ingredient;

import java.util.List;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nullable;

/** Ingredient that contains another ingredient nested inside */
public abstract class NestedIngredient implements CustomIngredient {
  protected final Ingredient nested;

  protected NestedIngredient(Ingredient nested) {
    this.nested = nested;
  }


  /* Defer to nested */

  @Override
  public boolean test(@Nullable ItemStack stack) {
    return nested.test(stack);
  }

  @Override
  public List<ItemStack> getMatchingStacks() {
    return List.of(nested.getItems());
  }

  @Override
  public boolean requiresTesting() {
    return nested.requiresTesting();
  }
}
