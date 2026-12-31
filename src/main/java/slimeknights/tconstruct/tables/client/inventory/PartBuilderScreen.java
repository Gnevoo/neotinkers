package slimeknights.tconstruct.tables.client.inventory;

import com.google.common.collect.Lists;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.client.Icons;
import slimeknights.tconstruct.library.client.materials.MaterialTooltipCache;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.materials.stats.IMaterialStats;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.util.ModifierTooltip;
import slimeknights.tconstruct.library.recipe.material.IMaterialValue;
import slimeknights.tconstruct.library.recipe.partbuilder.IPartBuilderRecipe;
import slimeknights.tconstruct.library.recipe.partbuilder.Pattern;
import slimeknights.tconstruct.library.utils.Util;
import slimeknights.tconstruct.tables.block.entity.table.PartBuilderBlockEntity;
import slimeknights.tconstruct.tables.client.inventory.widget.ButtonGridWidget;
import slimeknights.tconstruct.tables.menu.PartBuilderContainerMenu;
import slimeknights.tconstruct.tools.stats.StatlessMaterialStats;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class PartBuilderScreen extends BaseTabbedScreen<PartBuilderBlockEntity,PartBuilderContainerMenu> {
  private static final Component INFO_TEXT = TConstruct.makeTranslation("gui", "part_builder.info");
  private static final Component TRAIT_TITLE = TConstruct.makeTranslation("gui", "part_builder.trait").withStyle(ChatFormatting.UNDERLINE);
  private static final MutableComponent UNCRAFTABLE_MATERIAL = TConstruct.makeTranslation("gui", "part_builder.uncraftable").withStyle(ChatFormatting.RED);
  private static final MutableComponent UNCRAFTABLE_MATERIAL_TOOLTIP = TConstruct.makeTranslation("gui", "part_builder.uncraftable.tooltip");
  private static final ResourceLocation BACKGROUND = TConstruct.getResource("textures/gui/part_builder.png");
  /** Comparator to order stats in the part builder display */
  private static final Comparator<IMaterialStats> STATS_COMPARATOR = Comparator.comparing(IMaterialStats::getIdentifier);
  /** Part builder side panel */
  protected PartInfoPanelScreen infoPanelScreen;
  /** Buttons to choose a pattern */
  private final ButtonGridWidget buttons = new ButtonGridWidget(BACKGROUND, 51, 15, this::getPartRecipeCount);

  public PartBuilderScreen(PartBuilderContainerMenu container, Inventory playerInventory, Component title) {
    super(container, playerInventory, title);

    this.imageHeight = 184;

    this.infoPanelScreen = new PartInfoPanelScreen(this, container, playerInventory, title);
    this.infoPanelScreen.setTextScale(7/9f);
    this.infoPanelScreen.imageHeight = this.imageHeight;
    this.addModule(this.infoPanelScreen);
    addChestSideInventory(playerInventory);
  }

  @Override
  protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
    this.drawBackground(graphics, BACKGROUND);

    this.buttons.drawBackground(graphics, this.cornerX, this.cornerY, mouseX - this.cornerX, mouseY - this.cornerY, tile == null ? -1 : tile.getSelectedIndex());

    // draw slot icons
    this.drawIconEmpty(graphics, this.getMenu().getPatternSlot(), Icons.PATTERN);
    this.drawIconEmpty(graphics, this.getMenu().getInputSlot(), Icons.INGOT);
    if (tile != null) {
      assert this.minecraft != null;
      Function<ResourceLocation, TextureAtlasSprite> spriteGetter = /*? if >=1.21.9 {*//*slimeknights.mantle.client.AtlasCompat.blockAtlasGetter()*//*?} else {*/this.minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS)/*?}*/;
      List<Pattern> patterns = tile.getSortedButtons();
      this.buttons.drawButtons(this.cornerX, this.cornerY, (index, x, y) -> graphics.blit(x, y, 100, 16, 16, spriteGetter.apply(patterns.get(index).getTexture())));
    }

    super.renderBg(graphics, partialTicks, mouseX, mouseY);
  }

  @Override
  protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
    super.renderTooltip(graphics, mouseX, mouseY);

    // determine which button we are hovering
    int index = this.buttons.getButtonAt(mouseX - this.cornerX, mouseY - this.cornerY);
    if (tile != null && index >= 0) {
      //? if >=1.21.6 {
      /*slimeknights.mantle.client.GuiCompat.renderTooltip(graphics, this.font, tile.getSortedButtons().get(index).getDisplayName(), mouseX, mouseY);
      *///?} else {
      graphics.renderTooltip(this.font, tile.getSortedButtons().get(index).getDisplayName(), mouseX, mouseY);
      //?}
    }
  }

  @Override
  public void updateDisplay() {
    this.buttons.updateButtons();

    assert this.tile != null;

    // update material
    IMaterialValue materialRecipe = this.tile.getMaterialRecipe();
    if (materialRecipe != null) {
      this.setDisplayForMaterial(materialRecipe);
    } else {
      // default text
      this.infoPanelScreen.setCaption(this.getTitle());
      this.infoPanelScreen.setText(INFO_TEXT);
      this.infoPanelScreen.clearMaterialValue();
    }

    // update part recipe cost
    IPartBuilderRecipe partRecipe = this.tile.getPartRecipe();
    boolean skipCost = false;
    if (partRecipe == null) {
      partRecipe = this.tile.getFirstRecipe();
      skipCost = true;
    }
    if (partRecipe != null) {
      int cost = partRecipe.getCost();
      if (cost > 0 && !skipCost) {
        this.infoPanelScreen.setPatternCost(cost);
      } else {
        this.infoPanelScreen.clearPatternCost();
      }
      Component title = partRecipe.getTitle();
      if (title != null) {
        this.infoPanelScreen.setCaption(title);
        this.infoPanelScreen.setText(partRecipe.getText(this.tile.getInventoryWrapper()));
      }
    } else {
      this.infoPanelScreen.clearPatternCost();
    }
  }

  /**
   * Updates the data in the material display
   * @param materialRecipe  New material recipe
   */
  private void setDisplayForMaterial(IMaterialValue materialRecipe) {
    if (this.tile == null) {
      return;
    }
    MaterialVariant materialVariant = materialRecipe.getMaterial();
    this.infoPanelScreen.setCaption(MaterialTooltipCache.getColoredDisplayName(materialVariant.getVariant()));

    // determine how much material we have
    // get exact number of material, rather than rounded
    float value = materialRecipe.getMaterialValue(this.tile.getInventoryWrapper());
    MutableComponent formatted = Component.literal(Util.COMMA_FORMAT.format(value));

    // if we have a part recipe, mark material red when not enough
    IPartBuilderRecipe partRecipe = this.tile.getPartRecipe();
    if (partRecipe != null && value < partRecipe.getCost()) {
      formatted = formatted.withStyle(ChatFormatting.DARK_RED);
    }
    this.infoPanelScreen.setMaterialValue(formatted);

    // update stats and traits
    List<Component> stats = Lists.newLinkedList();
    List<Component> tips = Lists.newArrayList();

    // add warning that the material is uncraftable
    if (!materialVariant.get().isCraftable() && !tile.allowUncraftable()) {
      stats.add(UNCRAFTABLE_MATERIAL);
      stats.add(Component.empty());
      tips.add(UNCRAFTABLE_MATERIAL_TOOLTIP);
      tips.add(Component.empty());
    }

    MaterialId id = materialVariant.getId();
    List<IMaterialStats> materialStats = new ArrayList<>(MaterialRegistry.getInstance().getAllStats(id));
    materialStats.sort(STATS_COMPARATOR);
    for (IMaterialStats stat : materialStats) {
      // skip repair kit, its just an internal marker and the traits are inaccurate
      if (stat == StatlessMaterialStats.REPAIR_KIT) continue;
      List<Component> info = stat.getLocalizedInfo();

      if (!info.isEmpty()) {
        stats.add(stat.getLocalizedName().withStyle(ChatFormatting.UNDERLINE));
        tips.add(Component.empty());

        stats.addAll(info);
        tips.addAll(stat.getLocalizedDescriptions());

        List<ModifierEntry> traits = MaterialRegistry.getInstance().getTraits(id, stat.getIdentifier());
        if (!traits.isEmpty()) {
          for (ModifierEntry trait : traits) {
            if (trait.isBound()) {
              Modifier mod = trait.getModifier();
              if (mod.shouldDisplay(ModifierTooltip.PART_BUILDER)) {
                stats.add(mod.getDisplayName(trait.getLevel()));
                tips.add(mod.getDescription(trait.getLevel()));
              }
            }
          }
        }

        stats.add(Component.empty());
        tips.add(Component.empty());
      }
    }

    // remove last line if empty
    if (!stats.isEmpty() && stats.get(stats.size() - 1).getString().isEmpty()) {
      stats.remove(stats.size() - 1);
      tips.remove(tips.size() - 1);
    }

    this.infoPanelScreen.setText(stats, tips);
  }


  /* Scrollbar logic */

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
    this.buttons.stopDragging();

    if (this.infoPanelScreen.handleMouseClicked(mouseX, mouseY, mouseButton) || this.tile == null) {
      return false;
    }

    if (this.buttons.mouseClicked(this.getMenu(), (int)mouseX - this.cornerX, (int)mouseY - this.cornerY)) {
      return true;
    }

    return super.mouseClicked(mouseX, mouseY, mouseButton);
  }

  @Override
  public boolean mouseDragged(double mouseX, double mouseY, int clickedMouseButton, double timeSinceLastClick, double unknown) {
    if (this.infoPanelScreen.handleMouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick)) {
      return false;
    }

    return this.buttons.mouseDragged(mouseY - this.cornerY)
      || super.mouseDragged(mouseX, mouseY, clickedMouseButton, timeSinceLastClick, unknown);
  }

  @Override
  public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
    //if (this.infoPanelScreen.handleMouseScrolled(mouseX, mouseY, scrollY)) {
    //  return false;
    //}
    if (super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
      return true;
    }

    return this.buttons.mouseScrolled(scrollY);
  }

  @Override
  public boolean mouseReleased(double mouseX, double mouseY, int state) {
    if (this.infoPanelScreen.handleMouseReleased(mouseX, mouseY, state)) {
      return false;
    }

    return super.mouseReleased(mouseX, mouseY, state);
  }


  /* Update error logic */

  @Override
  public void error(Component message) {
    this.infoPanelScreen.setCaption(COMPONENT_ERROR);
    this.infoPanelScreen.setText(message);
  }

  @Override
  public void warning(Component message) {
    this.infoPanelScreen.setCaption(COMPONENT_WARNING);
    this.infoPanelScreen.setText(message);
  }


  /* Helpers */

  /** Gets the number of part recipes */
  private int getPartRecipeCount() {
    return tile == null ? 0 : tile.getSortedButtons().size();
  }
}
