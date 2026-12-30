package slimeknights.tconstruct.fluids.item;

import slimeknights.mantle.fluid.FluidStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.function.Supplier;

/** @deprecated use {@link slimeknights.mantle.item.ContainerFoodItem} */
@Deprecated(forRemoval = true)
public class ContainerFoodItem extends slimeknights.mantle.item.ContainerFoodItem {
  public ContainerFoodItem(Properties props) {
    super(props);
  }

  /** Adds effects to the tooltip */
  public static void addEffectTooltip(/*? if >=1.21.2 {*//*net.minecraft.world.item.component.Consumable*//*?} else {*/FoodProperties/*?}*/ food, List<Component> tooltip) {
    slimeknights.mantle.item.ContainerFoodItem.addEffectTooltip(food, tooltip);
  }

  //? if >=1.21.5 {
  /*@Override public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> consumer, TooltipFlag flag) {
    List<Component> list = new java.util.ArrayList<>();
    appendHoverTextList(stack, context, list, flag);
    list.forEach(consumer);
  }
  *///?}
  //? if <1.21.5
  @Override
  public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
    /*? if >=1.21.2 {*//*var food = stack.get(DataComponents.CONSUMABLE);*//*?} else {*/FoodProperties food = stack.get(DataComponents.FOOD);/*?}*/
    if (food != null) {
      addEffectTooltip(food, tooltip);
    }
  }

  /** @deprecated use {@link slimeknights.mantle.item.ContainerFoodItem.FluidContainerFoodItem} */
  @Deprecated(forRemoval = true)
  public static class FluidContainerFoodItem extends slimeknights.mantle.item.ContainerFoodItem.FluidContainerFoodItem {
    public FluidContainerFoodItem(Properties props, Supplier<FluidStack> fluid) {
      super(props, fluid);
    }
  }
}
