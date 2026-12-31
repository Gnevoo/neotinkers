package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// Methods that the world has since 1.17
public interface OldLevel {
  private Level self() {
    return (Level) this;
  }
  // there were no sensors
  default void gameEvent(Entity entity, GameEvent event, BlockPos pos) {}

  default void gameEvent(GameEvent event, BlockPos pos) {}

  default void addDestroyBlockEffect(BlockPos pos, BlockState state) {
    self().levelEvent(2001, pos, net.minecraft.world.level.block.Block.getId(state));
  }
}
*///?}
