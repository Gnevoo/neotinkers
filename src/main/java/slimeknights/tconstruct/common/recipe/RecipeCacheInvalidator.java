package slimeknights.tconstruct.common.recipe;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.packs.resources.ResourceManager;
import slimeknights.mantle.data.listener.IEarlySafeManagerReloadListener;
import slimeknights.mantle.data.listener.ReloadListeners;
import slimeknights.mantle.recipe.helper.RecipeHelper;
import slimeknights.tconstruct.TConstruct;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Class that handles notifying recipe caches that they need to invalidate
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RecipeCacheInvalidator implements IEarlySafeManagerReloadListener {
  private static final RecipeCacheInvalidator INSTANCE = new RecipeCacheInvalidator();
  /** Caches add themselves when their class loads, which may be in another thread while the listeners run */
  private static final List<BooleanConsumer> listeners = new CopyOnWriteArrayList<>();
  /** True while a server is running in this process, used to detect an integrated server */
  private static volatile boolean serverRunning = false;

  /** Registers the reload listener and tracks the server lifecycle, called during mod setup */
  public static void init() {
    ServerLifecycleEvents.SERVER_STARTING.register(server -> serverRunning = true);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> serverRunning = false);
    ReloadListeners.data(TConstruct.getResource("recipe_cache"), INSTANCE);
  }

  /**
   * Adds a new listener that runs every time the recipes are reloaded
   * @param runnable  Runnable accepting a boolean representing if this is client side
   */
  public static void addReloadListener(BooleanConsumer runnable) {
    listeners.add(runnable);
  }

  /**
   * Registers a listener that properly responds to the client side
   * @param runnable  Runnable to clear cache
   * @return  Object that can clear cache as needed
   */
  public static DuelSidedListener addDuelSidedListener(Runnable runnable) {
    DuelSidedListener listener = new DuelSidedListener(runnable);
    addReloadListener(listener);
    return listener;
  }

  /**
   * Checks if a recipe registering itself into a static cache from its constructor should skip it. In singleplayer and on a LAN host, the
   * integrated client decodes its own copy of every recipe the server already registered (the in memory connection encodes packets since
   * 1.20.5), which would register everything twice and mutate the caches from the netty thread while the server reads them.
   * Dedicated clients have no server in the JVM, so they still register the recipes they decode.
   * @return  True if the recipe should not register
   */
  public static boolean skipRegistration() {
    return RecipeHelper.isNetworkDecode() && serverRunning;
  }

  /**
   * Reloads all listeners, used client side
   */
  public static void reload(boolean client) {
    for (BooleanConsumer runnable : listeners) {
      runnable.accept(client);
    }
  }

  /**
   * Clears the caches that recipes fill while they are being read, called before that happens.
   * Since Minecraft 26.3 recipes are read before the reload listeners run and from several threads, so methods adding to the caches are synchronized.
   */
  public static void beforeRecipes() {
    for (BooleanConsumer runnable : listeners) {
      if (runnable instanceof DuelSidedListener) {
        runnable.accept(false);
      }
    }
  }

  @Override
  public void onReloadSafe(ResourceManager resourceManager) {
    //? if >=26.3 {
    /*for (BooleanConsumer runnable : listeners) {
      if (!(runnable instanceof DuelSidedListener)) {
        runnable.accept(false);
      }
    }
    *///?} else
    reload(false);
  }

  /** Logic to respond properly to late running of the client */
  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  public static class DuelSidedListener implements BooleanConsumer {
    private final Runnable clearCache;
    private boolean clearQueued = false;

    @Override
    public void accept(boolean client) {
      // client side event runs at the end of recipe loading
      // server side runs at the start
      // so queue client side to run at the beginning of the next recipe list
      if (client) {
        clearQueued = true;
      } else {
        clearCache();
      }
    }

    /**
     * Clears the cache based on the runnable
     */
    public void clearCache() {
      clearQueued = false;
      clearCache.run();
    }

    /**
     * Clears the cache if a clear is queued. Intended to be called during add
     */
    public void checkClear() {
      if (clearQueued) {
        clearCache();
      }
    }
  }
}
