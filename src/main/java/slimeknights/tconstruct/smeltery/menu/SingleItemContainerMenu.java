package slimeknights.tconstruct.smeltery.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntity;
import slimeknights.mantle.inventory.SmartContainerSlot;
import slimeknights.tconstruct.shared.inventory.TriggeringBaseContainerMenu;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.block.entity.HeaterBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.component.DuctBlockEntity;

import javax.annotation.Nullable;

/**
 * Container for a block with a single item inventory
 */
public class SingleItemContainerMenu extends TriggeringBaseContainerMenu<BlockEntity> {
  public SingleItemContainerMenu(int id, @Nullable Inventory inv, @Nullable BlockEntity te) {
    super(TinkerSmeltery.singleItemContainer.get(), id, inv, te);
    if (te != null) {
      Container handler = null;
      if (te instanceof HeaterBlockEntity heater) {
        handler = heater.getItemHandler();
      } else if (te instanceof DuctBlockEntity duct) {
        handler = duct.getItemHandler();
      } else if (te instanceof Container container) {
        handler = container;
      }
      if (handler != null && handler.getContainerSize() > 0) {
        this.addSlot(new SmartContainerSlot(handler, 0, 80, 20));
      }
      this.addInventorySlots();
    }
  }

  public SingleItemContainerMenu(int id, Inventory inv, BlockPos pos) {
    this(id, inv, getClientBlockEntity(pos, BlockEntity.class));
  }

  @Override
  protected int getInventoryYOffset() {
    return 51;
  }
}
