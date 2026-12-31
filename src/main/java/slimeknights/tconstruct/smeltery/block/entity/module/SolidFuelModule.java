package slimeknights.tconstruct.smeltery.block.entity.module;

import net.fabricmc.fabric.api.lookup.v1.block.BlockApiCache;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.mantle.block.entity.MantleBlockEntity;
import slimeknights.tconstruct.library.recipe.fuel.MeltingFuel;
import slimeknights.tconstruct.library.recipe.fuel.MeltingFuelLookup;

import javax.annotation.Nullable;

/** Fuel module variant that supports both item and fluid fuels. Only supports a single fluid position which should not change. */
public class SolidFuelModule extends FuelModule {
  /** Location of the fuel tank */
  private final BlockPos fuelPos;
  /** Server-side cache of the item storage at the fuel position */
  @Nullable
  private BlockApiCache<Storage<ItemVariant>,Direction> itemHandlerCache;

  public SolidFuelModule(MantleBlockEntity parent, BlockPos fuelPos) {
    super(parent);
    this.fuelPos = fuelPos;
  }


  /* Storage resolution */

  /** Resolves the fluid storage at the fuel position */
  @Nullable
  private Storage<FluidVariant> getFluidHandler() {
    fluidHandler = getHandlerAt(fuelPos);
    return fluidHandler;
  }

  /** Resolves the item storage at the fuel position */
  @Nullable
  private Storage<ItemVariant> getItemHandler() {
    Level level = getLevel();
    if (level instanceof ServerLevel serverLevel) {
      if (itemHandlerCache == null) {
        itemHandlerCache = BlockApiCache.create(ItemStorage.SIDED, serverLevel, fuelPos);
      }
      return itemHandlerCache.find(null);
    }
    return ItemStorage.SIDED.find(level, fuelPos, null);
  }


  /* Fuel updating */

  /**
   * Tries to consume fuel from the given item storage
   * @param handler  Storage to consume fuel from
   * @return   Temperature of the consumed fuel, 0 if none found
   */
  private int trySolidFuel(Storage<ItemVariant> handler, boolean consume) {
    for (StorageView<ItemVariant> view : handler.nonEmptyViews()) {
      ItemVariant variant = view.getResource();
      int time = SolidFuels.getBurnTime(variant.getItem(), getLevel()) / 4;
      if (time > 0) {
        MeltingFuel solid = MeltingFuelLookup.getSolid();
        if (consume) {
          ItemStack toDrop = ItemStack.EMPTY;
          try (Transaction transaction = Transaction.openOuter()) {
            if (view.extract(variant, 1, transaction) != 1) {
              continue;
            }
            ItemStack remainder = variant.toStack().getRecipeRemainder();
            if (!remainder.isEmpty()) {
              long inserted = handler.insert(ItemVariant.of(remainder), remainder.getCount(), transaction);
              if (inserted < remainder.getCount()) {
                toDrop = remainder.copyWithCount(remainder.getCount() - (int) inserted);
              }
            }
            transaction.commit();
          }
          fuel += time;
          fuelQuality = time;
          temperature = solid.getTemperature();
          rate = solid.getRate();
          parent.setChangedFast();
          // if we could not insert the remainder back, spit it on the ground
          if (!toDrop.isEmpty()) {
            Level world = getLevel();
            double x = (world.random.nextFloat() * 0.5F) + 0.25D;
            double y = (world.random.nextFloat() * 0.5F) + 0.25D;
            double z = (world.random.nextFloat() * 0.5F) + 0.25D;
            ItemEntity itementity = new ItemEntity(world, fuelPos.getX() + x, fuelPos.getY() + y, fuelPos.getZ() + z, toDrop);
            itementity.setDefaultPickUpDelay();
            world.addFreshEntity(itementity);
          }
          return solid.getTemperature();
        } else {
          // the method of the API for this changed its parameters, so older versions do not have it
          try (Transaction transaction = Transaction.openOuter()) {
            if (view.extract(variant, 1, transaction) == 1) {
              return solid.getTemperature();
            }
          }
        }
      }
    }
    return 0;
  }

  @Override
  public int findFuel(boolean consume) {
    // prioritize liquid fuel - it usually goes hotter
    int temperature = 0;
    Storage<FluidVariant> fluidHandler = getFluidHandler();
    if (fluidHandler != null) {
      temperature = tryLiquidFuel(fluidHandler, consume);
    }
    // next, try solid fuel
    if (temperature == 0) {
      Storage<ItemVariant> itemHandler = getItemHandler();
      if (itemHandler != null) {
        temperature = trySolidFuel(itemHandler, consume);
      }
    }
    // no handler found, tell client of the lack of fuel
    if (temperature == 0 && consume) {
      this.temperature = 0;
      this.rate = 0;
    }
    return temperature;
  }


  /* UI Syncing */

  @Override
  public FuelInfo getFuelInfo() {
    getFluidHandler();

    FuelInfo info = super.getFuelInfo();
    if (info.isEmpty() && getItemHandler() != null) {
      return FuelInfo.ITEM;
    }
    return info;
  }


  /* Fluid storage */

  /** Gets the fluid storage for proxy */
  public Storage<FluidVariant> getTank() {
    Storage<FluidVariant> fluidHandler = getFluidHandler();
    if (fluidHandler != null) {
      return fluidHandler;
    }
    return Storage.empty();
  }
}
