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
      bindComponents();
    }
  }

  /** Sets the components of all items, which the game does when loading the data of a world. Call it after registering items in a test */
  public static void bindComponents() {
    //? if >=26.4 {
    /*// the behavior of our items in the dispenser comes from our data pack, which is not loaded here
    var registries = net.minecraft.data.registries.RegistryPatchGenerator.createWorldLookup(
      java.util.concurrent.CompletableFuture.completedFuture(net.minecraft.data.registries.VanillaRegistries.createWorldLookup()),
      new net.minecraft.core.RegistrySetBuilder().add(net.minecraft.core.registries.Registries.DISPENSE_BEHAVIOR, context -> context.register(
        net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DISPENSE_BEHAVIOR, slimeknights.tconstruct.TConstruct.getResource("item")), java.util.List.of()))
    ).join().full();
    *///?} elif >=26.3 {
    /*var registries = net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
    *///?} elif >=26.1 {
    /*var registries = net.minecraft.data.registries.VanillaRegistries.createLookup();
    *///?}
    //? if >=26.1 {
    /*net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries)
      .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
    *///?}
  }
}
