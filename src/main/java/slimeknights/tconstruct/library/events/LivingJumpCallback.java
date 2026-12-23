package slimeknights.tconstruct.library.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.LivingEntity;

/** Called on both sides after a living entity gets the motion of a jump */
@FunctionalInterface
public interface LivingJumpCallback {
  Event<LivingJumpCallback> EVENT = EventFactory.createArrayBacked(LivingJumpCallback.class, listeners -> entity -> {
    for (LivingJumpCallback listener : listeners) {
      listener.onJump(entity);
    }
  });

  void onJump(LivingEntity entity);
}
