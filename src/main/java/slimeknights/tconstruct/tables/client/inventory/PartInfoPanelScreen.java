package slimeknights.tconstruct.tables.client.inventory;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
//? if >=1.20.3 {
import net.minecraft.network.chat.contents.PlainTextContents;
//?} elif >=1.19 {
/*import net.minecraft.network.chat.ComponentContents;
*///?}
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.player.Inventory;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.tables.client.inventory.module.InfoPanelScreen;
import slimeknights.tconstruct.tables.menu.PartBuilderContainerMenu;

import java.util.ArrayList;
import java.util.List;

public class PartInfoPanelScreen extends InfoPanelScreen<PartBuilderScreen,PartBuilderContainerMenu> {
  private static final String COST_KEY = TConstruct.makeTranslationKey("gui", "part_builder.cost");
  private static final String MATERIAL_VALUE_KEY = TConstruct.makeTranslationKey("gui", "part_builder.material_value");

  private Component patternCost;
  private Component materialValue;

  public PartInfoPanelScreen(PartBuilderScreen parent, PartBuilderContainerMenu container, Inventory playerInventory, Component title) {
    super(parent, container, playerInventory, title);
    this.patternCost = Component.empty();
    this.materialValue = Component.empty();
  }

  /* Pattern cost */

  /**
   * Clears the pattern cost text
   */
  public void clearPatternCost() {
    this.patternCost = Component.empty();
    this.updateSliderParameters();
  }

  /**
   * Sets the pattern cost
   * @param cost  Pattern cost
   */
  public void setPatternCost(int cost) {
    this.patternCost = Component.translatable(COST_KEY, cost).withStyle(ChatFormatting.GOLD);
    this.updateSliderParameters();
  }

  /** If true, has pattern cost text */
  private boolean hasPatternCost() {
    return this.patternCost != null && /*? if <1.19 {*//*!this.patternCost.getString().isEmpty()*//*?} elif <1.20.3 {*//*this.patternCost.getContents() != ComponentContents.EMPTY*//*?} else {*/this.patternCost.getContents() != PlainTextContents.EMPTY/*?}*/;
  }

  /* Material value */

  /**
   * Sets the material value
   * @param value  Value text
   */
  public void setMaterialValue(Component value) {
    this.materialValue = Component.translatable(MATERIAL_VALUE_KEY, value).withStyle(style -> style.withColor(TextColor.fromRgb(0x7fffff)));
    this.updateSliderParameters();
  }

  /**
   * Clears the material value
   */
  public void clearMaterialValue() {
    this.materialValue = Component.empty();
    this.updateSliderParameters();
  }

  /** If true, has material value text */
  private boolean hasMaterialValue() {
    return this.materialValue != null && /*? if <1.19 {*//*!this.materialValue.getString().isEmpty()*//*?} elif <1.20.3 {*//*this.materialValue.getContents() != ComponentContents.EMPTY*//*?} else {*/this.materialValue.getContents() != PlainTextContents.EMPTY/*?}*/;
  }

  @Override
  protected List<Component> getHeaderLines() {
    List<Component> lines = new ArrayList<>(super.getHeaderLines());
    if (this.hasPatternCost()) {
      lines.add(this.patternCost);
    }
    if (this.hasMaterialValue()) {
      lines.add(this.materialValue);
    }
    return lines;
  }
}
