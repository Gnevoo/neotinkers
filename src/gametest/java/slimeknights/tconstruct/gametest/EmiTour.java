package slimeknights.tconstruct.gametest;

import dev.emi.emi.api.EmiApi;
import slimeknights.tconstruct.TConstruct;

import java.util.LinkedHashMap;
import java.util.Map;

/** Lists our recipe categories in EMI for {@link VisualTour}. Only loaded if EMI is installed. */
class EmiTour {
  private EmiTour() {}

  /** Gets the action opening each category, by name of the category */
  static Map<String,Runnable> categories() {
    Map<String,Runnable> categories = new LinkedHashMap<>();
    EmiApi.getRecipeManager().getCategories().forEach(category -> {
      if (category.getId().getNamespace().equals(TConstruct.MOD_ID)) {
        categories.put(category.getId().getPath(), () -> EmiApi.displayRecipeCategory(category));
      }
    });
    return categories;
  }
}
