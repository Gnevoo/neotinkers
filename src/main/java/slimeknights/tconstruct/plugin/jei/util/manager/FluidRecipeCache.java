package slimeknights.tconstruct.plugin.jei.util.manager;

import slimeknights.tconstruct.library.recipe.display.FilteredFluidRecipe;
import slimeknights.mantle.fluid.FluidStack;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
import slimeknights.tconstruct.plugin.jei.util.JeiFluids;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Cache for searching for recipes from a list of {@link FilteredFluidRecipe}. */
public class FluidRecipeCache<T extends FilteredFluidRecipe> extends AbstractRecipeCache<T, IJeiFluidIngredient> {
  private final boolean output;
  public FluidRecipeCache(IIngredientHelper<IJeiFluidIngredient> helper, List<? extends T> recipes, boolean output) {
    super(helper, recipes);
    this.output = output;
  }

  @Override
  protected boolean matches(T recipe, Predicate<IJeiFluidIngredient> predicate) {
    return recipe.matchesFluid(fluid -> predicate.test(JeiFluids.of(fluid)), this.output);
  }

  @Override
  public List<T> filterRecipes(IJeiFluidIngredient focus) {
    List<T> recipes = matchingRecipes(focus);
    if (recipes.isEmpty()) {
      return List.of();
    }
    FluidStack focusStack = JeiFluids.toStack(focus);
    List<T> filtered = new ArrayList<>(recipes.size());
    for (T recipe : recipes) {
      if (recipe.isVisibleFromFluid(focusStack, output)) {
        filtered.add(recipe);
      }
    }
    return filtered;
  }
}
