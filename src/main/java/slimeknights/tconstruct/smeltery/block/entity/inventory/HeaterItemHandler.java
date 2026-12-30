package slimeknights.tconstruct.smeltery.block.entity.inventory;

import slimeknights.tconstruct.smeltery.block.entity.module.SolidFuels;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.block.entity.MantleBlockEntity;
import slimeknights.mantle.inventory.SingleItemContainer;

/**
 * Item handler holding the heater inventory
 */
public class HeaterItemHandler extends SingleItemContainer<MantleBlockEntity> {
  public HeaterItemHandler(MantleBlockEntity parent) {
    super(parent, 64);
  }

  @Override
  protected boolean isItemValid(ItemStack stack) {
    // fuel module divides by 4, so anything 3 or less is treated as 0
    return SolidFuels.getBurnTime(stack.getItem(), parent.getLevel()) > 3;
  }
}
