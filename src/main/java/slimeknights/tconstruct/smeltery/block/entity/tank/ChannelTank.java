package slimeknights.tconstruct.smeltery.block.entity.tank;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.library.fluid.FluidTank;
import slimeknights.tconstruct.smeltery.block.entity.ChannelBlockEntity;

/** Tank for channel contents */
public class ChannelTank extends FluidTank {
  private static final String TAG_LOCKED = "locked";

  /**
   * Amount of fluid that may not be extracted this tick
   * Essentially, since we cannot guarantee tick order, this prevents us from having a net 0 fluid for the renderer
   * if draining and filling at the same time
   */
  private int locked;
  /** Last fluid synced to the client, used to only sync when emptiness or fluid changes */
  private FluidStack lastFluid = FluidStack.EMPTY;

  /** Snapshot participant so {@link #locked} rolls back if a transaction is aborted */
  private final SnapshotParticipant<Integer> lockSnapshot = new SnapshotParticipant<>() {
    @Override
    protected Integer createSnapshot() {
      return locked;
    }

    @Override
    protected void readSnapshot(Integer snapshot) {
      locked = snapshot;
    }
  };

  /** Tank owner */
  private final ChannelBlockEntity parent;

  public ChannelTank(int capacity, ChannelBlockEntity parent) {
    super(capacity);
    this.parent = parent;
  }

  /**
   * Called on channel update to clear the lock, allowing this fluid to be drained
   */
  public void freeFluid() {
    this.locked = 0;
  }

  /**
   * Returns the maximum fluid that can be extracted from this tank
   * @return  Max fluid that can be pulled
   */
  public int getMaxUsable() {
    return Math.max(getFluidAmount() - locked, 0);
  }

  @Override
  public void setFluid(FluidStack fluid) {
    super.setFluid(fluid);
    if (!Transaction.isOpen()) {
      lastFluid = getFluid();
    }
  }

  @Override
  public int fill(FluidStack resource, TransactionContext transaction) {
    int amount = super.fill(resource, transaction);
    if (amount > 0) {
      lockSnapshot.updateSnapshots(transaction);
      locked += amount;
    }
    return amount;
  }

  @Override
  protected void onContentsChanged() {
    FluidStack current = getFluid();
    if (!FluidStack.isSameFluidSameComponents(lastFluid, current)) {
      lastFluid = current;
      parent.sendFluidUpdate();
    }
  }

  @Override
  public void readFromNBT(HolderLookup.Provider lookupProvider, CompoundTag nbt) {
    this.locked = nbt.getInt(TAG_LOCKED);
    super.readFromNBT(lookupProvider, nbt);
  }

  @Override
  public CompoundTag writeToNBT(HolderLookup.Provider lookupProvider, CompoundTag nbt) {
    nbt = super.writeToNBT(lookupProvider, nbt);
    nbt.putInt(TAG_LOCKED, locked);
    return nbt;
  }
}
