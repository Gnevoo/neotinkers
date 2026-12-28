package slimeknights.tconstruct.plugin.jei.partbuilder;

import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.recipe.material.MaterialRecipe;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Allows getting a list of items for display for a given material
 */
public class MaterialItemList {
  /** Material recipes */
  private static final Map<MaterialId,List<ItemStack>> ITEM_LISTS = new HashMap<>();

  /**
   * @apiNote Called internally by the plugin, no need for addons to call.
   */
  @SuppressWarnings("unused")
  @Internal
  public static void setRecipes(List<MaterialRecipe> recipes) {
    ITEM_LISTS.clear();
  }
}
