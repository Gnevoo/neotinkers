package slimeknights.tconstruct.smeltery.block.entity.module;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.entity.BlockEntity;
import slimeknights.mantle.block.entity.MantleBlockEntity;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.fluid.FluidTransferHelper;
import slimeknights.tconstruct.library.fluid.TankStorage;
import slimeknights.tconstruct.library.utils.TagUtil;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Fuel module that supports multiple tanks, selecting just one for the fuel result */
public class MultitankFuelModule extends FuelModule implements TankStorage {
  /** Block position that will never be valid in world, used for sync */
  private static final BlockPos NULL_POS = new BlockPos(0, Short.MIN_VALUE, 0);

  /** Supplier for the list of valid tank positions */
  private final Supplier<List<BlockPos>> tankSupplier;
  /** Position of the last fluid storage */
  private BlockPos lastPos = NULL_POS;

  /** Map of all tank storages at each relevant position. Used for fast switching between storages, notably in the UI */
  private Map<BlockPos,Storage<FluidVariant>> tankHandlers;

  public MultitankFuelModule(MantleBlockEntity parent, Supplier<List<BlockPos>> tankSupplier) {
    super(parent);
    this.tankSupplier = tankSupplier;
  }

  /** Resets just the active fluid storage reference */
  private void clearLastListener() {
    super.resetHandler(null);
  }

  @Override
  protected void resetHandler(@Nullable Storage<FluidVariant> source) {
    if (source == null || source == fluidHandler) {
      this.lastPos = NULL_POS;
    }
    super.resetHandler(source);
  }

  /** Called on structure rebuild to clear the cached tank storages */
  public void clearFluidListeners() {
    tankHandlers = null;
    invalidateHandlerCaches();
    // drop the active fluid storage without clearing lastPos so the client fuel gauge keeps its tank position across structure re-checks
    clearLastListener();
  }

  /** Called on servant load to ensure the storage is present in the cache */
  public void ensureTankPresent(BlockEntity be) {
    BlockPos pos = be.getBlockPos();
    if (tankHandlers != null && !tankHandlers.containsKey(pos)) {
      Storage<FluidVariant> handler = getHandlerAt(pos);
      if (handler != null) {
        tankHandlers.put(pos, handler);
      }
    }
  }

  /** Gets the map from position to fluid storage, rebuilding when any tank position is missing */
  private Map<BlockPos,Storage<FluidVariant>> getTankHandlers() {
    List<BlockPos> positions = tankSupplier.get();
    if (tankHandlers == null || tankHandlers.size() != positions.size()) {
      Map<BlockPos,Storage<FluidVariant>> handlers = new LinkedHashMap<>();
      for (BlockPos pos : positions) {
        Storage<FluidVariant> handler = getHandlerAt(pos);
        if (handler != null) {
          handlers.put(pos, handler);
        }
      }
      tankHandlers = handlers;
    }
    return tankHandlers;
  }


  /* Fuel finding */

  /**
   * Tries to consume fuel from the given position
   * @param pos  Position
   * @return   Temperature of the consumed fuel, 0 if none found
   */
  private int tryFuelPosition(BlockPos pos, boolean consume) {
    Storage<FluidVariant> tankCap = getTankHandlers().get(pos);
    if (tankCap != null) {
      // if we find a valid storage, try to consume fuel from it
      int temperature = tryLiquidFuel(tankCap, consume);
      if (temperature > 0) {
        clearLastListener();
        fluidHandler = tankCap;
        lastPos = pos;
        return temperature;
      }
    }
    return 0;
  }

  /**
   * Attempts to consume fuel from one of the tanks
   * @return  temperature of the found fluid, 0 if none
   */
  @Override
  public int findFuel(boolean consume) {
    // only fetch a storage if we haven't done so
    if (fluidHandler != null) {
      int temperature = tryLiquidFuel(fluidHandler, consume);
      if (temperature > 0) {
        return temperature;
      }
    } else if (lastPos != NULL_POS) {
      // if no storage, try to find one at the last position
      int posTemp = tryFuelPosition(lastPos, consume);
      if (posTemp > 0) {
        return posTemp;
      }
    }

    // find a new storage among our tanks
    for (BlockPos pos : tankSupplier.get()) {
      // already checked the last position above, no reason to try again
      if (!pos.equals(lastPos)) {
        int posTemp = tryFuelPosition(pos, consume);
        if (posTemp > 0) {
          return posTemp;
        }
      }
    }

    // no storage found, tell client of the lack of fuel
    if (consume) {
      temperature = 0;
      rate = 0;
    }
    return 0;
  }


  /* NBT */
  private static final String TAG_LAST_FUEL = "last_fuel";

  @Override
  public void readFromTag(CompoundTag nbt) {
    super.readFromTag(nbt);
    // reads the int array written by writeBlockPos, or the compound saved by 1.20.1 worlds
    BlockPos pos = TagUtil.readOptionalPos(nbt, TAG_LAST_FUEL, parent.getBlockPos());
    if (pos != null) {
      lastPos = pos;
    }
  }

  @Override
  public CompoundTag writeToTag(CompoundTag nbt) {
    nbt = super.writeToTag(nbt);
    if (lastPos != NULL_POS) {
      //? if >=1.21.5 {
      /*BlockPos base = parent.getBlockPos();
      nbt.putIntArray(TAG_LAST_FUEL, new int[]{lastPos.getX() - base.getX(), lastPos.getY() - base.getY(), lastPos.getZ() - base.getZ()});
      *///?} else {
      nbt.put(TAG_LAST_FUEL, NbtUtils.writeBlockPos(lastPos.subtract(parent.getBlockPos())));
      //?}
    }
    return nbt;
  }


  /* UI syncing */
  private static final int LAST_X = 4;
  private static final int LAST_Y = 5;
  private static final int LAST_Z = 6;

  @Override
  public int getCount() {
    return 7;
  }

  @Override
  public int get(int index) {
    return switch (index) {
      case LAST_X -> lastPos.getX();
      case LAST_Y -> lastPos.getY();
      case LAST_Z -> lastPos.getZ();
      default -> super.get(index);
    };
  }

  @Override
  public void set(int index, int value) {
    if (LAST_X <= index && index <= LAST_Z) {
      switch (index) {
        case LAST_X -> lastPos = new BlockPos(value, lastPos.getY(), lastPos.getZ());
        case LAST_Y -> lastPos = new BlockPos(lastPos.getX(), value, lastPos.getZ());
        case LAST_Z -> lastPos = new BlockPos(lastPos.getX(), lastPos.getY(), value);
      }
      clearLastListener();
    } else {
      super.set(index, value);
    }
  }

  @Override
  public FuelInfo getFuelInfo() {
    // fetch the primary fuel storage, the tank we last pulled fuel from
    // Y of big negative is how the UI syncs null, meaning we have not yet consumed fuel
    Map<BlockPos,Storage<FluidVariant>> handlers = getTankHandlers();
    fluidHandler = lastPos.getY() != NULL_POS.getY() ? handlers.get(lastPos) : null;

    // promote the first tank holding a valid fuel fluid if none is selected or the last tank is empty
    if (fluidHandler == null || getFirstFluid(fluidHandler).isEmpty()) {
      for (Storage<FluidVariant> handler : handlers.values()) {
        FluidStack fluid = getFirstFluid(handler);
        if (!fluid.isEmpty() && findRecipe(fluid.getFluid()) != null) {
          fluidHandler = handler;
          break;
        }
      }
      // no tank currently holds fuel: fall back to the first structural tank
      if (fluidHandler == null) {
        List<BlockPos> positions = tankSupplier.get();
        if (positions.isEmpty()) {
          return FuelInfo.EMPTY;
        }
        fluidHandler = handlers.get(positions.get(0));
      }
    }

    // determine what fluid we have and how many other fluids we have
    FuelInfo info = super.getFuelInfo();
    // add extra fluid display
    if (!info.isEmpty()) {
      // add display info from each storage
      FluidStack currentFuel = info.getFluid();
      for (Storage<FluidVariant> handler : handlers.values()) {
        // skip the main tank, the info above is already its contents
        if (handler != fluidHandler) {
          // sum if empty (more capacity) or the same fluid (more amount and capacity)
          FluidStack fluid = getFirstFluid(handler);
          if (fluid.isEmpty()) {
            info.add(0, getFirstCapacity(handler));
          } else if (FluidStack.isSameFluidSameComponents(currentFuel, fluid)) {
            info.add(fluid.getAmount(), getFirstCapacity(handler));
          }
        }
      }
    }

    return info;
  }


  /* Fluid storage */

  /** Gets the most recently used fluid */
  public FluidStack getLastFluid() {
    if (fluidHandler != null) {
      return getFirstFluid(fluidHandler);
    }
    BlockPos pos;
    if (lastPos.getY() != NULL_POS.getY()) {
      pos = lastPos;
    } else {
      List<BlockPos> positions = tankSupplier.get();
      if (!positions.isEmpty()) {
        pos = positions.get(0);
      } else {
        return FluidStack.EMPTY;
      }
    }
    return getFirstFluid(getTankHandlers().getOrDefault(pos, Storage.empty()));
  }

  @Override
  public int getTanks() {
    return tankSupplier.get().size();
  }

  /** Gets the tank at the given index */
  private Storage<FluidVariant> getTank(int tank) {
    if (tank >= 0) {
      List<BlockPos> positions = tankSupplier.get();
      if (tank < positions.size()) {
        return getTankHandlers().getOrDefault(positions.get(tank), Storage.empty());
      }
    }
    return Storage.empty();
  }

  @Override
  public FluidStack getFluidInTank(int tank) {
    return getFirstFluid(getTank(tank));
  }

  @Override
  public int getTankCapacity(int tank) {
    return getFirstCapacity(getTank(tank));
  }

  @Override
  public int fill(FluidStack resource, TransactionContext transaction) {
    if (resource.isEmpty()) {
      return 0;
    }
    int totalFilled = 0;
    FluidStack remaining = resource;
    // try each storage in consistent order
    for (Storage<FluidVariant> handler : getTankHandlers().values()) {
      int filled = FluidTransferHelper.fill(handler, remaining, transaction);
      if (filled > 0) {
        totalFilled += filled;
        if (filled >= remaining.getAmount()) {
          break;
        }
        if (totalFilled == filled) {
          remaining = remaining.copyWithAmount(remaining.getAmount() - filled);
        } else {
          remaining.shrink(filled);
        }
      }
    }
    return totalFilled;
  }

  @Override
  public FluidStack drain(FluidStack resource, TransactionContext transaction) {
    if (resource.isEmpty()) {
      return FluidStack.EMPTY;
    }
    FluidStack drainedSoFar = FluidStack.EMPTY;
    FluidStack remaining = resource;
    // try each storage in consistent order
    for (Storage<FluidVariant> handler : getTankHandlers().values()) {
      FluidStack drained = FluidTransferHelper.drain(handler, remaining, transaction);
      if (!drained.isEmpty()) {
        if (drainedSoFar.isEmpty()) {
          drainedSoFar = drained;
          if (drained.getAmount() >= remaining.getAmount()) {
            break;
          }
          remaining = remaining.copyWithAmount(remaining.getAmount() - drained.getAmount());
        } else {
          drainedSoFar.grow(drained.getAmount());
          remaining.shrink(drained.getAmount());
          if (remaining.isEmpty()) {
            break;
          }
        }
      }
    }
    return drainedSoFar;
  }

  @Override
  public FluidStack drain(int maxDrain, TransactionContext transaction) {
    if (maxDrain <= 0) {
      return FluidStack.EMPTY;
    }
    FluidStack drainedSoFar = FluidStack.EMPTY;
    FluidStack toDrain = FluidStack.EMPTY;
    // try each storage in consistent order
    for (Storage<FluidVariant> handler : getTankHandlers().values()) {
      if (toDrain.isEmpty()) {
        FluidStack available = FluidTransferHelper.getDrainable(handler, transaction);
        if (!available.isEmpty()) {
          available.limitSize(maxDrain);
          FluidStack drained = FluidTransferHelper.drain(handler, available, transaction);
          if (!drained.isEmpty()) {
            drainedSoFar = drained;
            if (drained.getAmount() >= maxDrain) {
              break;
            }
            toDrain = drained.copyWithAmount(maxDrain - drained.getAmount());
          }
        }
      } else {
        FluidStack drained = FluidTransferHelper.drain(handler, toDrain, transaction);
        if (!drained.isEmpty()) {
          drainedSoFar.grow(drained.getAmount());
          toDrain.shrink(drained.getAmount());
          if (toDrain.isEmpty()) {
            break;
          }
        }
      }
    }
    return drainedSoFar;
  }
}
