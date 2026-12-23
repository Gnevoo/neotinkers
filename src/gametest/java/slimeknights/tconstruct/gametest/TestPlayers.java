package slimeknights.tconstruct.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;

import java.util.UUID;

/** Survival players for tests, as the mock player from vanilla always claims to be in creative */
final class TestPlayers {
  private TestPlayers() {}

  /** Adds a survival player next to the position, holding the stack. Discard it at the end of the test. */
  static ServerPlayer create(GameTestHelper helper, BlockPos target, ItemStack held) {
    CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "test-player"), false);
    ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), cookie.gameProfile(), cookie.clientInformation());
    Connection connection = new Connection(PacketFlow.SERVERBOUND);
    new EmbeddedChannel(connection);
    helper.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
    player.setGameMode(GameType.SURVIVAL);
    player.moveTo(helper.absoluteVec(target.west().getCenter()));
    player.setItemInHand(InteractionHand.MAIN_HAND, held);
    return player;
  }

  /** Right clicks the top of the block at the target */
  static InteractionResult useOn(GameTestHelper helper, ServerPlayer player, BlockPos target) {
    BlockPos pos = helper.absolutePos(target);
    return player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(pos.getCenter(), Direction.UP, pos, false));
  }

  /** Removes the player from the server */
  static void remove(ServerPlayer player) {
    player.server.getPlayerList().remove(player);
  }
}
