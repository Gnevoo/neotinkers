package slimeknights.tconstruct.library.fluid;

import net.minecraft.world.level.Level;
import slimeknights.mantle.block.entity.MantleBlockEntity;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.smeltery.network.FluidUpdatePacket;

/** Tank of a block entity, saves and syncs it when the fluid changes */
public class FluidTankBase<T extends MantleBlockEntity> extends FluidTank {
  protected final T parent;

  public FluidTankBase(int capacity, T parent) {
    super(capacity);
    this.parent = parent;
  }

  @Override
  public void onContentsChanged() {
    if (parent instanceof IFluidTankUpdater updater) {
      updater.onTankContentsChanged();
    }
    parent.setChanged();
    Level level = parent.getLevel();
    if (level != null && !level.isClientSide) {
      TinkerNetwork.getInstance().sendToClientsAround(new FluidUpdatePacket(parent.getBlockPos(), getFluid()), level, parent.getBlockPos());
    }
  }
}
