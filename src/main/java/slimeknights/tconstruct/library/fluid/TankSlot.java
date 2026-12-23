package slimeknights.tconstruct.library.fluid;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import slimeknights.mantle.fluid.FluidStack;

/** View of a single tank of a storage, in droplets */
record TankSlot(TankStorage storage, int index) implements SingleSlotStorage<FluidVariant> {
  @Override
  public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
    // the storage decides the tank of each fluid, so just filter by what this one contains
    return isResourceBlank() || getResource().equals(resource) ? storage.insert(resource, maxAmount, transaction) : 0;
  }

  @Override
  public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
    return getResource().equals(resource) ? storage.extract(resource, maxAmount, transaction) : 0;
  }

  @Override
  public boolean isResourceBlank() {
    return storage.getFluidInTank(index).isEmpty();
  }

  @Override
  public FluidVariant getResource() {
    return storage.getFluidInTank(index).toVariant();
  }

  @Override
  public long getAmount() {
    return FluidStack.toDroplets(storage.getFluidInTank(index).getAmount());
  }

  @Override
  public long getCapacity() {
    return FluidStack.toDroplets(storage.getTankCapacity(index));
  }
}
