package slimeknights.tconstruct.library.fluid;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import slimeknights.mantle.fluid.FluidStack;

import javax.annotation.Nullable;

/**
 * Read-only {@link TankStorage} view over an arbitrary {@link Storage Storage&lt;FluidVariant&gt;}, exposing one tank
 * per view with amounts converted to millibuckets.
 */
public class ReadOnlyTankStorage implements TankStorage {
  /** Empty read-only tank storage */
  public static final TankStorage EMPTY = new ReadOnlyTankStorage(Storage.empty());

  private final Storage<FluidVariant> storage;

  public ReadOnlyTankStorage(Storage<FluidVariant> storage) {
    this.storage = storage;
  }

  /** Returns the storage as a {@link TankStorage}, wrapping it in a read-only view if needed */
  public static TankStorage of(@Nullable Storage<FluidVariant> storage) {
    if (storage == null) {
      return EMPTY;
    }
    if (storage instanceof TankStorage tank) {
      return tank;
    }
    return new ReadOnlyTankStorage(storage);
  }

  @Nullable
  private StorageView<FluidVariant> getView(int tank) {
    if (tank < 0) {
      return null;
    }
    if (storage instanceof SlottedStorage<FluidVariant> slotted) {
      return tank < slotted.getSlotCount() ? slotted.getSlot(tank) : null;
    }
    int index = 0;
    for (StorageView<FluidVariant> view : storage) {
      if (index == tank) {
        return view;
      }
      index++;
    }
    return null;
  }

  @Override
  public int getTanks() {
    if (storage instanceof SlottedStorage<FluidVariant> slotted) {
      return slotted.getSlotCount();
    }
    int count = 0;
    for (StorageView<FluidVariant> ignored : storage) {
      count++;
    }
    return count;
  }

  @Override
  public FluidStack getFluidInTank(int tank) {
    StorageView<FluidVariant> view = getView(tank);
    if (view == null || view.isResourceBlank()) {
      return FluidStack.EMPTY;
    }
    return FluidStack.of(view.getResource(), FluidStack.fromDroplets(view.getAmount()));
  }

  @Override
  public int getTankCapacity(int tank) {
    StorageView<FluidVariant> view = getView(tank);
    return view == null ? 0 : FluidStack.fromDroplets(view.getCapacity());
  }

  @Override
  public boolean supportsInsertion() {
    return false;
  }

  @Override
  public boolean supportsExtraction() {
    return false;
  }

  @Override
  public int fill(FluidStack resource, TransactionContext transaction) {
    return 0;
  }

  @Override
  public FluidStack drain(FluidStack resource, TransactionContext transaction) {
    return FluidStack.EMPTY;
  }

  @Override
  public FluidStack drain(int maxDrain, TransactionContext transaction) {
    return FluidStack.EMPTY;
  }
}
