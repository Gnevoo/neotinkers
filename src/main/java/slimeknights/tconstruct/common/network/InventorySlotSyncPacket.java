package slimeknights.tconstruct.common.network;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import slimeknights.mantle.network.packet.ISimplePacket;
import slimeknights.tconstruct.TConstruct;

public class InventorySlotSyncPacket implements ISimplePacket {
  public static final Type<InventorySlotSyncPacket> TYPE = new Type<>(TConstruct.getResource("inventory_slot_sync"));
  public static final StreamCodec<RegistryFriendlyByteBuf,InventorySlotSyncPacket> STREAM_CODEC = ISimplePacket.codec(InventorySlotSyncPacket::new);

  public final ItemStack itemStack;
  public final int slot;
  public final BlockPos pos;

  public InventorySlotSyncPacket(ItemStack itemStack, int slot, BlockPos pos) {
    this.itemStack = itemStack;
    this.slot = slot;
    this.pos = pos;
  }

  /** Block entities that are not a {@link Container} but expose a container whose slots are synced by this packet */
  public interface Target {
    /** Gets the container to set the synced item on, slot indices must match the server container */
    Container getSyncedContainer();
  }

  public InventorySlotSyncPacket(FriendlyByteBuf buffer) {
    this.itemStack = ItemStack.OPTIONAL_STREAM_CODEC.decode((RegistryFriendlyByteBuf) buffer);
    this.slot = buffer.readShort();
    this.pos = buffer.readBlockPos();
  }

  @Override
  public void encode(FriendlyByteBuf packetBuffer) {
    ItemStack.OPTIONAL_STREAM_CODEC.encode((RegistryFriendlyByteBuf) packetBuffer, this.itemStack);
    packetBuffer.writeShort(this.slot);
    packetBuffer.writeBlockPos(this.pos);
  }

  @Override
  public Type<InventorySlotSyncPacket> type() {
    return TYPE;
  }

  @Override
  public void handle(Player player) {
    HandleClient.handle(this);
  }

  /** Safely runs client side only code in a method only called on client */
  private static class HandleClient {
    private static void handle(InventorySlotSyncPacket packet) {
      Level world = Minecraft.getInstance().level;
      if (world != null && world.isLoaded(packet.pos)) {
        // Set the item directly on the block entity's container using the RAW slot index. Passing a sided
        // view or an item handler that remaps slot indices via getSlotsForFace (such as the casting table or
        // basin) would put the synced item on the wrong slot and the in-world renderer would see an empty slot.
        // Block entities that are not a Container (smeltery, foundry, melter, duct, proxy tank, fluid cannon)
        // implement Target so they can hand over the container their slots match.
        BlockEntity te = world.getBlockEntity(packet.pos);
        Container container = null;
        if (te instanceof Container self) {
          container = self;
        } else if (te instanceof Target target) {
          container = target.getSyncedContainer();
        }
        if (container != null && packet.slot >= 0 && packet.slot < container.getContainerSize()) {
          container.setItem(packet.slot, packet.itemStack);
          //noinspection ConstantConditions
          /*? if >=26.2 {*//*Minecraft.getInstance().levelExtractor.blockChanged(packet.pos, 0)*//*?} else {*/Minecraft.getInstance().levelRenderer.blockChanged(null, packet.pos, null, null, 0)/*?}*/;
        }
      }
    }
  }
}
