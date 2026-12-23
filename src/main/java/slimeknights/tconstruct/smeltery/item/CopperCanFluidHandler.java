package slimeknights.tconstruct.smeltery.item;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.library.fluid.ItemTankStorage;
import slimeknights.tconstruct.library.recipe.FluidValues;

/** Fluid storage for the copper can item, holding one ingot of fluid at a time */
public class CopperCanFluidHandler extends ItemTankStorage {
  public CopperCanFluidHandler(ContainerItemContext context) {
    super(context);
  }

  @Override
  protected boolean isWholeOnly() {
    return true;
  }

  @Override
  protected FluidStack getFluid(ItemStack stack) {
    return CopperCanItem.getFluidStack(stack, FluidValues.INGOT);
  }

  @Override
  protected int getCapacity(ItemStack stack) {
    return FluidValues.INGOT;
  }

  @Override
  protected void setFluid(ItemStack stack, FluidStack fluid) {
    CopperCanItem.setFluid(stack, fluid);
  }
}
