package slimeknights.tconstruct.plugin.emi;

import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.TooltipFlag;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.recipe.modifiers.adding.IDisplayModifierRecipe;
import slimeknights.tconstruct.library.tools.SlotType.SlotCount;
import slimeknights.tconstruct.plugin.viewer.ModifierDisplay;
import slimeknights.tconstruct.plugin.viewer.SlotDisplay;

import javax.annotation.Nullable;
import java.util.List;

/**
 * EMI recipe for adding modifiers at the tinker station, same as {@link slimeknights.tconstruct.plugin.jei.modifiers.ModifierRecipeCategory}.
 */
public class ModifierEmiRecipe extends AbstractTinkerStationEmiRecipe<IDisplayModifierRecipe> {
  public ModifierEmiRecipe(ResourceLocation id, IDisplayModifierRecipe recipe) {
    super(TConstructEmiCategories.MODIFIERS, id, recipe, true);
    // the modifier is the result, the slot it takes an input, and slots it grants also results, as in JEI
    this.outputs.add(new ModifierEmiStack(recipe.getDisplayResult()));
    SlotCount slots = recipe.getSlots();
    if (slots != null) {
      this.inputs.add(new SlotEmiStack(slots));
    }
    for (SlotCount result : recipe.getResultSlots()) {
      this.outputs.add(new SlotEmiStack(result));
    }
  }

  @Override
  @Nullable
  protected Component getVariantText() {
    return ModifierDisplay.getVariantText(recipe);
  }

  @Override
  public void addWidgets(WidgetHolder widgets) {
    super.addWidgets(widgets);

    // modifier name across the top, a slot so hovering shows what it does and it can be looked up
    ModifierEntry result = recipe.getDisplayResult();
    widgets.add(TConstructEmiHelper.customSlot(List.of(new ModifierEmiStack(result)), 3, 3, 124, 10, (graphics, stack) -> {
      Font font = Minecraft.getInstance().font;
      Component name = stack.getEntry().getDisplayName();
      graphics.drawString(font, name, (124 - font.width(name)) / 2, 1, -1, true);
    }, stack -> ModifierDisplay.getTooltip(stack.getEntry(), Minecraft.getInstance().options.advancedItemTooltips))).recipeContext(this);

    // requirements and incremental info
    Component requirementsError = result.getHook(ModifierHooks.REQUIREMENTS).requirementsError(result);
    if (requirementsError != null) {
      widgets.addTexture(BACKGROUND_LOC, 66, 58, 16, 16, 128, 17);
      widgets.addTooltipText(List.of(requirementsError), 66, 58, 16, 16);
    }
    if (recipe.isIncremental()) {
      widgets.addTexture(BACKGROUND_LOC, 83, 59, 16, 16, 128, 33);
      widgets.addTooltipText(List.of(ModifierDisplay.TEXT_INCREMENTAL), 83, 59, 16, 16);
    }

    // slot cost as a slot that can be looked up, or slotless
    SlotCount slots = recipe.getSlots();
    TooltipFlag flag = Minecraft.getInstance().options.advancedItemTooltips ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL;
    if (slots != null) {
      widgets.add(TConstructEmiHelper.customSlot(List.of(new SlotEmiStack(slots)), 102, 58, 24, 16,
        (graphics, stack) -> SlotDisplay.renderCount(graphics, slots, 0, 0), stack -> SlotDisplay.getInputTooltip(slots, flag)));
    } else {
      widgets.addDrawable(102, 58, 24, 16, (graphics, mouseX, mouseY, delta) -> SlotDisplay.renderCount(graphics, null, 0, 0));
      widgets.addTooltipText(SlotDisplay.getInputTooltip(null, flag), 102, 58, 24, 16);
    }
  }
}
