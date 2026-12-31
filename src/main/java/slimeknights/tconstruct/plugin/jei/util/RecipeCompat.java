package slimeknights.tconstruct.plugin.jei.util;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import slimeknights.mantle.client.SafeClientAccess;

import java.util.List;
import java.util.Objects;

/** Parts of the crafting recipes that JEI shows, the same in every version of Minecraft */
public final class RecipeCompat {
  private RecipeCompat() {}

  /** Gets the ingredient of each slot, empty where the recipe has none */
  public static List<Ingredient> getIngredients(CraftingRecipe recipe) {
    return /*? if >=1.21.2 {*//*slimeknights.mantle.recipe.helper.RecipeHelper.getIngredients(recipe)*//*?} else {*/recipe.getIngredients()/*?}*/;
  }

  /** Gets the result of a recipe that does not depend on the items used */
  public static ItemStack getResult(Recipe<?> recipe) {
    return /*? if >=1.21.2 {*//*slimeknights.mantle.recipe.helper.RecipeHelper.getResultItem(recipe, Objects.requireNonNull(SafeClientAccess.getRegistryAccess()))*//*?} else {*/recipe.getResultItem(Objects.requireNonNull(SafeClientAccess.getRegistryAccess()))/*?}*/;
  }

  /** Checks if the recipe fits in a grid of this size */
  public static boolean fits(CraftingRecipe recipe, int width, int height) {
    return /*? if >=1.21.2 {*//*slimeknights.mantle.recipe.helper.RecipeHelper.fits(recipe, width, height)*//*?} else {*/recipe.canCraftInDimensions(width, height)/*?}*/;
  }

  //? if >=1.21.2 {
  /*/^* Gets what JEI needs to know of the ingredients of a recipe ^/
  public static List<net.minecraft.world.item.crafting.display.SlotDisplay> getDisplays(CraftingRecipe recipe) {
    return getIngredients(recipe).stream().map(ingredient -> slimeknights.mantle.recipe.helper.IngredientHelper.isEmpty(ingredient) ? net.minecraft.world.item.crafting.display.SlotDisplay.Empty.INSTANCE : ingredient.display()).toList();
  }
  *///?}
}
