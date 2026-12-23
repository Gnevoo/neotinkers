package slimeknights.tconstruct.smeltery.block.entity.tank;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.FilteringStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import slimeknights.tconstruct.smeltery.block.entity.ChannelBlockEntity;

/** Insert-only fluid storage for each side connection of a channel, updating flow state when committed */
public class ChannelSideTank extends FilteringStorage<FluidVariant> {
  private final ChannelBlockEntity channel;
  private final Direction side;
  private final SnapshotParticipant<Boolean> flow = new SnapshotParticipant<>() {
    @Override
    protected Boolean createSnapshot() {
      return Boolean.TRUE;
    }

    @Override
    protected void readSnapshot(Boolean snapshot) {}

    @Override
    protected void onFinalCommit() {
      channel.setFlow(side, true);
    }
  };

  public ChannelSideTank(ChannelBlockEntity channel, ChannelTank tank, Direction side) {
    super(tank);
    // only horizontals
    assert side.getAxis() != Axis.Y;
    this.channel = channel;
    this.side = side;
  }

  @Override
  protected boolean canExtract(FluidVariant resource) {
    return false;
  }

  @Override
  public boolean supportsExtraction() {
    return false;
  }

  @Override
  public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
    long filled = super.insert(resource, maxAmount, transaction);
    if (filled > 0) {
      flow.updateSnapshots(transaction);
    }
    return filled;
  }
}
