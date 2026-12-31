package slimeknights.tconstruct.plugin.jei.modifiers;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.plugin.jei.util.RecipeWidget;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.recipe.modifiers.adding.IDisplayModifierRecipe;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.SlotType.SlotCount;
import slimeknights.tconstruct.plugin.jei.TConstructJEIConstants;
import slimeknights.tconstruct.plugin.viewer.ModifierDisplay;
import slimeknights.tconstruct.plugin.viewer.SlotDisplay;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.item.CreativeSlotItem;

import javax.annotation.Nullable;

/** Category for display recipes for crafting {@link ModifierEntry}. */
public class ModifierRecipeCategory extends AbstractTinkerStationCategory<IDisplayModifierRecipe> {
  protected static final ResourceLocation BACKGROUND_LOC = AbstractTinkerStationCategory.BACKGROUND_LOC;
  private static final Component TITLE = TConstruct.makeTranslation("jei", "modifiers.title");

  /** Draws the slotless input icon. */
  private static final IDrawable SLOTLESS = new IDrawable() {
    @Override
    public int getWidth() {
      return SlotIngredientRenderer.INPUT.getWidth();
    }

    @Override
    public int getHeight() {
      return SlotIngredientRenderer.INPUT.getHeight();
    }

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
      SlotIngredientRenderer.INPUT.render(graphics, null, xOffset, yOffset);
    }
  };

  private final ModifierIngredientRenderer modifierRenderer = new ModifierIngredientRenderer(124, 10);

  private final IDrawable requirements, incremental;
  public ModifierRecipeCategory(IGuiHelper helper) {
    super(helper, TConstructJEIConstants.MODIFIERS, TITLE, helper.createDrawableItemStack(CreativeSlotItem.withSlot(new ItemStack(TinkerModifiers.creativeSlotItem), SlotType.UPGRADE)));
    this.requirements = helper.createDrawable(BACKGROUND_LOC, 128, 17, 16, 16);
    this.incremental = helper.createDrawable(BACKGROUND_LOC, 128, 33, 16, 16);
  }

  /** Gets the text describing the required modifier level, if any. */
  @Override
  @Nullable
  protected Component getVariantText(IDisplayModifierRecipe recipe) {
    return ModifierDisplay.getVariantText(recipe);
  }

  @Override
  public void createRecipeExtras(IRecipeExtrasBuilder builder, IDisplayModifierRecipe recipe, IFocusGroup focuses) {
    super.createRecipeExtras(builder, recipe, focuses);

    ModifierEntry result = recipe.getDisplayResult();
    Component requirementsError = result.getHook(ModifierHooks.REQUIREMENTS).requirementsError(result);
    if (requirementsError != null) {
      RecipeWidget.drawable(builder, requirements).setPosition(66, 58).setTooltip(requirementsError);
    }
    if (recipe.isIncremental()) {
      RecipeWidget.drawable(builder, incremental).setPosition(83, 59).setTooltip(ModifierDisplay.TEXT_INCREMENTAL);
    }
    if (recipe.getSlots() == null) {
      RecipeWidget.drawable(builder, SLOTLESS)
        .setPosition(102, 58)
        .setTooltip(SlotDisplay.TEXT_FREE);
    }
  }

  @Override
  protected boolean isToolCatalyst(IDisplayModifierRecipe recipe) {
    return true;
  }

  @Override
  public void setRecipe(IRecipeLayoutBuilder builder, IDisplayModifierRecipe recipe, IFocusGroup focuses) {
    super.setRecipe(builder, recipe, focuses);

    // modifiers
    builder.addOutputSlot(3, 3)
      .setCustomRenderer(TConstructJEIConstants.MODIFIER_TYPE, modifierRenderer)
      .addIngredient(TConstructJEIConstants.MODIFIER_TYPE, recipe.getDisplayResult());

    // modifier slots
    SlotCount slots = recipe.getSlots();
    if (slots != null) {
      builder.addInputSlot(102, 58)
        .setCustomRenderer(TConstructJEIConstants.SLOT_TYPE, SlotIngredientRenderer.INPUT)
        .addIngredient(TConstructJEIConstants.SLOT_TYPE, recipe.getSlots());
    }

    // result slots is determined based on the volatile data hook. Its a bit of a heuristic, but is good enough for our usecases
    builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addIngredients(TConstructJEIConstants.SLOT_TYPE, recipe.getResultSlots());
  }
}
