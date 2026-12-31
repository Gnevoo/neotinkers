package slimeknights.tconstruct.library.fluid;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import slimeknights.mantle.fluid.FluidStack;

import java.util.Iterator;

/**
 * Fluid storage that works in whole millibuckets, as our recipes do. Implementations just need the millibucket methods,
 * the methods of the transfer API (in droplets) are built on top of them for the other mods.
 * <p>
 * Changes must take part in the transaction, see {@link net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant}.
 */
public interface TankStorage extends SlottedStorage<FluidVariant> {
  /** Number of tanks, may change over time */
  int getTanks();

  /** Fluid in the given tank, must not be modified. Empty if the index is out of bounds. */
  FluidStack getFluidInTank(int tank);

  /** Capacity of the given tank in millibuckets */
  int getTankCapacity(int tank);

  /**
   * Fills the storage
   * @param resource     Fluid and maximum amount, is not modified
   * @param transaction  Current transaction
   * @return  Millibuckets filled
   */
  int fill(FluidStack resource, TransactionContext transaction);

  /**
   * Drains a specific fluid
   * @param resource     Fluid and maximum amount, is not modified
   * @param transaction  Current transaction
   * @return  Fluid drained, empty if none
   */
  FluidStack drain(FluidStack resource, TransactionContext transaction);

  /**
   * Drains the first fluid available
   * @param maxDrain     Maximum millibuckets to drain
   * @param transaction  Current transaction
   * @return  Fluid drained, empty if none
   */
  default FluidStack drain(int maxDrain, TransactionContext transaction) {
    if (maxDrain > 0) {
      for (int i = 0; i < getTanks(); i++) {
        FluidStack fluid = getFluidInTank(i);
        if (!fluid.isEmpty()) {
          FluidStack drained = drain(fluid.copyWithAmount(maxDrain), transaction);
          if (!drained.isEmpty()) {
            return drained;
          }
        }
      }
    }
    return FluidStack.EMPTY;
  }


  /* Outside of a transaction */

  /** Fills the storage right away, or checks how much would be filled */
  default int fill(FluidStack resource, FluidAction action) {
    try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
      int filled = fill(resource, transaction);
      if (action.execute()) {
        transaction.commit();
      }
      return filled;
    }
  }

  /** Drains a specific fluid right away, or checks how much would be drained */
  default FluidStack drain(FluidStack resource, FluidAction action) {
    try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
      FluidStack drained = drain(resource, transaction);
      if (action.execute()) {
        transaction.commit();
      }
      return drained;
    }
  }

  /** Drains the first fluid right away, or checks how much would be drained */
  default FluidStack drain(int maxDrain, FluidAction action) {
    try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
      FluidStack drained = drain(maxDrain, transaction);
      if (action.execute()) {
        transaction.commit();
      }
      return drained;
    }
  }


  /* Transfer API */

  @Override
  default long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
    int amount = FluidStack.fromDroplets(maxAmount);
    if (resource.isBlank() || amount <= 0) {
      return 0;
    }
    return FluidStack.toDroplets(fill(FluidStack.of(resource, amount), transaction));
  }

  @Override
  default long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
    int amount = FluidStack.fromDroplets(maxAmount);
    if (resource.isBlank() || amount <= 0) {
      return 0;
    }
    return FluidStack.toDroplets(drain(FluidStack.of(resource, amount), transaction).getAmount());
  }

  @Override
  default int getSlotCount() {
    return getTanks();
  }

  @Override
  default SingleSlotStorage<FluidVariant> getSlot(int slot) {
    return new TankSlot(this, slot);
  }

  //? if <1.19 {
  /*@Override
  default Iterator<StorageView<FluidVariant>> iterator(net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
    return iterator();
  }

  *///?}
  /*? if >=1.19 {*/@Override/*?}*/
  default Iterator<StorageView<FluidVariant>> iterator() {
    return new Iterator<>() {
      private int index = 0;

      @Override
      public boolean hasNext() {
        return index < getTanks();
      }

      @Override
      public StorageView<FluidVariant> next() {
        return getSlot(index++);
      }
    };
  }
}
