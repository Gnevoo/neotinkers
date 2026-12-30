package slimeknights.tconstruct.smeltery.block.entity;

import net.minecraft.world.Container;
import slimeknights.tconstruct.common.network.InventorySlotSyncPacket;
import lombok.Getter;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.block.entity.MantleBlockEntity;
import slimeknights.mantle.fluid.FluidTransferHelper;
import slimeknights.tconstruct.library.fluid.IFluidTankUpdater;
import slimeknights.tconstruct.library.utils.LegacyData;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.block.entity.tank.ProxyItemTank;

import java.util.Iterator;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Block entity with a tank that proxies to the nested item handler */
public class ProxyTankBlockEntity extends MantleBlockEntity implements IFluidTankUpdater, InventorySlotSyncPacket.Target {
  /** Direct access to the fluid handler and item handler */
  @Getter
  private final ProxyItemTank<ProxyTankBlockEntity> itemTank = new ProxyItemTank<>(this);
  /** Last comparator strength to reduce block updates */
  private int lastStrength = -1;
  protected ProxyTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
    super(type, pos, state);
  }

  public ProxyTankBlockEntity(BlockPos pos, BlockState state) {
    this(TinkerSmeltery.proxyTank.get(), pos, state);
  }


  /* Comparators */

  /**
   * Gets the current comparator strength for the tank
   * @return  Tank comparator strength
   */
  private int calculateComparatorStrength() {
    //? if >=1.21.5 {
    /*Iterator<StorageView<FluidVariant>> iterator = itemTank.getFluidStorage().iterator();
    *///?} else {
    Iterator<StorageView<FluidVariant>> iterator = itemTank.iterator();
    //?}
    if (!iterator.hasNext()) {
      return 0;
    }
    StorageView<FluidVariant> view = iterator.next();
    long capacity = view.getCapacity();
    if (capacity <= 0) {
      return 0;
    }
    return (int)(1 + 14 * Math.min(view.getAmount(), capacity) / capacity);
  }

  /** Gets the current comparator strength */
  public int getComparatorStrength() {
    if (lastStrength == -1) {
      lastStrength = calculateComparatorStrength();
    }
    return lastStrength;
  }

  @Override
  public void onTankContentsChanged() {
    if (level != null && !level.isClientSide) {
      setChangedFast();
      int newStrength = calculateComparatorStrength();
      if (newStrength != lastStrength) {
        lastStrength = newStrength;
        level.updateNeighborsAt(getBlockPos(), getBlockState().getBlock());
      }
    }
  }

  /* Interaction */

  /** Called when a player interacts with the proxy tank */
  public void interact(Player player, InteractionHand hand, boolean clickedTank) {
    // skip client side
    if (level == null || level.isClientSide) {
      return;
    }

    // transfer fluid if clicked tank
    ItemStack held = player.getItemInHand(hand);
    ItemStack inventory = itemTank.getStack();
    // if we have an active tank, try interacting
    if (!inventory.isEmpty()) {
      // must have a held item to interact
      //? if >=1.21.5 {
      /*if (!held.isEmpty() && (FluidTransferHelper.interactWithContainer(level, worldPosition, itemTank.getFluidStorage(), player, hand).didTransfer()
        || FluidTransferHelper.interactWithFilledBucket(level, worldPosition, itemTank.getFluidStorage(), player, hand, getBlockState().getValue(HORIZONTAL_FACING)).didTransfer())) {
      *///?} else {
      if (!held.isEmpty() && (FluidTransferHelper.interactWithContainer(level, worldPosition, itemTank, player, hand).didTransfer()
        || FluidTransferHelper.interactWithFilledBucket(level, worldPosition, itemTank, player, hand, getBlockState().getValue(HORIZONTAL_FACING)).didTransfer())) {
      //?}
        return;
      }
      // if we clicked the tank, don't try and swap items unless we have no tank
      // if we clicked the item, then we probably want it removed
      if (clickedTank) {
        return;
      }
    }
    // no fluid transfer? swap items around
    // inventory is empty means place item inside
    if (inventory.isEmpty()) {
      if (!held.isEmpty() && itemTank.canPlaceItem(0, held)) {
        // split the stack to place into inventory
        ItemStack stack = held.split(itemTank.getMaxStackSize());
        player.setItemInHand(hand, held.isEmpty() ? ItemStack.EMPTY : held);
        itemTank.setStack(stack);
      }
      // if not holding anything, pick up the stack
    } else if (held.isEmpty()) {
      player.setItemInHand(hand, inventory);
      itemTank.setStack(ItemStack.EMPTY);
    } else {
      inventory = inventory.copy();
      player.addItem(inventory);
      itemTank.setStack(inventory);
    }
  }


  /* NBT */
  private static final String TAG_ITEM = "item";

  @Override
  protected boolean shouldSyncOnUpdate() {
    return true;
  }

  @Override
  public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    if (tag.contains(TAG_ITEM, Tag.TAG_COMPOUND)) {
      itemTank.readFromNBT(LegacyData.upgradeItem(tag.getCompound(TAG_ITEM)), registries);
    }
  }

  @Override
  protected void saveSynced(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveSynced(tag, registries);
    tag.put(TAG_ITEM, itemTank.writeToNBT(registries));
  }

  @Override
  public Container getSyncedContainer() {
    return itemTank;
  }

  //? if >=1.21.5 {
  /*@Override
  public void preRemoveSideEffects(BlockPos pos, BlockState state) {
    // this block entity is not a Container, so drop the stored item before it is removed
    if (level != null) {
      net.minecraft.world.Containers.dropContents(level, pos, itemTank);
    }
    super.preRemoveSideEffects(pos, state);
  }
  *///?}
}
