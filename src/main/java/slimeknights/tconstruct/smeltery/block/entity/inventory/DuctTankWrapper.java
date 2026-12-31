package slimeknights.tconstruct.smeltery.block.entity.inventory;

import com.google.common.collect.Iterators;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.FilteringStorage;
import slimeknights.mantle.fluid.FluidStack;

import java.util.Iterator;

/** Fluid storage wrapper for the duct that only permits inserting and extracting the filtered fluid */
public class DuctTankWrapper extends FilteringStorage<FluidVariant> {
  private final DuctItemHandler itemHandler;
  private long filterVersion = 0;

  public DuctTankWrapper(Storage<FluidVariant> parent, DuctItemHandler itemHandler) {
    super(parent);
    this.itemHandler = itemHandler;
    itemHandler.addListener(this, self -> self.filterVersion++);
  }

  private boolean matches(FluidVariant resource) {
    if (resource.isBlank()) {
      return false;
    }
    FluidStack filter = itemHandler.getFluid();
    return !filter.isEmpty() && filter.toVariant().equals(resource);
  }

  @Override
  protected boolean canInsert(FluidVariant resource) {
    return matches(resource);
  }

  @Override
  protected boolean canExtract(FluidVariant resource) {
    return matches(resource);
  }

  @Override
  public Iterator<StorageView<FluidVariant>> iterator(/*? if <1.19 {*//*net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction*//*?}*/) {
    FluidStack filter = itemHandler.getFluid();
    if (filter.isEmpty()) {
      return Iterators.filter(super.iterator(/*? if <1.19 {*//*transaction*//*?}*/), StorageView::isResourceBlank);
    }
    FluidVariant filterVariant = filter.toVariant();
    return Iterators.filter(super.iterator(/*? if <1.19 {*//*transaction*//*?}*/), view -> view.isResourceBlank() || filterVariant.equals(view.getResource()));
  }

  @Override
  public long getVersion() {
    return 31 * super.getVersion() + filterVersion;
  }
}
