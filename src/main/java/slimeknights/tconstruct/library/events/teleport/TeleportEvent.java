package slimeknights.tconstruct.library.events.teleport;

import lombok.Getter;
import lombok.Setter;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.Entity;

/** Event fired before an entity teleports; cancel it to prevent the teleport */
@Getter
@Setter
public class TeleportEvent {
  public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class, listeners -> event -> {
    for (Listener listener : listeners) {
      listener.onTeleport(event);
      if (event.isCanceled()) {
        return;
      }
    }
  });

  private final Entity entity;
  private double targetX;
  private double targetY;
  private double targetZ;
  private boolean canceled;

  public TeleportEvent(Entity entity, double targetX, double targetY, double targetZ) {
    this.entity = entity;
    this.targetX = targetX;
    this.targetY = targetY;
    this.targetZ = targetZ;
  }

  /**
   * Fires this event, running listeners until one cancels it
   * @return  True if the teleport may happen, false if it was canceled
   */
  public boolean fire() {
    EVENT.invoker().onTeleport(this);
    return !canceled;
  }

  /** Listener for teleport events */
  @FunctionalInterface
  public interface Listener {
    /**
     * Called before an entity teleports
     * @param event  Teleport event, cancel it to prevent the teleport
     */
    void onTeleport(TeleportEvent event);
  }
}
