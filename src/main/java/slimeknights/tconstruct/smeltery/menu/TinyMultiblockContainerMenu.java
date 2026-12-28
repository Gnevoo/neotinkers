package slimeknights.tconstruct.smeltery.menu;

import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import slimeknights.mantle.inventory.SmartContainerSlot;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.shared.inventory.TriggeringBaseContainerMenu;
import slimeknights.tconstruct.smeltery.block.entity.HeaterBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.controller.TinyMultiblockBlockEntity;

import javax.annotation.Nullable;

/** Shared logic for menus of controllers heated by the block below, notably the melter and alloyer */
public abstract class TinyMultiblockContainerMenu<T extends TinyMultiblockBlockEntity> extends TriggeringBaseContainerMenu<T> {
  /** If true, the block below has a slot for solid fuel */
  @Getter
  private boolean hasFuelSlot = false;

  protected TinyMultiblockContainerMenu(MenuType<?> type, int id, @Nullable Inventory inv, @Nullable T tile) {
    super(type, id, inv, tile);
  }

  /** Adds the fuel slot of the block below the controller if present */
  protected void addFuelSlot(T tile) {
    Level world = tile.getLevel();
    BlockPos down = tile.getBlockPos().below();
    if (world != null && world.getBlockState(down).is(TinkerTags.Blocks.FUEL_TANKS)) {
      Container handler = world.getBlockEntity(down) instanceof HeaterBlockEntity heater ? heater.getItemHandler() : HopperBlockEntity.getContainerAt(world, down);
      if (handler != null && handler.getContainerSize() > 0) {
        this.addSlot(new SmartContainerSlot(handler, 0, 151, 32));
        hasFuelSlot = true;
      }
    }
  }
}
