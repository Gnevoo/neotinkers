package slimeknights.tconstruct.plugin.jei.material;

import slimeknights.tconstruct.plugin.jei.util.RecipeWidget;
import slimeknights.tconstruct.plugin.jei.util.JeiFluids;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotRichTooltipCallback;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.recipe.material.IDisplayMaterialRecipe;
import slimeknights.tconstruct.plugin.jei.TConstructJEIConstants;
import slimeknights.tconstruct.plugin.jei.melting.AbstractMeltingCategory;
import slimeknights.tconstruct.plugin.jei.util.CategoryUtil;
import slimeknights.tconstruct.plugin.viewer.MaterialDisplay;
import slimeknights.tconstruct.tools.TinkerToolParts;
import slimeknights.tconstruct.tools.data.material.MaterialIds;

import java.awt.Color;
import java.util.List;

/** Category for displaying generic recipes to create materials. */
public class MaterialCategory extends AbstractRecipeCategory<IDisplayMaterialRecipe> {
  private static final Component TITLE = TConstruct.makeTranslation("jei", "materials.title");
  /** Texture for drawables */
  protected static final ResourceLocation BACKGROUND_LOC = AbstractMeltingCategory.BACKGROUND_LOC;
  /** Name of the fluid slot to find for the amount string */
  private static final String FLUID_SLOT = "fluid";

  /** Tooltip for the leftover slot */
  private static final IRecipeSlotRichTooltipCallback LEFTOVER_TOOLTIP = (slot, tooltip) -> tooltip.add(MaterialDisplay.LEFTOVER);
  /** Tooltip for the input material */
  private static  final IRecipeSlotRichTooltipCallback COMPOSITE_TOOLTIP = (slot, tooltip) -> tooltip.add(MaterialDisplay.COMPOSITE);

  /** Renderer for the material name */
  private final MaterialTitleIngredientRenderer materialTitleRenderer = new MaterialTitleIngredientRenderer(95, 10);

  private final IDrawableStatic fluidBar;
  private final IDrawableStatic itemWithFluid;
  private final IDrawableStatic partBuilder;
  private final IDrawableStatic castingTable;
  private final Font font;
  public MaterialCategory(IGuiHelper helper) {
    super(TConstructJEIConstants.MATERIALS, TITLE, helper.createDrawableItemStack(TinkerToolParts.largePlate.get().withMaterialForDisplay(MaterialIds.cobalt)), 132, 36);
    this.fluidBar = helper.createDrawable(BACKGROUND_LOC, 3, 3, 14, 34);
    this.itemWithFluid = helper.createDrawable(BACKGROUND_LOC, 164, 0, 18, 20);
    this.partBuilder = helper.createDrawable(BACKGROUND_LOC, 182, 0, 16, 16);
    this.castingTable = helper.createDrawable(BACKGROUND_LOC, 198, 0, 16, 16);
    this.font = Minecraft.getInstance().font;
  }

  @Override
  public ResourceLocation getRegistryName(IDisplayMaterialRecipe recipe) {
    return recipe.getRecipeId();
  }

  @Override
  public void draw(IDisplayMaterialRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
    if (!recipe.getFluids().isEmpty()) {
      fluidBar.draw(graphics, 3, 1);
    }
  }

  @Override
  public void setRecipe(IRecipeLayoutBuilder builder, IDisplayMaterialRecipe recipe, IFocusGroup focuses) {
    List<ItemStack> items = recipe.getDisplayItems();
    List<FluidStack> fluids = recipe.getFluids();
    int fluidHeight = 32;
    // draw items
    if (!items.isEmpty()) {
      fluidHeight = 15;
      IRecipeSlotBuilder itemSlot;
      // if we have both, draw the background for items differently
      if (fluids.isEmpty()) {
        itemSlot = builder.addInputSlot(2,  9).setStandardSlotBackground();
      } else {
        itemSlot = builder.addInputSlot(2, 19).setBackground(itemWithFluid, -1, -3);
      }
      itemSlot.addItemStacks(items);
      ItemStack leftover = recipe.getLeftover();
      if (!leftover.isEmpty()) {
        builder.addOutputSlot(39, 20).addItemStack(leftover).addRichTooltipCallback(LEFTOVER_TOOLTIP);
      }
    }
    // draw fluids
    if (!fluids.isEmpty()) {
      builder.addInputSlot(4, 2)
        .addIngredients(JeiFluids.TYPE, JeiFluids.of(fluids))
        .setFluidRenderer(FluidStack.toDroplets(100), false, 12, fluidHeight)
        .setSlotName(FLUID_SLOT);
    }

    // materials
    MaterialVariant material = recipe.getMaterial();
    builder.addOutputSlot(21, 0)
      .setCustomRenderer(TConstructJEIConstants.MATERIAL_TYPE, materialTitleRenderer)
      .addIngredient(TConstructJEIConstants.MATERIAL_TYPE, material);
    // composite base
    MaterialVariant input = recipe.getInput();
    if (input != null) {
      int x = 21;
      if (!items.isEmpty()) x += recipe.hasLeftover() ? 36 : 18; // craftable icon and leftover icon offsets
      // while it shouldn't happen, offset if we also have a leftover
      builder.addInputSlot(x, 20)
        .addRichTooltipCallback(COMPOSITE_TOOLTIP)
        .addIngredient(TConstructJEIConstants.MATERIAL_TYPE, input);
    }

    // display tools and parts
    builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 116,  0).addItemStacks(MaterialDisplay.getParts(material.getVariant()));
    builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 116, 20).addItemStacks(MaterialDisplay.getTools(material));
  }

  @Override
  public void createRecipeExtras(IRecipeExtrasBuilder builder, IDisplayMaterialRecipe recipe, IFocusGroup focuses) {
    int value = recipe.getValue();
    if (value > 0) {
      builder.addText(Component.translatable(MaterialDisplay.KEY_VALUE, value), 111, 9)
        .setPosition(21, 11).setColor(Color.GRAY.getRGB())/*? if <1.21.2 {*/
        .setTooltip(MaterialDisplay.VALUE_TOOLTIP)/*?}*/;
      //? if >=1.21.2
      /*RecipeWidget.addTooltip(builder, 21, 11, 111, 9, tooltip -> tooltip.add(MaterialDisplay.VALUE_TOOLTIP));*/
    } else {
      IRecipeSlotView fluid = CategoryUtil.findSlot(builder.getRecipeSlots().getSlots(), FLUID_SLOT);
      if (fluid != null) {
        builder.addWidget(new FluidAmountWidget(new ScreenRectangle(21, 11, 111, 9), font, fluid));
      }
    }
    // craftable icon
    if (!recipe.getDisplayItems().isEmpty()) {
      if (recipe.getMaterial().get().isCraftable()) {
        RecipeWidget.drawable(builder, partBuilder).setPosition(21, 20).setTooltip(MaterialDisplay.CRAFTABLE);
      } else {
        RecipeWidget.drawable(builder, castingTable).setPosition(21, 20).setTooltip(MaterialDisplay.UNCRAFTABLE);
      }
    }
  }

  /** Widget showing liquid fuel duration, animating the amount */
  private record FluidAmountWidget(ScreenRectangle rectangle, Font font, IRecipeSlotView fluidSlot) implements IRecipeWidget {
    @Override
    public ScreenPosition getPosition() {
      return rectangle.position();
    }

    //? if <1.21.2 {
    @Override
    public @Nullable ScreenRectangle getScreenRectangle() {
      return rectangle;
    }
    //?}

    @Override
    public void drawWidget(GuiGraphics graphics, double mouseX, double mouseY) {
      FluidStack fluid = JeiFluids.getDisplayed(fluidSlot);
      if (!fluid.isEmpty()) {
        Component string = Component.translatable(MaterialDisplay.KEY_AMOUNT, fluid.getAmount());
        graphics.drawString(font, string, 0, 0, Color.GRAY.getRGB(), false);
      }
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, double mouseX, double mouseY) {
      tooltip.add(MaterialDisplay.AMOUNT_TOOLTIP);
    }
  }
}
