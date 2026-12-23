package slimeknights.tconstruct.library.utils;

import lombok.Getter;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability.TinkerDataKey;

/**
 * Logic to keep track of the side of the block that was last hit
 */
public class BlockSideHitListener {
  private static final TinkerDataKey<Direction> HIT_FACE = TConstruct.createKey("hit_face");
  @Getter
  private static Direction clientSideHit = Direction.UP;
  private static boolean init = false;

  /** @apiNote Internal method to initialize the listener. */
  @Internal
  public static void init() {
    if (init) {
      return;
    }
    init = true;
    AttackBlockCallback.EVENT.register((player, level, hand, pos, side) -> {
      if (level.isClientSide()) {
        clientSideHit = side;
      } else {
        TinkerDataCapability.Holder data = TinkerDataCapability.getData(player);
        if (data != null) {
          data.put(HIT_FACE, side);
        }
      }
      return InteractionResult.PASS;
    });
  }

  /**
   * Gets the side this player last hit, should return correct values in most modifier hooks related to block breaking
   * @param player  Player
   * @return  Side last hit
   */
  public static Direction getSideHit(Player player) {
    if (player.level().isClientSide()) {
      return clientSideHit;
    }
    TinkerDataCapability.Holder data = TinkerDataCapability.getData(player);
    if (data != null) {
      return data.get(HIT_FACE, Direction.UP);
    }
    return Direction.UP;
  }
}
