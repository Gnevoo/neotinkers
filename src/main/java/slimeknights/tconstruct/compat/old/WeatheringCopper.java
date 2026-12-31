package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

// Copper that changes with the time, as the game has since 1.17
public interface WeatheringCopper {
  Map<Block,Block> NEXT = new HashMap<>();
  Map<Block,Block> PREVIOUS = new HashMap<>();
  Map<Block,Block> WAX_ON = new HashMap<>();
  Map<Block,Block> WAX_OFF = new HashMap<>();

  enum WeatherState {
    UNAFFECTED, EXPOSED, WEATHERED, OXIDIZED
  }

  WeatherState getAge();

  static Optional<Block> getNext(Block block) {
    return Optional.ofNullable(NEXT.get(block));
  }

  static Optional<BlockState> getPrevious(BlockState state) {
    return Optional.ofNullable(PREVIOUS.get(state.getBlock())).map(block -> block.withPropertiesOf(state));
  }

  // The blocks change sooner next to others that are older, and wait for the younger ones
  default void applyChangeOverTime(BlockState state, ServerLevel level, BlockPos pos, Random random) {
    Block next = NEXT.get(state.getBlock());
    if (next == null || random.nextFloat() >= 0.057f) {
      return;
    }
    int same = 0, older = 0;
    for (BlockPos near : BlockPos.withinManhattan(pos, 4, 4, 4)) {
      if (near.distManhattan(pos) > 4) {
        break;
      }
      if (!near.equals(pos) && level.getBlockState(near).getBlock() instanceof WeatheringCopper copper) {
        int difference = copper.getAge().compareTo(getAge());
        if (difference < 0) {
          return;
        }
        if (difference > 0) {
          older++;
        } else {
          same++;
        }
      }
    }
    float ratio = (older + 1f) / (older + same + 1f);
    if (random.nextFloat() < ratio * ratio * (getAge() == WeatherState.UNAFFECTED ? 0.75f : 1f)) {
      level.setBlockAndUpdate(pos, next.withPropertiesOf(state));
    }
  }
}
*///?}
