package slimeknights.tconstruct.gadgets.block;

import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.BlockState;

/** @deprecated tinkers no longer does rails. If you need this reimplement it */
@Deprecated(forRemoval = true)
public class DropperRailBlock extends RailBlock {
  public DropperRailBlock(Properties properties) {
    super(properties);
  }

  @SuppressWarnings("deprecation")
  @Override
  protected void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
    super.entityInside(state, world, pos, entity);
    if (!(entity instanceof AbstractMinecart cart) || !(cart instanceof Container cartContainer)) {
      return;
    }
    // move a single item from the cart into the block below
    StorageUtil.move(InventoryStorage.of(cartContainer, null), ItemStorage.SIDED.find(world, pos.below(), Direction.UP), variant -> true, 1, null);
  }
}
