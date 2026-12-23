package slimeknights.tconstruct.gadgets.capability;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.TConstruct;

/** Gives access to the {@link PiggybackHandler} of each player. Not saved, as the riders are saved with the world. */
public class PiggybackCapability {
  private PiggybackCapability() {}

  private static final AttachmentType<PiggybackHandler> ATTACHMENT = AttachmentRegistry.create(TConstruct.getResource("piggyback"));

  /** Gets the piggyback handler for the given player, creating it if missing */
  public static PiggybackHandler get(Player player) {
    return player.getAttachedOrCreate(ATTACHMENT, PiggybackHandler::new);
  }
}
