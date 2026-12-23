package slimeknights.tconstruct.fluids.util;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Brewing stand recipe between items without a potion. The recipes of vanilla only change the potion of an item, or move the potion to another item.
 * @param input       Item in the bottle slots, must be one the slots accept
 * @param ingredient  Ingredient at the top
 * @param output      Result
 */
public record BottleBrewingRecipe(Item input, Ingredient ingredient, Item output) {
  private static final List<BottleBrewingRecipe> RECIPES = new ArrayList<>();

  /** Registers a new recipe, call during mod initialization */
  public static void register(ItemLike input, Ingredient ingredient, ItemLike output) {
    RECIPES.add(new BottleBrewingRecipe(input.asItem(), ingredient, output.asItem()));
  }

  /** Gets all registered recipes */
  public static List<BottleBrewingRecipe> getRecipes() {
    return Collections.unmodifiableList(RECIPES);
  }

  /** Checks if the stack is the ingredient of any recipe */
  public static boolean isAnyIngredient(ItemStack stack) {
    for (BottleBrewingRecipe recipe : RECIPES) {
      if (recipe.ingredient.test(stack)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Gets the result of brewing
   * @param input       Item in the bottle slot
   * @param ingredient  Item at the top
   * @return  Result, or empty if no recipe matches
   */
  public static ItemStack getResult(ItemStack input, ItemStack ingredient) {
    for (BottleBrewingRecipe recipe : RECIPES) {
      if (input.is(recipe.input) && recipe.ingredient.test(ingredient)) {
        return new ItemStack(recipe.output);
      }
    }
    return ItemStack.EMPTY;
  }
}
