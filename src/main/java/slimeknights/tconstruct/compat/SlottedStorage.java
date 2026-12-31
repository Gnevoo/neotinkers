package slimeknights.tconstruct.compat;

//? if <1.19.4 {
/*import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;

// Storage with numbered slots, which the transfer API has since 1.19.4
public interface SlottedStorage<T> extends Storage<T> {
  int getSlotCount();

  SingleSlotStorage<T> getSlot(int slot);
}
*///?}
