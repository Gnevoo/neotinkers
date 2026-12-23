package slimeknights.tconstruct.smeltery.block.entity.tank;

import lombok.Getter;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import slimeknights.mantle.block.entity.MantleBlockEntity;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.fluid.IMultitankListChange;
import slimeknights.tconstruct.library.fluid.TankStorage;
import slimeknights.tconstruct.library.utils.LegacyData;
import slimeknights.tconstruct.library.utils.WeakListenerList;
import slimeknights.tconstruct.smeltery.block.entity.tank.ISmelteryTankHandler.FluidChange;
import slimeknights.tconstruct.smeltery.network.SmelteryTankUpdatePacket;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Fluid storage implementation for the smeltery
 */
public class SmelteryTank<T extends MantleBlockEntity & ISmelteryTankHandler> extends SnapshotParticipant<SmelteryTank.Snapshot> implements TankStorage, IMultitankListChange {
  private final T parent;
  /** Fluids actually contained in the tank; entries are never modified in place */
  @Getter
  private final List<FluidStack> fluids;
  /** Maximum capacity of the smeltery */
  private int capacity;
  /** Current amount of fluid in the tank */
  @Getter
  private int contained;
  /** Listener for the tank list changing */
  private final WeakListenerList tankListChange = new WeakListenerList();
  /** State before the outermost open transaction, used to compute notifications on final commit */
  @Nullable
  private Snapshot beforeTransaction;

  public SmelteryTank(T parent) {
    fluids = new ArrayList<>();
    capacity = 0;
    contained = 0;
    this.parent = parent;
  }

  /**
   * Called when the fluids change to sync to client
   */
  public void syncFluids() {
    Level world = parent.getLevel();
    if (world != null && !world.isClientSide) {
      BlockPos pos = parent.getBlockPos();
      TinkerNetwork.getInstance().sendToClientsAround(new SmelteryTankUpdatePacket(pos, fluids), world, pos);
    }
  }


  /* Capacity and space */

  /**
   * Updates the maximum tank capacity
   * @param maxCapacity  New max capacity
   */
  public void setCapacity(int maxCapacity) {
    this.capacity = maxCapacity;
  }

  /**
   * Gets the maximum amount of space in the smeltery tank
   * @return  Tank capacity
   */
  public int getCapacity() {
    return capacity;
  }

  /**
   * Gets the amount of empty space in the tank
   * @return  Remaining space in the tank
   */
  public int getRemainingSpace() {
    if (contained >= capacity) {
      return 0;
    }
    return capacity - contained;
  }

  /** Sums the amounts of all fluids in the list */
  private static int sumAmounts(List<FluidStack> list) {
    int total = 0;
    for (FluidStack fluid : list) {
      total += fluid.getAmount();
    }
    return total;
  }

  /** Finds the matching fluid in the list, or null if absent */
  @Nullable
  private static FluidStack findFluid(List<FluidStack> list, FluidStack target) {
    for (FluidStack fluid : list) {
      if (FluidStack.isSameFluidSameComponents(fluid, target)) {
        return fluid;
      }
    }
    return null;
  }


  /* Fluids */

  @Override
  public int getTanks() {
    if (contained < capacity) {
      return fluids.size() + 1;
    }
    return fluids.size();
  }

  @Override
  public FluidStack getFluidInTank(int tank) {
    if (tank < 0 || tank >= fluids.size()) {
      return FluidStack.EMPTY;
    }
    return fluids.get(tank);
  }

  @Override
  public int getTankCapacity(int tank) {
    if (tank < 0 || tank > fluids.size()) {
      return 0;
    }
    int remaining = getRemainingSpace();
    // index of the tank size means the "empty" segment
    if (tank == fluids.size()) {
      return remaining;
    }
    // any valid index, return the amount contained and the extra space
    return fluids.get(tank).getAmount() + remaining;
  }

  /**
   * Moves the fluid with the passed index to the beginning/bottom of the fluid tank stack
   * @param index  Index to move
   */
  public void moveFluidToBottom(int index) {
    if (index >= 0 && index < fluids.size()) {
      FluidStack fluid = fluids.remove(index);
      fluids.add(0, fluid);
      parent.notifyFluidsChanged(FluidChange.CHANGED, FluidStack.EMPTY);
      tankListChange.run();
    }
  }


  /* Filling and draining */

  @Override
  public int fill(FluidStack resource, TransactionContext transaction) {
    // if full or nothing being filled, do nothing
    if (contained >= capacity || resource.isEmpty()) {
      return 0;
    }

    // determine how much we can fill
    int usable = Math.min(capacity - contained, resource.getAmount());
    // could be negative if the smeltery size changes then you try filling it
    if (usable <= 0) {
      return 0;
    }

    updateSnapshots(transaction);
    contained += usable;

    // check if we already have the given liquid
    for (int i = 0; i < fluids.size(); i++) {
      FluidStack fluid = fluids.get(i);
      if (FluidStack.isSameFluidSameComponents(fluid, resource)) {
        // replace with a copy so snapshots are never mutated
        fluids.set(i, fluid.copyWithAmount(fluid.getAmount() + usable));
        return usable;
      }
    }

    // not present yet, add it
    fluids.add(resource.copyWithAmount(usable));
    return usable;
  }

  /** Drains up to maxDrain millibuckets from the fluid at the given index */
  private FluidStack drainIndex(int index, int maxDrain, TransactionContext transaction) {
    FluidStack fluid = fluids.get(index);
    int drainable = Math.min(maxDrain, fluid.getAmount());
    if (drainable <= 0) {
      return FluidStack.EMPTY;
    }
    updateSnapshots(transaction);
    contained -= drainable;
    int remaining = fluid.getAmount() - drainable;
    if (remaining <= 0) {
      fluids.remove(index);
    } else {
      fluids.set(index, fluid.copyWithAmount(remaining));
    }
    return fluid.copyWithAmount(drainable);
  }

  @Override
  public FluidStack drain(int maxDrain, TransactionContext transaction) {
    if (maxDrain <= 0 || fluids.isEmpty()) {
      return FluidStack.EMPTY;
    }
    return drainIndex(0, maxDrain, transaction);
  }

  @Override
  public FluidStack drain(FluidStack resource, TransactionContext transaction) {
    if (resource.isEmpty()) {
      return FluidStack.EMPTY;
    }
    for (int i = 0; i < fluids.size(); i++) {
      if (FluidStack.isSameFluidSameComponents(fluids.get(i), resource)) {
        return drainIndex(i, resource.getAmount(), transaction);
      }
    }
    return FluidStack.EMPTY;
  }


  /* Snapshots */

  @Override
  protected Snapshot createSnapshot() {
    Snapshot snapshot = new Snapshot(List.copyOf(fluids));
    if (beforeTransaction == null) {
      beforeTransaction = snapshot;
    }
    return snapshot;
  }

  @Override
  protected void readSnapshot(Snapshot snapshot) {
    fluids.clear();
    fluids.addAll(snapshot.fluids());
    contained = sumAmounts(snapshot.fluids());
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
    List<FluidStack> oldFluids = before.fluids();
    boolean listChanged = false;
    for (FluidStack oldFluid : oldFluids) {
      FluidStack current = findFluid(fluids, oldFluid);
      if (current == null) {
        parent.notifyFluidsChanged(FluidChange.REMOVED, oldFluid);
        listChanged = true;
      } else if (current.getAmount() != oldFluid.getAmount()) {
        parent.notifyFluidsChanged(FluidChange.CHANGED, current);
      }
    }
    for (FluidStack newFluid : fluids) {
      if (findFluid(oldFluids, newFluid) == null) {
        parent.notifyFluidsChanged(FluidChange.ADDED, newFluid);
        listChanged = true;
      }
    }
    boolean wasFull = sumAmounts(oldFluids) >= capacity;
    boolean isFull = contained >= capacity;
    if (listChanged || wasFull != isFull) {
      tankListChange.run();
    }
  }

  /** Immutable snapshot of the fluids list */
  protected record Snapshot(List<FluidStack> fluids) {}


  /* Saving and loading */

  private static final String TAG_FLUIDS = "fluids";
  private static final String TAG_CAPACITY = "capacity";

  /**
   * Updates fluids in the tank, typically from a packet
   * @param fluids  List of fluids
   */
  public void setFluids(List<FluidStack> fluids) {
    FluidStack oldFirst = getFluidInTank(0);
    this.fluids.clear();
    for (FluidStack fluid : fluids) {
      if (!fluid.isEmpty()) {
        this.fluids.add(fluid.copy());
      }
    }
    contained = sumAmounts(this.fluids);
    FluidStack newFirst = getFluidInTank(0);
    if (!FluidStack.isSameFluidSameComponents(oldFirst, newFirst)) {
      parent.notifyFluidsChanged(FluidChange.ORDER_CHANGED, newFirst);
      tankListChange.run();
    }
  }

  /** Writes the tank to NBT */
  public CompoundTag write(HolderLookup.Provider lookupProvider, CompoundTag nbt) {
    ListTag list = new ListTag();
    for (FluidStack liquid : fluids) {
      list.add(liquid.save(lookupProvider));
    }
    nbt.put(TAG_FLUIDS, list);
    nbt.putInt(TAG_CAPACITY, capacity);
    return nbt;
  }

  /** Reads the tank from NBT */
  public void read(HolderLookup.Provider lookupProvider, CompoundTag tag) {
    ListTag list = tag.getList(TAG_FLUIDS, Tag.TAG_COMPOUND);
    fluids.clear();
    contained = 0;
    for (int i = 0; i < list.size(); i++) {
      CompoundTag fluidTag = list.getCompound(i);
      FluidStack fluid = LegacyData.parseFluid(lookupProvider, fluidTag);
      if (!fluid.isEmpty()) {
        fluids.add(fluid);
        contained += fluid.getAmount();
      }
    }
    capacity = tag.getInt(TAG_CAPACITY);
  }


  /* Listeners */

  @Override
  public <TE> void addTankListListener(TE parent, Consumer<TE> listener) {
    tankListChange.addListener(parent, listener);
  }

  @Override
  public void removeTankListListeners(Object parent) {
    tankListChange.removeListeners(parent);
  }
}
