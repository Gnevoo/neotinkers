package slimeknights.tconstruct.smeltery.block.entity.tank;

import slimeknights.mantle.fluid.FluidStack;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.item.base.SingleStackStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.mantle.block.entity.MantleBlockEntity;
import slimeknights.mantle.inventory.SingleItemContainer;
import slimeknights.mantle.util.RegistryHelper;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.network.InventorySlotSyncPacket;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.fluid.IFluidTankUpdater;

import java.util.Iterator;

/** Fluid storage that proxies to the stored item's fluid storage */
//? if >=1.21.5 {
/*// 1.21.5: Container is Iterable, so this class can no longer also be a Storage; the fluid storage is exposed via getFluidStorage
public class ProxyItemTank<T extends MantleBlockEntity & IFluidTankUpdater> extends SingleItemContainer<T> {
*///?} else {
public class ProxyItemTank<T extends MantleBlockEntity & IFluidTankUpdater> extends SingleItemContainer<T> implements Storage<FluidVariant> {
//?}
  /** True while updating the stored stack inside a transaction before final commit */
  private boolean suppressNotify = false;

  /** Slot backing the container context for the stored item's fluid storage */
  private final SingleStackStorage itemSlot = new SingleStackStorage() {
    @Override
    protected ItemStack getStack() {
      return ProxyItemTank.this.getStack();
    }

    @Override
    protected void setStack(ItemStack stack) {
      suppressNotify = true;
      try {
        ProxyItemTank.super.setStack(stack.isEmpty() ? ItemStack.EMPTY : stack);
      } finally {
        suppressNotify = false;
      }
    }

    @Override
    protected int getCapacity(ItemVariant itemVariant) {
      return Math.min(super.getCapacity(itemVariant), getMaxStackSize());
    }

    @Override
    protected void onFinalCommit() {
      ProxyItemTank.super.setChanged();
      syncContents();
    }
  };
  private final ContainerItemContext itemContext = ContainerItemContext.ofSingleSlot(itemSlot);

  public ProxyItemTank(T parent) {
    super(parent, 1);
  }

  @SuppressWarnings("deprecation")
  @Override
  protected boolean isItemValid(ItemStack stack) {
    // can only store items that provide a fluid storage, though allow blacklist in case something is broken
    // blacklist is mostly used for items that don't support incremental filling, as this block really isn't good at working with them
    // we check the container item so we don't have to put every bucket in the tag
    Item craftRemainingItem = /*? if >=26.1 {*//*stack.getItem().getCraftingRemainder() == null ? null : stack.getItem().getCraftingRemainder().item().value()*//*?} elif >=1.21.2 {*//*stack.getItem().getCraftingRemainder().isEmpty() ? null : stack.getItem().getCraftingRemainder().getItem()*//*?} else {*/stack.getItem().getCraftingRemainingItem()/*?}*/;
    return !stack.is(TinkerTags.Items.PROXY_TANK_BLACKLIST)
      && (craftRemainingItem == null || !RegistryHelper.contains(TinkerTags.Items.PROXY_TANK_BLACKLIST, craftRemainingItem))
      && ContainerItemContext.withConstant(stack).find(FluidStorage.ITEM) != null;
  }

  /** Notifies the block entity and syncs the slot to clients on the server */
  private void syncContents() {
    Level world = parent.getLevel();
    if (world != null && !world.isClientSide) {
      parent.onTankContentsChanged();
      BlockPos pos = parent.getBlockPos();
      TinkerNetwork.getInstance().sendToClientsAround(new InventorySlotSyncPacket(getStack(), 0, pos), world, pos);
    }
  }

  @Override
  public void setStack(ItemStack newStack) {
    if (newStack.isEmpty()) {
      newStack = ItemStack.EMPTY;
    }
    ItemStack oldStack = getStack();
    boolean changed = !ItemStack.matches(oldStack, newStack) || (oldStack.isEmpty() && oldStack != newStack);
    if (Transaction.isOpen()) {
      suppressNotify = true;
      try {
        super.setStack(newStack);
      } finally {
        suppressNotify = false;
      }
    } else {
      super.setStack(newStack);
      if (changed) {
        syncContents();
      }
    }
  }

  @Override
  public void setChanged() {
    if (suppressNotify) {
      return;
    }
    super.setChanged();
    // InventoryStorage calls setChanged() in its outer close callback after committing item transfers
    //? if >=1.18.2 {
    if (Transaction.getLifecycle() == Transaction.Lifecycle.OUTER_CLOSING) {
      syncContents();
    }
    //?} else {
    /*syncContents();
    *///?}
  }

  /** Gets the first fluid in the stored item, for display */
  public FluidStack getFluid() {
    for (StorageView<FluidVariant> view : getItemTank().nonEmptyViews()) {
      return FluidStack.of(view.getResource(), FluidStack.fromDroplets(view.getAmount()));
    }
    return FluidStack.EMPTY;
  }

  /** Gets the capacity of the first tank of the stored item in millibuckets, for display */
  public int getFluidCapacity() {
    for (StorageView<FluidVariant> view : getItemTank()) {
      return (int)(view.getCapacity() / FluidStack.DROPLETS_PER_MB);
    }
    return 0;
  }

  /** Gets the fluid storage for the currently stored item, or an empty storage if none */
  private Storage<FluidVariant> getItemTank() {
    Storage<FluidVariant> storage = itemContext.find(FluidStorage.ITEM);
    return storage != null ? storage : Storage.empty();
  }


  /* Storage */

  //? if >=1.21.5 {
  /*// the stored item's fluid storage, for whoever needs it as a Storage
  public Storage<FluidVariant> getFluidStorage() {
    return getItemTank();
  }
  *///?} else {
  @Override
  public boolean supportsInsertion() {
    return getItemTank().supportsInsertion();
  }

  @Override
  public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
    return getItemTank().insert(resource, maxAmount, transaction);
  }

  @Override
  public boolean supportsExtraction() {
    return getItemTank().supportsExtraction();
  }

  @Override
  public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
    return getItemTank().extract(resource, maxAmount, transaction);
  }

  //? if <1.19 {
  /*@Override
  public Iterator<StorageView<FluidVariant>> iterator(net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext transaction) {
    return iterator();
  }

  *///?}
  /*? if >=1.19 {*/@Override/*?}*/
  public Iterator<StorageView<FluidVariant>> iterator() {
    return /*? if <1.19 {*//*slimeknights.mantle.compat.CompatUtil.views(getItemTank()).iterator()*//*?} else {*/getItemTank().iterator()/*?}*/;
  }
  //?}

  //? if >=1.19.4 && <1.21.5 {
  @Override
  public Iterator<StorageView<FluidVariant>> nonEmptyIterator() {
    return getItemTank().nonEmptyIterator();
  }
  //?}
}
