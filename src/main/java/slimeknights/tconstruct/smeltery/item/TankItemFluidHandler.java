package slimeknights.tconstruct.smeltery.item;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.library.fluid.ItemTankStorage;
import slimeknights.tconstruct.smeltery.block.entity.component.TankBlockEntity;

/** Fluid storage for a tank item, backed by its NBT tank */
public class TankItemFluidHandler extends ItemTankStorage {
  public TankItemFluidHandler(ContainerItemContext context) {
    super(context);
  }

  @Override
  protected FluidStack getFluid(ItemStack stack) {
    return TankItem.getTank(stack).getFluid();
  }

  @Override
  protected int getCapacity(ItemStack stack) {
    return TankBlockEntity.getCapacity(stack.getItem());
  }

  @Override
  protected void setFluid(ItemStack stack, FluidStack fluid) {
    TankItem.setTank(stack, fluid);
  }
}
