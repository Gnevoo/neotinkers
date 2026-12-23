package slimeknights.tconstruct.smeltery.block.entity.module.alloying;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiCache;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import slimeknights.mantle.block.entity.MantleBlockEntity;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.fluid.FluidTransferHelper;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.fluid.FluidAction;
import slimeknights.tconstruct.library.fluid.ReadOnlyTankStorage;
import slimeknights.tconstruct.library.fluid.TankStorage;
import slimeknights.tconstruct.library.recipe.alloying.IMutableAlloyTank;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Alloy tank that takes inputs from neighboring blocks
 */
@RequiredArgsConstructor
public class MixerAlloyTank implements IMutableAlloyTank {
  // parameters
  /** Handler parent */
  private final MantleBlockEntity parent;
  /** Tank for outputs */
  private final TankStorage outputTank;

  /** Current temperature. Provided as a getter and setter as there are a few contexts with different source for temperature */
  @Getter
  @Setter
  private int temperature = 0;

  // side tank cache
  /** Cache of present fluid storages for each of the sides; absent key with present {@link #checked} entry means no storage */
  private final Map<Direction,Storage<FluidVariant>> inputs = new EnumMap<>(Direction.class);
  /** Server-side lookup caches for neighboring fluid storages */
  private final Map<Direction,BlockApiCache<Storage<FluidVariant>,Direction>> serverCaches = new EnumMap<>(Direction.class);
  /** Set of sides already queried since the last refresh, so we can distinguish "no storage" from "not yet fetched" */
  private final Set<Direction> checked = EnumSet.noneOf(Direction.class);
  /** Indexed list of neighboring tanks */
  @Nullable
  private List<Storage<FluidVariant>> indexedList = null;

  // state
  /** If true, tanks are marked for refresh later */
  private boolean needsRefresh = true;
  /** Number of currently held tanks */
  private int currentTanks = 0;

  @Override
  public int getTanks() {
    checkTanks();
    return currentTanks;
  }

  /** Gets the indexed list of neighboring fluid storages */
  private List<Storage<FluidVariant>> indexTanks() {
    // convert map into indexed list of fluid storages, will be cleared next time a side updates
    if (indexedList == null) {
      indexedList = new ArrayList<>(currentTanks);
      if (currentTanks > 0) {
        for (Direction direction : Direction.values()) {
          if (direction != Direction.DOWN) {
            Storage<FluidVariant> handler = inputs.get(direction);
            if (handler != null) {
              indexedList.add(handler);
            }
          }
        }
      }
    }
    return indexedList;
  }

  /** Gets the fluid storage for the given tank index, or null if out of bounds */
  @Nullable
  public Storage<FluidVariant> getInputStorage(int tank) {
    checkTanks();
    if (tank >= currentTanks || tank < 0) {
      return null;
    }
    return indexTanks().get(tank);
  }

  /** Gets the tank view for the given tank index, for GUI display */
  public TankStorage getFluidHandler(int tank) {
    return ReadOnlyTankStorage.of(getInputStorage(tank));
  }

  @Override
  public FluidStack getFluidInTank(int tank) {
    Storage<FluidVariant> storage = getInputStorage(tank);
    if (storage == null) {
      return FluidStack.EMPTY;
    }
    // get the first fluid from the proper tank, we do not support multiple fluids on a side
    if (storage instanceof TankStorage tankStorage) {
      return tankStorage.getFluidInTank(0);
    }
    for (StorageView<FluidVariant> view : storage) {
      return FluidStack.of(view.getResource(), FluidStack.fromDroplets(view.getAmount()));
    }
    return FluidStack.EMPTY;
  }

  @Override
  public FluidStack drain(int tank, FluidStack fluidStack) {
    Storage<FluidVariant> storage = getInputStorage(tank);
    if (storage == null) {
      return FluidStack.EMPTY;
    }
    return FluidTransferHelper.drain(storage, fluidStack, null);
  }

  @Override
  public boolean canFit(FluidStack fluid, int removed) {
    checkTanks();
    return outputTank.fill(fluid, FluidAction.SIMULATE) == fluid.getAmount();
  }

  @Override
  public int fill(FluidStack fluidStack) {
    return outputTank.fill(fluidStack, FluidAction.EXECUTE);
  }

  /**
   * Refreshes the cached tanks if needed
   * After calling this method, all five tank sides will have been fetched
   */
  private void checkTanks() {
    // need world to do anything
    Level world = parent.getLevel();
    if (world == null) {
      return;
    }
    if (needsRefresh) {
      for (Direction direction : Direction.values()) {
        // update each direction we are missing
        if (direction != Direction.DOWN && !checked.contains(direction)) {
          BlockPos target = parent.getBlockPos().relative(direction);
          // limit by blocks as that gives the modpack more control, say they want to allow only scorched tanks
          if (world.getBlockState(target).is(TinkerTags.Blocks.ALLOYER_TANKS)) {
            Storage<FluidVariant> storage;
            if (world instanceof ServerLevel serverLevel) {
              storage = serverCaches.computeIfAbsent(direction, d -> BlockApiCache.create(FluidStorage.SIDED, serverLevel, target))
                                    .find(direction.getOpposite());
            } else {
              storage = FluidStorage.SIDED.find(world, target, direction.getOpposite());
            }
            checked.add(direction);
            if (storage != null) {
              inputs.put(direction, storage);
              currentTanks++;
            }
          }
        }
      }
      needsRefresh = false;
    }
  }

  /**
   * Called on block update to mark that a direction needs updates
   * @param direction  Side updating
   * @param checkInput Kept for API compatibility; tank count is updated when a cached input is removed
   */
  public void refresh(Direction direction, boolean checkInput) {
    if (direction == Direction.DOWN) {
      return;
    }
    if (inputs.remove(direction) != null) {
      currentTanks--;
    }
    checked.remove(direction);
    serverCaches.remove(direction);
    needsRefresh = true;
    indexedList = null;
  }
}
