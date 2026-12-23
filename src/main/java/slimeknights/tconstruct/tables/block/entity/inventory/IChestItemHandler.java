package slimeknights.tconstruct.tables.block.entity.inventory;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import slimeknights.mantle.block.entity.MantleBlockEntity;

/** Interface for tinker chest inventories */
public interface IChestItemHandler extends Container, IScalingContainer {
  /** Sets the parent of this inventory */
  void setParent(MantleBlockEntity parent);

  /**
   * Serializes the inventory to NBT, with the size and a list of the non-empty slots.
   * @param registries  Registry access for the item stacks
   * @return  Tag containing the inventory contents
   */
  CompoundTag serializeNBT(HolderLookup.Provider registries);

  /**
   * Overwrites the inventory contents from NBT.
   * @param registries  Registry access for the item stacks
   * @param tag         Tag containing the inventory contents
   */
  void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag);
}
