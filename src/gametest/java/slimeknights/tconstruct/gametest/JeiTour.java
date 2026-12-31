package slimeknights.tconstruct.gametest;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.TConstruct;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Lists our recipe categories in JEI for {@link VisualTour}. Only loaded if JEI is installed. */
public class JeiTour implements IModPlugin {
  private static IJeiRuntime runtime = null;

  @Override
  public ResourceLocation getPluginUid() {
    return ResourceLocation.fromNamespaceAndPath("tconstruct-gametest", "tour");
  }

  @Override
  public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
    runtime = jeiRuntime;
  }

  /** Gets the action opening each category, by name of the category */
  static Map<String,Runnable> categories() {
    Map<String,Runnable> categories = new LinkedHashMap<>();
    if (runtime != null) {
      IJeiRuntime runtime = JeiTour.runtime;
      runtime.getRecipeManager().createRecipeCategoryLookup().get().forEach(category -> {
        /*? if >=1.21.2 {*//*mezz.jei.api.recipe.types.IRecipeType*//*?} else {*/RecipeType/*?}*/<?> type = category.getRecipeType();
        if (type.getUid().getNamespace().equals(TConstruct.MOD_ID)) {
          categories.put(type.getUid().getPath(), () -> runtime.getRecipesGui().showTypes(List.of(type)));
        }
      });
    }
    return categories;
  }
}
