package slimeknights.tconstruct.library.fluid;

import lombok.Getter;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.library.utils.LegacyData;

/** Tank for a single fluid. The amounts and capacity are millibuckets. */
public class FluidTank extends SnapshotParticipant<FluidStack> implements TankStorage {
  protected static final String TAG_FLUID = "Fluid";

  /** Current fluid, never modified in place so it can be used as a snapshot */
  @Getter
  private FluidStack fluid = FluidStack.EMPTY;
  @Getter
  private int capacity;

  public FluidTank(int capacity) {
    this.capacity = capacity;
  }

  /** Changes the capacity, keeps the fluid even if it no longer fits */
  public void setCapacity(int capacity) {
    this.capacity = capacity;
  }

  /** Replaces the fluid without calling {@link #onContentsChanged()} */
  public void setFluid(FluidStack fluid) {
    this.fluid = fluid.isEmpty() ? FluidStack.EMPTY : fluid;
  }

  public boolean isEmpty() {
    return fluid.isEmpty();
  }

  public int getFluidAmount() {
    return fluid.getAmount();
  }

  /** Space left in the tank */
  public int getSpace() {
    return Math.max(0, capacity - fluid.getAmount());
  }

  /** Checks if the tank accepts the fluid */
  public boolean isFluidValid(FluidStack fluid) {
    return true;
  }

  /** Called after the fluid changed for real, never while simulating */
  protected void onContentsChanged() {}


  /* Storage */

  @Override
  public int getTanks() {
    return 1;
  }

  @Override
  public FluidStack getFluidInTank(int tank) {
    return tank == 0 ? fluid : FluidStack.EMPTY;
  }

  @Override
  public int getTankCapacity(int tank) {
    return tank == 0 ? capacity : 0;
  }

  @Override
  public int fill(FluidStack resource, TransactionContext transaction) {
    if (resource.isEmpty() || !isFluidValid(resource) || !(fluid.isEmpty() || FluidStack.isSameFluidSameComponents(fluid, resource))) {
      return 0;
    }
    int filled = Math.min(getSpace(), resource.getAmount());
    if (filled > 0) {
      updateSnapshots(transaction);
      setFluid(resource.copyWithAmount(fluid.getAmount() + filled));
    }
    return filled;
  }

  @Override
  public FluidStack drain(FluidStack resource, TransactionContext transaction) {
    if (resource.isEmpty() || !FluidStack.isSameFluidSameComponents(fluid, resource)) {
      return FluidStack.EMPTY;
    }
    return drain(resource.getAmount(), transaction);
  }

  @Override
  public FluidStack drain(int maxDrain, TransactionContext transaction) {
    int drained = Math.min(maxDrain, fluid.getAmount());
    if (drained <= 0) {
      return FluidStack.EMPTY;
    }
    FluidStack result = fluid.copyWithAmount(drained);
    updateSnapshots(transaction);
    setFluid(fluid.copyWithAmount(fluid.getAmount() - drained));
    return result;
  }


  /* Snapshots */

  @Override
  protected FluidStack createSnapshot() {
    return fluid;
  }

  @Override
  protected void readSnapshot(FluidStack snapshot) {
    fluid = snapshot;
  }

  @Override
  protected void onFinalCommit() {
    onContentsChanged();
  }


  /* NBT */

  /** Reads the fluid, also from tanks saved by 1.20.1, which hold the fluid keys directly */
  public void readFromNBT(HolderLookup.Provider registries, CompoundTag nbt) {
    //? if >=1.21.5 {
    /*setFluid(FluidStack.parseOptional(registries, LegacyData.upgradeTank(nbt).getCompoundOrEmpty(TAG_FLUID)));*/
    //?} else {
    setFluid(FluidStack.parseOptional(registries, LegacyData.upgradeTank(nbt).getCompound(TAG_FLUID)));
    //?}
  }

  /** Writes the fluid into the given tag */
  public CompoundTag writeToNBT(HolderLookup.Provider registries, CompoundTag nbt) {
    if (!fluid.isEmpty()) {
      nbt.put(TAG_FLUID, fluid.save(registries));
    }
    return nbt;
  }
}
