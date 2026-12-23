package slimeknights.tconstruct.smeltery.block.entity;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.minecraft.server.TickTask;

/** Block entity that contacts other block entities when loaded on the server */
public interface ServerLoadListener {
  /** Called on the server on the tick after the block entity loads, when it is safe to look for others nearby */
  void onServerLoad();

  /** Registers the event that calls the listeners */
  static void init() {
    ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> {
      if (blockEntity instanceof ServerLoadListener listener) {
        // the chunk is not ready yet, asking the level for block entities now may block the server
        level.getServer().tell(new TickTask(level.getServer().getTickCount(), () -> {
          if (!blockEntity.isRemoved()) {
            listener.onServerLoad();
          }
        }));
      }
    });
  }
}
