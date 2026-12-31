package slimeknights.tconstruct.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Collection;

/** Recipes of the server, which are read in another way in each version */
final class TestRecipes {
  private TestRecipes() {}

  static Collection<RecipeHolder<?>> all(GameTestHelper helper) {
    //? if >=1.21.2 {
    /*return helper.getLevel().getServer().getRecipeManager().getRecipes();
    *///?} elif >=1.20.2 {
    return helper.getLevel().getRecipeManager().getRecipes();
    //?} else {
    /*return helper.getLevel().getRecipeManager().getRecipes().stream().<RecipeHolder<?>>map(RecipeHolder::of).toList();
    *///?}
  }
}
