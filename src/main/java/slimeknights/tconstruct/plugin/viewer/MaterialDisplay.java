package slimeknights.tconstruct.plugin.viewer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.util.RegistryHelper;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Text and display items for the material recipes in recipe viewers */
public final class MaterialDisplay {
  private MaterialDisplay() {}

  /** Tooltip for materials marked craftable */
  public static final Component CRAFTABLE = TConstruct.makeTranslation("jei", "materials.craftable");
  /** Tooltip for materials marked uncraftable */
  public static final Component UNCRAFTABLE = TConstruct.makeTranslation("jei", "materials.uncraftable");
  /** Tooltip for the leftover item stack */
  public static final Component LEFTOVER = TConstruct.makeTranslation("jei", "materials.leftover").withStyle(ChatFormatting.GRAY);
  /** Tooltip for the composite material icon */
  public static final Component COMPOSITE = TConstruct.makeTranslation("jei", "materials.composite").withStyle(ChatFormatting.GRAY);
  /** Key for the item value */
  public static final String KEY_VALUE = TConstruct.makeTranslationKey("jei", "materials.value");
  /** Tooltip for the item value */
  public static final Component VALUE_TOOLTIP = TConstruct.makeTranslation("jei", "materials.value.tooltip");
  /** Key for the fluid value */
  public static final String KEY_AMOUNT = TConstruct.makeTranslationKey("jei", "materials.amount");
  /** Tooltip for the fluid value */
  public static final Component AMOUNT_TOOLTIP = TConstruct.makeTranslation("jei", "materials.amount.tooltip");

  /** Cache of display tools for each material. Concurrent as EMI loads recipes in its own thread. */
  private static final Map<MaterialVariant,List<ItemStack>> TOOLS = new ConcurrentHashMap<>();
  /** Cache of display parts for each material */
  private static final Map<MaterialVariantId,List<ItemStack>> PARTS = new ConcurrentHashMap<>();

  /** Gets all tools made of just this material */
  public static List<ItemStack> getTools(MaterialVariant material) {
    return TOOLS.computeIfAbsent(material, mat -> RegistryHelper.getTagValueStream(BuiltInRegistries.ITEM, TinkerTags.Items.MULTIPART_TOOL)
      .filter(item -> item instanceof IModifiable)
      .map(item -> ToolBuildHandler.createSingleMaterial((IModifiable) item, mat))
      .filter(stack -> !stack.isEmpty())
      .toList());
  }

  /** Gets all parts that can be made of this material */
  public static List<ItemStack> getParts(MaterialVariantId material) {
    return PARTS.computeIfAbsent(material, mat -> RegistryHelper.getTagValueStream(BuiltInRegistries.ITEM, TinkerTags.Items.TOOL_PARTS)
      .filter(item -> item instanceof IMaterialItem part && part.canUseMaterial(mat.getId()))
      .map(item -> ((IMaterialItem) item).withMaterialForDisplay(mat))
      .toList());
  }

  /** Clears the display items, called when the recipe viewer reloads */
  public static void clearCache() {
    TOOLS.clear();
    PARTS.clear();
  }
}
