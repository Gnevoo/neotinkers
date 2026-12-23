package slimeknights.tconstruct.library.fluid;

import lombok.RequiredArgsConstructor;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.fluid.FluidStack;

/**
 * Single tank inside an item. For a stack it changes one item at a time and the context stores the result,
 * hence the stacks passed to the methods to implement always have a size of 1.
 */
@RequiredArgsConstructor
public abstract class ItemTankStorage implements TankStorage {
  protected final ContainerItemContext context;

  /** Gets the fluid in the item */
  protected abstract FluidStack getFluid(ItemStack stack);

  /** Gets the capacity of the item in millibuckets */
  protected abstract int getCapacity(ItemStack stack);

  /**
   * Changes the fluid in the item
   * @param stack  Stack to modify
   * @param fluid  New fluid, empty to clear the item
   */
  protected abstract void setFluid(ItemStack stack, FluidStack fluid);

  /** Checks if the item accepts the fluid */
  protected boolean isFluidValid(FluidStack fluid) {
    return true;
  }

  /** If true, the item is either empty or full */
  protected boolean isWholeOnly() {
    return false;
  }

  /** Gets a copy of the current item, empty if the context no longer has it */
  private ItemStack getStack() {
    return context.getAmount() > 0 ? context.getItemVariant().toStack() : ItemStack.EMPTY;
  }

  /** Replaces one item by itself with a different fluid */
  private boolean update(ItemStack stack, FluidStack fluid, TransactionContext transaction) {
    setFluid(stack, fluid);
    return context.exchange(ItemVariant.of(stack), 1, transaction) == 1;
  }


  /* Storage */

  @Override
  public int getTanks() {
    return 1;
  }

  @Override
  public FluidStack getFluidInTank(int tank) {
    ItemStack stack = getStack();
    return tank == 0 && !stack.isEmpty() ? getFluid(stack) : FluidStack.EMPTY;
  }

  @Override
  public int getTankCapacity(int tank) {
    ItemStack stack = getStack();
    return tank == 0 && !stack.isEmpty() ? getCapacity(stack) : 0;
  }

  @Override
  public int fill(FluidStack resource, TransactionContext transaction) {
    ItemStack stack = getStack();
    if (stack.isEmpty() || resource.isEmpty() || !isFluidValid(resource)) {
      return 0;
    }
    FluidStack fluid = getFluid(stack);
    if (!fluid.isEmpty() && !FluidStack.isSameFluidSameComponents(fluid, resource)) {
      return 0;
    }
    int capacity = getCapacity(stack);
    int filled = Math.min(capacity - fluid.getAmount(), resource.getAmount());
    if (filled <= 0 || (isWholeOnly() && filled < capacity)) {
      return 0;
    }
    return update(stack, resource.copyWithAmount(fluid.getAmount() + filled), transaction) ? filled : 0;
  }

  @Override
  public FluidStack drain(FluidStack resource, TransactionContext transaction) {
    ItemStack stack = getStack();
    if (stack.isEmpty() || resource.isEmpty()) {
      return FluidStack.EMPTY;
    }
    FluidStack fluid = getFluid(stack);
    if (fluid.isEmpty() || !FluidStack.isSameFluidSameComponents(fluid, resource)) {
      return FluidStack.EMPTY;
    }
    int drained = Math.min(fluid.getAmount(), resource.getAmount());
    if (isWholeOnly() && drained < fluid.getAmount()) {
      return FluidStack.EMPTY;
    }
    return update(stack, fluid.copyWithAmount(fluid.getAmount() - drained), transaction) ? fluid.copyWithAmount(drained) : FluidStack.EMPTY;
  }
}
