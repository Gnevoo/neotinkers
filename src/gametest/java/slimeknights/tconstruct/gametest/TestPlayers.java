package slimeknights.tconstruct.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
//? if >=1.20.2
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
    return create(helper, target, held, new EmbeddedChannel());
  }

  /** Same as above, with a channel to read what the server sends to the player */
  static ServerPlayer create(GameTestHelper helper, BlockPos target, ItemStack held, EmbeddedChannel channel) {
    //? if >=1.20.2 {
    CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "test-player")/*? if >=1.20.5 {*/, false/*?}*/);
    ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), cookie.gameProfile(), cookie.clientInformation());
    //?} else {
    /*ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), new GameProfile(UUID.randomUUID(), "test-player"));
    *///?}
    Connection connection = new Connection(PacketFlow.SERVERBOUND);
    //? if >=1.20.2 <1.20.5 {
    /*channel.attr(Connection.ATTRIBUTE_SERVERBOUND_PROTOCOL).set(net.minecraft.network.ConnectionProtocol.PLAY.codec(PacketFlow.SERVERBOUND));
    channel.attr(Connection.ATTRIBUTE_CLIENTBOUND_PROTOCOL).set(net.minecraft.network.ConnectionProtocol.PLAY.codec(PacketFlow.CLIENTBOUND));
    *///?}
    channel.pipeline().addLast(connection);
    channel.pipeline().fireChannelActive();
    helper.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player/*? if >=1.20.2 {*/, cookie/*?}*/);
    player.setGameMode(GameType.SURVIVAL);
    player./*? if >=1.21.5 {*//*snapTo*//*?} else {*/moveTo/*?}*/(helper.absoluteVec(net.minecraft.world.phys.Vec3.atCenterOf(target.west())));
    player.setItemInHand(InteractionHand.MAIN_HAND, held);
    return player;
  }

  /** Right clicks the top of the block at the target */
  static InteractionResult useOn(GameTestHelper helper, ServerPlayer player, BlockPos target) {
    return useOn(helper, player, target, Direction.UP);
  }

  /** Right clicks a side of the block at the target */
  static InteractionResult useOn(GameTestHelper helper, ServerPlayer player, BlockPos target, Direction side) {
    BlockPos pos = helper.absolutePos(target);
    return player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos).relative(side, 0.5), side, pos, false));
  }

  /** Removes the player from the server */
  static void remove(ServerPlayer player) {
    //? if >=1.21.9 {
    /*player.level().getServer().getPlayerList().remove(player);
    *///?} else {
    player.server.getPlayerList().remove(player);
    //?}
  }
}
