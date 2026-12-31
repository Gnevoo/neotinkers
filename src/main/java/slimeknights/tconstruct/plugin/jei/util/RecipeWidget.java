package slimeknights.tconstruct.plugin.jei.util;

import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

/** Drawing in a recipe that can have a tooltip. JEI lost the tooltips of its own widgets in the versions for Minecraft 1.21.5 and newer */
public final class RecipeWidget {
  //? if >=1.21.2 {
  /*private final IRecipeExtrasBuilder builder;
  private final mezz.jei.api.gui.placement.IPlaceable<?> widget;
  private int x, y;

  private RecipeWidget(IRecipeExtrasBuilder builder, mezz.jei.api.gui.placement.IPlaceable<?> widget) {
    this.builder = builder;
    this.widget = widget;
  }
  *///?} else {
  private final mezz.jei.api.gui.widgets.IDrawableWidget widget;

  private RecipeWidget(mezz.jei.api.gui.widgets.IDrawableWidget widget) {
    this.widget = widget;
  }
  //?}

  /** Adds a drawable to the recipe */
  public static RecipeWidget drawable(IRecipeExtrasBuilder builder, IDrawable drawable) {
    return /*? if >=1.21.2 {*//*new RecipeWidget(builder, builder.addDrawable(drawable))*//*?} else {*/new RecipeWidget(builder.addDrawableWidget(drawable))/*?}*/;
  }

  /** Adds the arrow of JEI to the recipe */
  public static RecipeWidget arrow(IRecipeExtrasBuilder builder) {
    return /*? if >=1.21.2 {*//*new RecipeWidget(builder, builder.addRecipeArrow())*//*?} else {*/new RecipeWidget(builder.addRecipeArrowWidget())/*?}*/;
  }

  /** Adds the arrow of JEI to the recipe, filling up during the given time */
  public static RecipeWidget animatedArrow(IRecipeExtrasBuilder builder, int ticks) {
    return /*? if >=1.21.2 {*//*new RecipeWidget(builder, builder.addAnimatedRecipeArrow(ticks))*//*?} else {*/new RecipeWidget(builder.addAnimatedRecipeArrowWidget(ticks))/*?}*/;
  }

  /** Sets the position in the recipe. Goes before the tooltip */
  public RecipeWidget setPosition(int x, int y) {
    //? if >=1.21.2 {
    /*this.x = x;
    this.y = y;
    *///?}
    widget.setPosition(x, y);
    return this;
  }

  /** Sets the tooltip */
  public RecipeWidget setTooltip(Component tooltip) {
    return setTooltip(builder -> builder.add(tooltip));
  }

  /** Sets the tooltip, which can change while the recipe is on the screen */
  public RecipeWidget setTooltip(Consumer<ITooltipBuilder> tooltip) {
    //? if >=1.21.2 {
    /*addTooltip(builder, x, y, widget.getWidth(), widget.getHeight(), tooltip);
    *///?} else {
    widget.setTooltip(tooltip::accept);
    //?}
    return this;
  }

  /** Sets the tooltip */
  public RecipeWidget setTooltip(List<Component> tooltip) {
    return setTooltip(builder -> builder.addAll(tooltip));
  }

  //? if >=1.21.2 {
  /*/^* Adds a tooltip to an area of the recipe ^/
  public static void addTooltip(IRecipeExtrasBuilder builder, int x, int y, int width, int height, Consumer<ITooltipBuilder> tooltip) {
    builder.addWidget(new TooltipArea(new net.minecraft.client.gui.navigation.ScreenPosition(x, y), width, height, tooltip));
  }

  /^* Area of the recipe with a tooltip ^/
  private record TooltipArea(net.minecraft.client.gui.navigation.ScreenPosition getPosition, int width, int height, Consumer<ITooltipBuilder> tooltip) implements mezz.jei.api.gui.widgets.IRecipeWidget {
    @Override
    public void getTooltip(ITooltipBuilder builder, double mouseX, double mouseY) {
      if (mouseX >= 0 && mouseX < width && mouseY >= 0 && mouseY < height) {
        tooltip.accept(builder);
      }
    }
  }
  *///?}
}
