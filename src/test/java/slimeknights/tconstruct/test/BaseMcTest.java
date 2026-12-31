package slimeknights.tconstruct.test;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;

/** Base for tests that need the game registries. Starts all mods as the game does, so our content is registered as well. */
public abstract class BaseMcTest {
  private static boolean started = false;

  @BeforeAll
  static void startGame() {
    if (!started) {
      started = true;
      //? if >=1.17
      SharedConstants.tryDetectVersion();
      Bootstrap.bootStrap();
      FabricLoader.getInstance().invokeEntrypoints("main", ModInitializer.class, ModInitializer::onInitialize);
    }
  }
}
