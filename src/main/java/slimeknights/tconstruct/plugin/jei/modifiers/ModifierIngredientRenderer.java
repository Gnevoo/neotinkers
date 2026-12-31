package slimeknights.tconstruct.plugin.jei.modifiers;

import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.plugin.viewer.ModifierDisplay;

import javax.annotation.Nullable;
import java.util.List;

/** Renders the modifier as a title. */
public record ModifierIngredientRenderer(int width, int height) implements IIngredientRenderer<ModifierEntry> {
  @Override
  public int getWidth() {
    return width;
  }

  @Override
  public int getHeight() {
    return height;
  }

  @Override
  public void render(GuiGraphics graphics, ModifierEntry ingredient) {
    render(graphics, ingredient, 0, 0);
  }

  @Override
  public void render(GuiGraphics graphics, @Nullable ModifierEntry entry, int posX, int posY) {
    if (entry != null) {
      Component name = entry.getDisplayName();
      Font fontRenderer = getFontRenderer(Minecraft.getInstance(), entry);
      int x = (width - fontRenderer.width(name)) / 2;
      graphics.drawString(fontRenderer, name, posX + x, posY + 1, -1, true);
    }
  }

  @SuppressWarnings("removal")
  @Override
  public List<Component> getTooltip(ModifierEntry entry, /*? if >=26.4 {*//*net.minecraft.world.item.Item.TooltipContext context, @javax.annotation.Nullable net.minecraft.world.entity.player.Player player, *//*?}*/TooltipFlag flag) {
    return ModifierDisplay.getTooltip(entry, flag.isAdvanced());
  }

  //? if <26.4 {
  @SuppressWarnings("removal")
  @Override
  public void getTooltip(ITooltipBuilder tooltip, ModifierEntry entry, TooltipFlag flag) {
    tooltip.addAll(ModifierDisplay.getTooltip(entry, flag.isAdvanced()));
  }
  //?}
}
