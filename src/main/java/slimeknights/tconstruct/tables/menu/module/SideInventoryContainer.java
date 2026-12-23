package slimeknights.tconstruct.tables.menu.module;

import lombok.Getter;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import slimeknights.mantle.inventory.BaseContainerMenu;
import slimeknights.mantle.inventory.EmptyContainer;
import slimeknights.mantle.inventory.SmartContainerSlot;

import javax.annotation.Nullable;

public class SideInventoryContainer<TILE extends BlockEntity> extends BaseContainerMenu<TILE> {

  @Getter
  private final int columns;
  @Getter
  private final int slotCount;
  protected final Container container;

  /** Creates a menu for the inventory of the block, which includes both halves of a double chest */
  public SideInventoryContainer(MenuType<?> containerType, int windowId, Inventory inv, @Nullable TILE tile, int x, int y, int columns) {
    this(containerType, windowId, inv, tile, tile != null && tile.getLevel() != null ? HopperBlockEntity.getContainerAt(tile.getLevel(), tile.getBlockPos()) : null, x, y, columns);
  }

  /** Creates a menu for an inventory that belongs to the block, null for no slots */
  public SideInventoryContainer(MenuType<?> containerType, int windowId, Inventory inv, @Nullable TILE tile, @Nullable Container handler, int x, int y, int columns) {
    super(containerType, windowId, inv, tile);
    if (handler == null) {
      handler = EmptyContainer.INSTANCE;
    }
    this.container = handler;

    // slot properties
    this.slotCount = handler.getContainerSize();
    this.columns = columns;
    int rows = this.slotCount / columns;
    if (this.slotCount % columns != 0) {
      rows++;
    }

    // add slots
    int index = 0;
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < columns; c++) {
        if (index >= this.slotCount) {
          break;
        }

        this.addSlot(this.createSlot(handler, index, x + c * 18, y + r * 18));
        index++;
      }
    }
  }

  /**
   * Creates a slot for this inventory
   * @param container  Inventory of the slots
   * @param index      Slot index
   * @param x          Slot X position
   * @param y          Slot Y position
   * @return  Inventory slot
   */
  protected Slot createSlot(Container container, int index, int x, int y) {
    return new SmartContainerSlot(container, index, x, y);
  }
}
