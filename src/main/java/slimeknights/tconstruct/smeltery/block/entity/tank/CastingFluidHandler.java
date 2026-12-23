package slimeknights.tconstruct.smeltery.block.entity.tank;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.library.fluid.TankStorage;
import slimeknights.tconstruct.library.utils.LegacyData;
import slimeknights.tconstruct.smeltery.block.entity.CastingBlockEntity;

import javax.annotation.Nullable;

@RequiredArgsConstructor
public class CastingFluidHandler extends SnapshotParticipant<CastingFluidHandler.Snapshot> implements TankStorage {
  private final CastingBlockEntity tile;
  /** Current fluid, never modified in place so it can be used as a snapshot */
  @Getter
  private FluidStack fluid = FluidStack.EMPTY;
  @Setter
  private int capacity = 0;
  private Fluid filter = Fluids.EMPTY;
  /** State before the outermost open transaction, used to apply side effects on final commit */
  @Nullable
  private Snapshot beforeTransaction;

  /** Replaces the stored fluid without triggering block entity updates */
  public void setFluid(FluidStack fluid) {
    this.fluid = fluid.isEmpty() ? FluidStack.EMPTY : fluid;
  }

  /** Checks if the given fluid is valid */
  public boolean isFluidValid(FluidStack stack) {
    return !stack.isEmpty() && (filter == Fluids.EMPTY || stack.getFluid() == filter);
  }

  /** Checks if the fluid is empty */
  public boolean isEmpty() {
    return fluid.isEmpty();
  }

  /** Gets the current capacity of this fluid handler */
  public int getCapacity() {
    if (capacity == 0) {
      return fluid.getAmount();
    }
    return capacity;
  }

  /** Resets the tank's filter, fluid and capacity */
  public void reset() {
    capacity = 0;
    fluid = FluidStack.EMPTY;
    filter = Fluids.EMPTY;
  }

  @Override
  public int fill(FluidStack resource, TransactionContext transaction) {
    if (resource.isEmpty() || !isFluidValid(resource)) {
      return 0;
    }

    // query capacity for a new casting recipe without side effects
    int targetCapacity = this.capacity;
    boolean init = filter == Fluids.EMPTY || this.capacity == 0;
    if (init) {
      targetCapacity = tile.getCastingCapacity(resource);
      if (targetCapacity <= 0) {
        return 0;
      }
    }

    // determine how much can be filled
    int filled;
    if (fluid.isEmpty()) {
      filled = Math.min(targetCapacity, resource.getAmount());
    } else {
      // safety: should never be false, but good to check
      if (!FluidStack.isSameFluidSameComponents(resource, fluid)) {
        return 0;
      }
      int space = targetCapacity - fluid.getAmount();
      filled = Math.min(space, resource.getAmount());
    }
    if (filled <= 0) {
      return 0;
    }

    updateSnapshots(transaction);
    if (init) {
      this.capacity = targetCapacity;
      this.filter = resource.getFluid();
    }
    this.fluid = resource.copyWithAmount(this.fluid.getAmount() + filled);
    return filled;
  }

  @Override
  public FluidStack drain(FluidStack resource, TransactionContext transaction) {
    if (resource.isEmpty() || !FluidStack.isSameFluidSameComponents(resource, fluid)) {
      return FluidStack.EMPTY;
    }
    return this.drain(resource.getAmount(), transaction);
  }

  @Override
  public FluidStack drain(int maxDrain, TransactionContext transaction) {
    int drained = Math.min(fluid.getAmount(), maxDrain);
    if (drained <= 0) {
      return FluidStack.EMPTY;
    }

    FluidStack stack = fluid.copyWithAmount(drained);
    updateSnapshots(transaction);
    int remaining = fluid.getAmount() - drained;
    if (remaining <= 0) {
      reset();
    } else {
      fluid = fluid.copyWithAmount(remaining);
    }
    return stack;
  }


  /* Snapshots */

  @Override
  protected Snapshot createSnapshot() {
    Snapshot snapshot = new Snapshot(fluid, capacity, filter);
    if (beforeTransaction == null) {
      beforeTransaction = snapshot;
    }
    return snapshot;
  }

  @Override
  protected void readSnapshot(Snapshot snapshot) {
    this.fluid = snapshot.fluid();
    this.capacity = snapshot.capacity();
    this.filter = snapshot.filter();
    if (snapshot == beforeTransaction) {
      beforeTransaction = null;
    }
  }

  @Override
  protected void onFinalCommit() {
    Snapshot before = beforeTransaction;
    beforeTransaction = null;
    if (before == null) {
      return;
    }
    if (fluid.isEmpty()) {
      if (!before.fluid().isEmpty()) {
        // since empty, assume the current recipe is invalid now
        // fixes some odd behavior with capacity and recipes going out of sync
        tile.reset();
      }
      return;
    }
    if (before.capacity() == 0 || before.filter() == Fluids.EMPTY) {
      tile.applyNewCasting(fluid);
    }
    tile.onContentsChanged();
  }

  /** Immutable snapshot of the casting tank state */
  protected record Snapshot(FluidStack fluid, int capacity, Fluid filter) {}


  /* Required */

  @Override
  public FluidStack getFluidInTank(int tank) {
    if (tank == 0) {
      return fluid;
    }
    return FluidStack.EMPTY;
  }

  @Override
  public int getTanks() {
    return 1;
  }

  @Override
  public int getTankCapacity(int tank) {
    return tank == 0 ? getCapacity() : 0;
  }

  /* Tag */
  private static final String TAG_FLUID = "fluid";
  private static final String TAG_FILTER = "filter";
  private static final String TAG_CAPACITY = "capacity";

  /** Reads the tank from Tag */
  public void readFromTag(HolderLookup.Provider lookupProvider, CompoundTag nbt) {
    capacity = nbt.getInt(TAG_CAPACITY);
    if (nbt.contains(TAG_FLUID, Tag.TAG_COMPOUND)) {
      setFluid(LegacyData.parseFluid(lookupProvider, nbt.getCompound(TAG_FLUID)));
    } else {
      fluid = FluidStack.EMPTY;
    }
    if (nbt.contains(TAG_FILTER, Tag.TAG_STRING)) {
      ResourceLocation id = ResourceLocation.tryParse(nbt.getString(TAG_FILTER));
      filter = id != null ? BuiltInRegistries.FLUID.get(id) : Fluids.EMPTY;
    } else {
      filter = Fluids.EMPTY;
    }
  }

  /** Write the tank to NBT */
  public CompoundTag writeToTag(HolderLookup.Provider lookupProvider, CompoundTag nbt) {
    nbt.putInt(TAG_CAPACITY, capacity);
    if (!fluid.isEmpty()) {
      nbt.put(TAG_FLUID, fluid.save(lookupProvider));
    }
    if (filter != Fluids.EMPTY) {
      nbt.putString(TAG_FILTER, BuiltInRegistries.FLUID.getKey(filter).toString());
    }
    return nbt;
  }
}
