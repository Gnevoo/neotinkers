package slimeknights.tconstruct.plugin.viewer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.json.IntRange;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.recipe.modifiers.adding.IDisplayModifierRecipe;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Text for modifiers and their recipes in recipe viewers */
public final class ModifierDisplay {
  private ModifierDisplay() {}

  /** Tooltip for recipes which can be crafted with part of the inputs */
  public static final Component TEXT_INCREMENTAL = TConstruct.makeTranslation("jei", "modifiers.incremental");
  private static final String KEY_MIN = TConstruct.makeTranslationKey("jei", "modifiers.level.min");
  private static final String KEY_MAX = TConstruct.makeTranslationKey("jei", "modifiers.level.max");
  private static final String KEY_RANGE = TConstruct.makeTranslationKey("jei", "modifiers.level.range");
  private static final String KEY_EXACT = TConstruct.makeTranslationKey("jei", "modifiers.level.exact");

  /** Gets the recipe variant, or if it has none the required modifier level. Null if neither apply. */
  @Nullable
  public static Component getVariantText(IDisplayModifierRecipe recipe) {
    Component variant = recipe.getVariant();
    if (variant != null) {
      return variant;
    }
    IntRange level = recipe.getLevel();
    int min = level.min();
    int max = level.max();
    // min being 1 means we only have a max level, we check this first as Max Level is better than exact typically
    if (min == 1) {
      return max < ModifierEntry.VALID_LEVEL.max() ? Component.translatable(KEY_MAX, max) : null;
    }
    if (min == max) {
      return Component.translatable(KEY_EXACT, min);
    }
    if (max == ModifierEntry.VALID_LEVEL.max()) {
      return Component.translatable(KEY_MIN, min);
    }
    return Component.translatable(KEY_RANGE, min, max);
  }

  /** Tooltip for a modifier: its description, plus the ID with advanced tooltips */
  public static List<Component> getTooltip(ModifierEntry entry, boolean advanced) {
    List<Component> tooltip = new ArrayList<>(entry.getModifier().getDescriptionList(entry.getLevel()));
    if (advanced) {
      tooltip.add(Component.literal(entry.getId().toString()).withStyle(ChatFormatting.DARK_GRAY));
    }
    return tooltip;
  }
}
