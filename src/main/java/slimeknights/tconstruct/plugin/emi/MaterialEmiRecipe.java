package slimeknights.tconstruct.plugin.emi;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.recipe.material.IDisplayMaterialRecipe;
import slimeknights.tconstruct.plugin.viewer.MaterialDisplay;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * EMI recipe for the materials category, same as {@link slimeknights.tconstruct.plugin.jei.material.MaterialCategory}:
 * how to get a material (items, fluid, or composite from another material) with its parts and tools.
 */
public class MaterialEmiRecipe extends BasicEmiRecipe {
  private final IDisplayMaterialRecipe recipe;
  private final List<ItemStack> items;
  private final List<FluidStack> fluids;

  public MaterialEmiRecipe(ResourceLocation id, IDisplayMaterialRecipe recipe) {
    super(TConstructEmiCategories.MATERIALS, id, 132, 36);
    this.recipe = recipe;
    this.items = recipe.getDisplayItems();
    this.fluids = recipe.getFluids();
    if (!items.isEmpty()) {
      this.inputs.add(TConstructEmiHelper.itemIngredient(items));
      ItemStack leftover = recipe.getLeftover();
      if (!leftover.isEmpty()) {
        this.outputs.add(EmiStack.of(leftover));
      }
    }
    if (!fluids.isEmpty()) {
      this.inputs.add(TConstructEmiHelper.fluidIngredient(fluids));
    }
    MaterialVariant input = recipe.getInput();
    if (input != null) {
      this.inputs.add(new MaterialEmiStack(input));
    }
    // the material itself, like the JEI material ingredient
    this.outputs.add(new MaterialEmiStack(recipe.getMaterial()));
  }

  @Override
  public void addWidgets(WidgetHolder widgets) {
    Font font = Minecraft.getInstance().font;
    int fluidHeight = 32;
    if (!items.isEmpty()) {
      fluidHeight = 15;
      if (fluids.isEmpty()) {
        widgets.add(TConstructEmiHelper.slot(items, 1, 8));
      } else {
        widgets.addTexture(AbstractMeltingEmiRecipe.BACKGROUND_LOC, 1, 16, 18, 20, 164, 0);
        widgets.add(TConstructEmiHelper.slot(items, 1, 18)).drawBack(false);
      }
      ItemStack leftover = recipe.getLeftover();
      if (!leftover.isEmpty()) {
        widgets.addSlot(EmiStack.of(leftover), 38, 19).drawBack(false).appendTooltip(MaterialDisplay.LEFTOVER).recipeContext(this);
      }
      // craftable at the part builder, or only by casting
      boolean craftable = recipe.getMaterial().get().isCraftable();
      widgets.addTexture(AbstractMeltingEmiRecipe.BACKGROUND_LOC, 21, 20, 16, 16, craftable ? 182 : 198, 0);
      widgets.addTooltipText(List.of(craftable ? MaterialDisplay.CRAFTABLE : MaterialDisplay.UNCRAFTABLE), 21, 20, 16, 16);
    }
    if (!fluids.isEmpty()) {
      widgets.addTexture(AbstractMeltingEmiRecipe.BACKGROUND_LOC, 3, 1, 14, 34, 3, 3);
      widgets.add(TConstructEmiHelper.tank(fluids, 4, 2, 12, fluidHeight, 100, AbstractMeltingEmiRecipe::unitTooltip)).drawBack(false);
    }

    // material name, a slot so it can be looked up like the JEI material title
    MaterialVariant material = recipe.getMaterial();
    widgets.add(TConstructEmiHelper.customSlot(List.of(new MaterialEmiStack(material)), 21, 0, 95, 10, (graphics, stack) -> stack.renderTitle(graphics), MaterialEmiStack::getTitleTooltip))
      .recipeContext(this);

    // value for items, or the amount for fluids
    int value = recipe.getValue();
    if (value > 0) {
      widgets.addText(Component.translatable(MaterialDisplay.KEY_VALUE, value), 21, 11, Color.GRAY.getRGB(), false);
      widgets.addTooltipText(List.of(MaterialDisplay.VALUE_TOOLTIP), 21, 11, 111, 9);
    } else if (!fluids.isEmpty()) {
      widgets.addDrawable(21, 11, 111, 9, (graphics, mouseX, mouseY, delta) -> {
        FluidStack fluid = TConstructEmiHelper.current(fluids, FluidStack.EMPTY);
        if (!fluid.isEmpty()) {
          graphics.drawString(font, Component.translatable(MaterialDisplay.KEY_AMOUNT, fluid.getAmount()), 0, 0, Color.GRAY.getRGB(), false);
        }
      });
      widgets.addTooltipText(List.of(MaterialDisplay.AMOUNT_TOOLTIP), 21, 11, 111, 9);
    }

    // composite base material
    MaterialVariant input = recipe.getInput();
    if (input != null) {
      int x = 21;
      if (!items.isEmpty()) {
        x += recipe.hasLeftover() ? 36 : 18;
      }
      widgets.add(TConstructEmiHelper.customSlot(List.of(new MaterialEmiStack(input)), x, 20, 16, 16, (graphics, stack) -> stack.render(graphics, 0, 0, 0), stack -> {
        List<Component> tooltip = new ArrayList<>(stack.getTooltipText());
        tooltip.add(MaterialDisplay.COMPOSITE);
        return tooltip;
      }));
    }

    // parts and tools made from it
    widgets.add(TConstructEmiHelper.slot(MaterialDisplay.getParts(material.getVariant()), 115, -1)).drawBack(false);
    widgets.add(TConstructEmiHelper.slot(MaterialDisplay.getTools(material), 115, 19)).drawBack(false);
  }
}
