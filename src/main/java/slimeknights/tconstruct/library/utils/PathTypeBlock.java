package slimeknights.tconstruct.library.utils;

import net.fabricmc.fabric.api.registry.LandPathNodeTypesRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;

import javax.annotation.Nullable;

/** Block that tells mobs how to path through it */
public interface PathTypeBlock {
  /** Gets the type of the block for mobs, null for the vanilla logic */
  @Nullable
  PathType getPathType(BlockState state);

  /** Tells the game about all blocks using this interface, call once all blocks are registered */
  static void registerAll() {
    for (Block block : BuiltInRegistries.BLOCK) {
      if (block instanceof PathTypeBlock pathType) {
        //? if <1.19 {
        /*PathType type = pathType.getPathType(block.defaultBlockState());
        if (type != null) {
          LandPathNodeTypesRegistry.register(block, type, getNeighborType(type));
        }
        *///?} else {
        LandPathNodeTypesRegistry.register(block, (state, neighbor) -> {
          PathType type = pathType.getPathType(state);
          return neighbor ? getNeighborType(type) : type;
        });
        //?}
      }
    }
  }

  /** Gets the type for the blocks next to a block with the given type, null if they are not affected */
  @Nullable
  private static PathType getNeighborType(@Nullable PathType type) {
    if (type == PathType.DAMAGE_FIRE) {
      return PathType.DANGER_FIRE;
    }
    return type == PathType.DAMAGE_OTHER ? PathType.DANGER_OTHER : null;
  }
}
