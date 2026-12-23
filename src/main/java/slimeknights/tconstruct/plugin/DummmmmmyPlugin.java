package slimeknights.tconstruct.plugin;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.mehvahdjukaar.dummmmmmy.Dummmmmmy;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/** Lets our throwing weapons disable the shield of the test dummy */
public class DummmmmmyPlugin {
  public static void init() {
    // the dummy may be registered after us
    ServerLifecycleEvents.SERVER_STARTING.register(server -> registerShieldDisabler());
  }

  private static void registerShieldDisabler() {
    try {
      Method disableShield = TargetDummyEntity.class.getDeclaredMethod("disableShield");
      disableShield.setAccessible(true);
      ModifierUtil.registerShieldDisabler(entity -> {
        if (entity instanceof TargetDummyEntity target && target.isBlocking()) {
          try {
            disableShield.invoke(target);
          } catch (IllegalAccessException | InvocationTargetException e) {
            TConstruct.LOG.error("Failed to disable target dummy shield.", e);
          }
        }
      }, Dummmmmmy.TARGET_DUMMY.get());
    } catch (NoSuchMethodException e) {
      TConstruct.LOG.error("Failed to locate TargetDummyEntity::disableShield, unable to disable shields.", e);
    }
  }
}
