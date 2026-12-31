package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

// Methods and constants that the blocks have since 1.17
public interface OldBlock {
  private Block self() {
    return (Block) this;
  }
  int UPDATE_NONE = 4, UPDATE_NEIGHBORS = 1, UPDATE_CLIENTS = 2, UPDATE_INVISIBLE = 4, UPDATE_IMMEDIATE = 8, UPDATE_KNOWN_SHAPE = 16, UPDATE_SUPPRESS_DROPS = 32,
    UPDATE_MOVE_BY_PISTON = 64, UPDATE_ALL = 3, UPDATE_ALL_IMMEDIATE = 11;

  default float defaultDestroyTime() {
    return self().defaultBlockState().getDestroySpeed(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, net.minecraft.core.BlockPos.ZERO);
  }

  default BlockState withPropertiesOf(BlockState from) {
    BlockState result = self().defaultBlockState();
    for (Property<?> property : from.getProperties()) {
      if (result.hasProperty(property)) {
        result = copy(from, result, property);
      }
    }
    return result;
  }

  private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, Property<T> property) {
    return to.setValue(property, from.getValue(property));
  }
}
*///?}
