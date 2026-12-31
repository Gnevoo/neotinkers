package slimeknights.tconstruct.tables.menu.slot;

import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;

/** Slot for accessing the player offhand */
public class OffhandSlot extends Slot {
  public OffhandSlot(Inventory inv, int xPosition, int yPosition) {
    super(inv, Inventory.SLOT_OFFHAND, xPosition, yPosition);
  }

  @Override
  public /*? if >=1.21.4 {*//*ResourceLocation*//*?} else {*/Pair<ResourceLocation,ResourceLocation>/*?}*/ getNoItemIcon() {
    return /*? if >=1.21.4 {*//**//*?} else {*/Pair.of(InventoryMenu.BLOCK_ATLAS, /*?}*/InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD/*? if >=1.21.4 {*//**//*?} else {*/)/*?}*/;
  }
}
