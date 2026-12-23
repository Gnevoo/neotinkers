package slimeknights.tconstruct.common.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import slimeknights.mantle.network.NetworkWrapper;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.materials.definition.UpdateMaterialsPacket;
import slimeknights.tconstruct.library.materials.stats.UpdateMaterialStatsPacket;
import slimeknights.tconstruct.library.materials.traits.UpdateMaterialTraitsPacket;
import slimeknights.tconstruct.library.modifiers.UpdateModifiersPacket;
import slimeknights.tconstruct.library.modifiers.fluid.UpdateFluidEffectsPacket;
import slimeknights.tconstruct.library.tools.definition.UpdateToolDefinitionDataPacket;
import slimeknights.tconstruct.library.tools.layout.UpdateTinkerSlotLayoutsPacket;
import slimeknights.tconstruct.shared.network.GeneratePartTexturesPacket;
import slimeknights.tconstruct.smeltery.network.ChannelFlowPacket;
import slimeknights.tconstruct.smeltery.network.FaucetActivationPacket;
import slimeknights.tconstruct.smeltery.network.FluidUpdatePacket;
import slimeknights.tconstruct.smeltery.network.SmelteryFluidClickedPacket;
import slimeknights.tconstruct.smeltery.network.SmelteryTankUpdatePacket;
import slimeknights.tconstruct.smeltery.network.StructureErrorPositionPacket;
import slimeknights.tconstruct.smeltery.network.StructureUpdatePacket;
import slimeknights.tconstruct.tables.network.StationTabPacket;
import slimeknights.tconstruct.tables.network.TinkerStationRenamePacket;
import slimeknights.tconstruct.tables.network.TinkerStationSelectionPacket;
import slimeknights.tconstruct.tables.network.UpdateCraftingRecipePacket;
import slimeknights.tconstruct.tables.network.UpdateStationScreenPacket;
import slimeknights.tconstruct.tables.network.UpdateTinkerStationRecipePacket;
import slimeknights.tconstruct.tools.network.EntityMovementChangePacket;
import slimeknights.tconstruct.tools.network.InteractWithAirPacket;
import slimeknights.tconstruct.tools.network.PushBlockRowPacket;
import slimeknights.tconstruct.tools.network.SyncProjectileModifiersPacket;
import slimeknights.tconstruct.tools.network.TinkerControlPacket;
import slimeknights.tconstruct.tools.network.ToolContainerFluidUpdatePacket;

import javax.annotation.Nullable;

/**
 * Base network class for all tinkers logic
 * <p>
 * In general, if you need to send packets you should use your own network class
 */
public class TinkerNetwork extends NetworkWrapper {
  private static final TinkerNetwork INSTANCE = new TinkerNetwork();

  private TinkerNetwork() {}

  /** Gets the instance of the network */
  public static TinkerNetwork getInstance() {
    return INSTANCE;
  }

  /** Registers our packets, call it from the mod initializer */
  public static void registerPackets() {
    // shared
    INSTANCE.registerToClient(InventorySlotSyncPacket.TYPE, InventorySlotSyncPacket::new);
    INSTANCE.registerToClient(UpdateNeighborsPacket.TYPE, UpdateNeighborsPacket::new);
    INSTANCE.registerToClient(GeneratePartTexturesPacket.TYPE, GeneratePartTexturesPacket::new);
    INSTANCE.registerToClient(SyncPersistentDataPacket.TYPE, SyncPersistentDataPacket::new);

    // gadgets
    INSTANCE.registerToClient(EntityMovementChangePacket.TYPE, EntityMovementChangePacket::new);

    // tables
    INSTANCE.registerToServer(StationTabPacket.TYPE, StationTabPacket::new);
    INSTANCE.registerToServer(TinkerStationRenamePacket.TYPE, TinkerStationRenamePacket::new);
    INSTANCE.registerToClient(UpdateCraftingRecipePacket.TYPE, UpdateCraftingRecipePacket::new);
    INSTANCE.registerToServer(TinkerStationSelectionPacket.TYPE, TinkerStationSelectionPacket::new);
    INSTANCE.registerToClient(UpdateTinkerSlotLayoutsPacket.TYPE, UpdateTinkerSlotLayoutsPacket::new);
    INSTANCE.registerToClient(UpdateStationScreenPacket.TYPE, buf -> UpdateStationScreenPacket.INSTANCE);
    INSTANCE.registerToClient(UpdateTinkerStationRecipePacket.TYPE, UpdateTinkerStationRecipePacket::new);

    // tools
    INSTANCE.registerToClient(UpdateMaterialsPacket.TYPE, UpdateMaterialsPacket::new);
    INSTANCE.registerToClient(UpdateMaterialStatsPacket.TYPE, UpdateMaterialStatsPacket::new);
    INSTANCE.registerToClient(UpdateMaterialTraitsPacket.TYPE, UpdateMaterialTraitsPacket::new);
    INSTANCE.registerToClient(UpdateToolDefinitionDataPacket.TYPE, UpdateToolDefinitionDataPacket::new);
    INSTANCE.registerToClient(ToolContainerFluidUpdatePacket.TYPE, ToolContainerFluidUpdatePacket::new);
    INSTANCE.registerToClient(SyncProjectileModifiersPacket.TYPE, SyncProjectileModifiersPacket::new);

    // modifiers
    INSTANCE.registerToServer(TinkerControlPacket.TYPE, TinkerControlPacket::read);
    INSTANCE.registerToServer(InteractWithAirPacket.TYPE, InteractWithAirPacket::read);
    INSTANCE.registerToClient(UpdateModifiersPacket.TYPE, UpdateModifiersPacket::new);
    INSTANCE.registerToClient(UpdateFluidEffectsPacket.TYPE, UpdateFluidEffectsPacket::decode);
    INSTANCE.registerToClient(PushBlockRowPacket.TYPE, PushBlockRowPacket::new);

    // smeltery
    INSTANCE.registerToClient(FluidUpdatePacket.TYPE, FluidUpdatePacket::new);
    INSTANCE.registerToClient(FaucetActivationPacket.TYPE, FaucetActivationPacket::new);
    INSTANCE.registerToClient(ChannelFlowPacket.TYPE, ChannelFlowPacket::new);
    INSTANCE.registerToClient(SmelteryTankUpdatePacket.TYPE, SmelteryTankUpdatePacket::new);
    INSTANCE.registerToClient(StructureUpdatePacket.TYPE, StructureUpdatePacket::new);
    INSTANCE.registerToServer(SmelteryFluidClickedPacket.TYPE, SmelteryFluidClickedPacket::new);
    INSTANCE.registerToClient(StructureErrorPositionPacket.TYPE, StructureErrorPositionPacket::new);
  }

  /**
   * Sends a vanilla packet to the given player
   * @param player  Player
   * @param packet  Packet
   */
  public void sendVanillaPacket(Entity player, Packet<?> packet) {
    if (player instanceof ServerPlayer serverPlayer) {
      serverPlayer.connection.send(packet);
    }
  }

  /**
   * Same as {@link NetworkWrapper#sendToClientsAround(CustomPacketPayload, ServerLevel, BlockPos)}, but checks that the world is a server world
   * @param msg       Packet to send
   * @param world     World instance
   * @param position  Target position
   */
  public void sendToClientsAround(CustomPacketPayload msg, @Nullable LevelAccessor world, BlockPos position) {
    if (world instanceof ServerLevel server) {
      sendToClientsAround(msg, server, position);
    }
  }

  /**
   * Sends a packet to the whole player list
   * @param targetedPlayer  Main player to target, if null uses whole list
   * @param playerList      Player list to use if main player is null
   * @param msg             Message to send
   */
  public void sendToPlayerList(@Nullable ServerPlayer targetedPlayer, PlayerList playerList, CustomPacketPayload msg) {
    if (targetedPlayer != null) {
      sendTo(msg, targetedPlayer);
    } else {
      for (ServerPlayer player : playerList.getPlayers()) {
        sendTo(msg, player);
      }
    }
  }
}
