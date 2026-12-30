package slimeknights.tconstruct.library.tools.capability;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.network.SyncPersistentDataPacket;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;

/**
 * Capability to store persistent NBT data on an entity. For players, this is automatically synced to the client on load, but not during gameplay.
 * Kept after death.
 */
public class PersistentDataCapability {
  private PersistentDataCapability() {}

  // Fabric API for 1.21.2 only has the older method
  //? if >=1.21 <1.21.2 || >=1.21.4 {
  private static final AttachmentType<ModDataNBT> ATTACHMENT = AttachmentRegistry.create(TConstruct.getResource("persistent_data"), builder -> builder
    .initializer(ModDataNBT::new)
    .persistent(CompoundTag.CODEC.xmap(ModDataNBT::readFromNBT, ModDataNBT::getCopy))
    .copyOnDeath());
  //?} else {
  /*private static final AttachmentType<ModDataNBT> ATTACHMENT = AttachmentRegistry.<ModDataNBT>builder()
    .initializer(ModDataNBT::new)
    .persistent(CompoundTag.CODEC.xmap(ModDataNBT::readFromNBT, ModDataNBT::getCopy))
    .copyOnDeath()
    .buildAndRegister(TConstruct.getResource("persistent_data"));
  *///?}

  /**
   * Gets the persistent data for an entity, never null.
   * @param entity  Entity to fetch data for
   * @return  Persistent mod data, created if missing
   */
  public static ModDataNBT getData(Entity entity) {
    return entity.getAttachedOrCreate(ATTACHMENT);
  }

  /** Registers the events that sync the data to the client */
  public static void init() {
    //? if <1.20.3
    //slimeknights.tconstruct.library.utils.attachment.EntityAttachments.init();
    ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> sync(newPlayer));
    ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> sync(player));
    ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sync(handler.player));
  }

  /** Syncs the data to the given player */
  private static void sync(Player player) {
    TinkerNetwork.getInstance().sendTo(new SyncPersistentDataPacket(getData(player).getCopy()), player);
  }

}
