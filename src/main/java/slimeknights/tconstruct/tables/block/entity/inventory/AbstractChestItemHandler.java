package slimeknights.tconstruct.tables.block.entity.inventory;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.block.entity.MantleBlockEntity;

import javax.annotation.Nullable;

/** Base class for tinker chest inventories, backed by a fixed list of stacks */
public abstract class AbstractChestItemHandler implements IChestItemHandler {
  /** NBT key for the number of slots */
  private static final String TAG_SIZE = "Size";
  /** NBT key for the list of slot entries */
  private static final String TAG_ITEMS = "Items";
  /** NBT key for the slot index inside an entry */
  private static final String TAG_SLOT = "Slot";

  /** Stored stacks */
  private NonNullList<ItemStack> items;
  /** Block entity owning this inventory */
  @Nullable
  private MantleBlockEntity parent;

  protected AbstractChestItemHandler(int size) {
    this.items = NonNullList.withSize(size, ItemStack.EMPTY);
  }

  @Override
  public void setParent(MantleBlockEntity parent) {
    this.parent = parent;
  }

  /* Container */

  @Override
  public int getContainerSize() {
    return items.size();
  }

  @Override
  public boolean isEmpty() {
    for (ItemStack stack : items) {
      if (!stack.isEmpty()) {
        return false;
      }
    }
    return true;
  }

  @Override
  public ItemStack getItem(int slot) {
    if (slot < 0 || slot >= items.size()) {
      return ItemStack.EMPTY;
    }
    return items.get(slot);
  }

  @Override
  public ItemStack removeItem(int slot, int amount) {
    if (slot < 0 || slot >= items.size() || amount <= 0) {
      return ItemStack.EMPTY;
    }
    ItemStack stack = items.get(slot);
    if (stack.isEmpty()) {
      return ItemStack.EMPTY;
    }
    if (stack.getCount() <= amount) {
      setItem(slot, ItemStack.EMPTY);
      return stack;
    }
    // partial removal keeps the stack at the same slot, so only the contents notification is needed
    ItemStack removed = stack.split(amount);
    setChanged();
    return removed;
  }

  @Override
  public ItemStack removeItemNoUpdate(int slot) {
    if (slot < 0 || slot >= items.size()) {
      return ItemStack.EMPTY;
    }
    return items.set(slot, ItemStack.EMPTY);
  }

  @Override
  public void setItem(int slot, ItemStack stack) {
    if (slot < 0 || slot >= items.size()) {
      return;
    }
    //? if >=1.20.5 {
    stack.limitSize(getMaxStackSize(stack));
    //?} else {
    /*int limit = Math.min(getMaxStackSize(), stack.getMaxStackSize());
    if (stack.getCount() > limit) {
      stack.setCount(limit);
    }
    *///?}
    items.set(slot, stack);
    setChanged();
  }

  @Override
  public boolean canPlaceItem(int slot, ItemStack stack) {
    if (slot < 0 || slot >= items.size()) {
      return false;
    }
    ItemStack existing = items.get(slot);
    return existing.isEmpty() || stack.getCount() + existing.getCount() <= /*? if >=1.20.5 {*/getMaxStackSize(stack)/*?} else {*//*Math.min(getMaxStackSize(), stack.getMaxStackSize())*//*?}*/;
  }

  @Override
  public boolean stillValid(Player player) {
    //? if <1.19.4 {
    /*if (parent == null) {
      return true;
    }
    net.minecraft.world.level.Level level = parent.getLevel();
    net.minecraft.core.BlockPos pos = parent.getBlockPos();
    if (level == null) {
      return false;
    }
    return level.getBlockEntity(pos) == parent && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64;
    *///?} else {
    return parent == null || Container.stillValidBlockEntity(parent, player);
    //?}
  }

  @Override
  public void clearContent() {
    for (int i = 0; i < items.size(); i++) {
      setItem(i, ItemStack.EMPTY);
    }
  }

  @Override
  public void setChanged() {
    if (parent != null) {
      parent.setChangedFast();
    }
  }

  /* Serialization */

  @Override
  public CompoundTag serializeNBT(HolderLookup.Provider registries) {
    CompoundTag tag = new CompoundTag();
    tag.putInt(TAG_SIZE, items.size());
    ListTag itemsTag = new ListTag();
    for (int i = 0; i < items.size(); i++) {
      ItemStack stack = items.get(i);
      if (!stack.isEmpty()) {
        CompoundTag slotTag = new CompoundTag();
        slotTag.putInt(TAG_SLOT, i);
        itemsTag.add(/*? if >=1.21.6 {*//*slimeknights.mantle.util.NbtCompat.save(registries, stack, slotTag)*//*?} elif >=1.20.5 {*/stack.save(registries, slotTag)/*?} else {*//*stack.save(slotTag)*//*?}*/);
      }
    }
    tag.put(TAG_ITEMS, itemsTag);
    return tag;
  }

  @Override
  public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
    if (tag.contains(TAG_SIZE, Tag.TAG_INT)) {
      int size = tag.getInt(TAG_SIZE);
      if (size != items.size()) {
        items = NonNullList.withSize(size, ItemStack.EMPTY);
      }
    }
    ListTag itemsTag = tag.getList(TAG_ITEMS, Tag.TAG_COMPOUND);
    for (int i = 0; i < itemsTag.size(); i++) {
      CompoundTag itemTag = itemsTag.getCompound(i);
      int slot = itemTag.getInt(TAG_SLOT);
      if (slot >= 0 && slot < items.size()) {
        items.set(slot, /*? if >=1.20.5 {*/ItemStack.parseOptional(registries, itemTag)/*?} else {*//*ItemStack.of(itemTag)*//*?}*/);
      }
    }
    onLoad();
  }

  /** Called after the inventory is loaded from NBT */
  protected void onLoad() {}
}
