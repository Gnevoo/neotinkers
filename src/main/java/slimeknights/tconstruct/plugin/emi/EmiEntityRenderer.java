package slimeknights.tconstruct.plugin.emi;

import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import slimeknights.mantle.client.render.EntityIconRenderer;
import slimeknights.mantle.recipe.ingredient.EntityIngredient.EntityInput;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws entities in EMI recipes. EMI has no entity ingredient, so recipes keep spawn eggs for lookup and draw the entity
 * with {@link EntityIconRenderer}.
 */
final class EmiEntityRenderer {
  private EmiEntityRenderer() {}

  /** Tooltip for an entity type */
  static List<Component> tooltip(EntityType<?> type) {
    List<Component> tooltip = new ArrayList<>(2);
    tooltip.add(type.getDescription());
    if (Minecraft.getInstance().options.advancedItemTooltips) {
      tooltip.add(Component.literal(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString()).withStyle(ChatFormatting.DARK_GRAY));
    }
    return tooltip;
  }

  /** Adds an entity display cycling through the given entities */
  static void add(WidgetHolder widgets, List<EntityInput> entities, int x, int y, int size) {
    if (entities.isEmpty()) {
      return;
    }
    widgets.addDrawable(x, y, size, size, (graphics, mouseX, mouseY, delta) -> EntityIconRenderer.render(graphics, TConstructEmiHelper.current(entities, entities.get(0)).type(), size));
    widgets.addTooltip((mouseX, mouseY) -> TConstructEmiHelper.lines(tooltip(TConstructEmiHelper.current(entities, entities.get(0)).type())), x, y, size, size);
  }
}
