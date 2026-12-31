package slimeknights.tconstruct.plugin.jei.modifiers;

import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import slimeknights.tconstruct.library.tools.SlotType.SlotCount;
import slimeknights.tconstruct.plugin.viewer.SlotDisplay;

import javax.annotation.Nullable;
import java.util.List;

/** Renderer for modifier slot types */
@SuppressWarnings("removal")
public enum SlotIngredientRenderer implements IIngredientRenderer<SlotCount> {
  /** Shows a slot in the ingredients view */
  INGREDIENT {
    @Override
    public List<Component> getTooltip(SlotCount slots, /*? if >=26.4 {*//*net.minecraft.world.item.Item.TooltipContext context, @javax.annotation.Nullable net.minecraft.world.entity.player.Player player, *//*?}*/TooltipFlag tooltipFlag) {
      return SlotDisplay.getIngredientTooltip(slots.type(), tooltipFlag);
    }
  },
  /** Shows a slot as an input. Tooltip will discuss required slots. */
  INPUT {
    @Override
    public List<Component> getTooltip(@Nullable SlotCount slots, /*? if >=26.4 {*//*net.minecraft.world.item.Item.TooltipContext context, @javax.annotation.Nullable net.minecraft.world.entity.player.Player player, *//*?}*/TooltipFlag tooltipFlag) {
      return SlotDisplay.getInputTooltip(slots, tooltipFlag);
    }
  },
  /** Shows a slot as an output. Tooltip will discuss gained slots. */
  OUTPUT {
    @Override
    public List<Component> getTooltip(SlotCount slots, /*? if >=26.4 {*//*net.minecraft.world.item.Item.TooltipContext context, @javax.annotation.Nullable net.minecraft.world.entity.player.Player player, *//*?}*/TooltipFlag tooltipFlag) {
      return SlotDisplay.getOutputTooltip(slots, tooltipFlag);
    }
  };

  @Override
  public int getWidth() {
    return this == INGREDIENT ? 16 : 24;
  }

  @Override
  public void render(GuiGraphics graphics, @Nullable SlotCount slots) {
    render(graphics, slots, 0, 0);
  }

  @Override
  public void render(GuiGraphics graphics, @Nullable SlotCount slots, int posX, int posY) {
    if (this == INGREDIENT) {
      SlotDisplay.renderIcon(graphics, SlotCount.type(slots), posX, posY);
    } else {
      SlotDisplay.renderCount(graphics, slots, posX, posY);
    }
  }
}
