package slimeknights.tconstruct;

import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import java.util.List;
import lombok.Getter;
import slimeknights.mantle.registration.ModRegistrar;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.api.ModInitializer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import slimeknights.tconstruct.common.TinkerModule;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.config.Config;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.gadgets.TinkerGadgets;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.tools.capability.PersistentDataCapability;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability.ComputableDataKey;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability.TinkerDataKey;
import slimeknights.tconstruct.library.tools.nbt.ToolDataComponents;
import slimeknights.tconstruct.library.tools.definition.ToolDefinitionLoader;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayoutLoader;
import slimeknights.tconstruct.library.utils.Util;
//? if >=1.21 <1.21.2 {
import slimeknights.tconstruct.plugin.DummmmmmyPlugin;
//?}
//? if >=1.18.2
import slimeknights.tconstruct.plugin.craftingtweaks.CraftingTweaksPlugin;
import slimeknights.tconstruct.shared.TinkerAttributes;
import slimeknights.tconstruct.shared.TinkerCommons;
import slimeknights.tconstruct.shared.TinkerEffects;
import slimeknights.tconstruct.shared.TinkerMaterials;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.tables.TinkerTables;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.TinkerToolParts;
import slimeknights.tconstruct.tools.TinkerTools;
import slimeknights.tconstruct.world.TinkerStructures;
import slimeknights.tconstruct.world.TinkerWorld;

import java.util.Locale;
import java.util.Random;
import java.util.function.Supplier;

/**
 * TConstruct, the tool mod. Craft your tools with style, then modify until the original is gone!
 *
 * @author mDiyo
 */

public class TConstruct implements ModInitializer {
  public static final String MOD_ID = "tconstruct";
  public static final Logger LOG = LogManager.getLogger(MOD_ID);
  public static final Random RANDOM = new Random();

  /** All modules, in the order they are loaded */
  @Getter
  private static List<TinkerModule> modules = List.of();

  @Override
  public void onInitialize() {
    Config.init();
    MaterialRegistry.init();

    // data attached to tools and entities
    ToolDataComponents.init();
    TinkerDataCapability.init();
    PersistentDataCapability.init();

    // creating the modules collects their objects, the registrar puts them in the registries in the right order
    modules = createModules();
    TinkerRecipeTypes.init();
    ModRegistrar.of(MOD_ID).registerAll();
    LegacyIds.registerAliases();
    TinkerTags.init();
    TinkerNetwork.registerPackets();

    //? if >=26.4 {
    /*slimeknights.tconstruct.library.utils.dispenser.DefaultDispenseItemBehavior.init();
    *///?}
    TinkerModule.setupAll(modules);
    ToolDefinitionLoader.init();
    StationSlotLayoutLoader.init();

    // integrations with code, the classes may only be loaded if the mod is present
    FabricLoader loader = FabricLoader.getInstance();
    //? if >=1.18.2 {
    if (loader.isModLoaded("craftingtweaks")) {
      CraftingTweaksPlugin.init();
    }
    //?}
    if (loader.isModLoaded("dummmmmmy")) {
      //? if >=1.21 <1.21.2 {
      DummmmmmyPlugin.init();
      //?}
    }
  }

  /** Creates all modules, done this way rather than with entrypoints to give us control over the order */
  private static List<TinkerModule> createModules() {
    return List.of(
      // base
      new TinkerCommons(),
      new TinkerMaterials(),
      new TinkerEffects(),
      new TinkerGadgets(),
      new TinkerAttributes(),
      // world
      new TinkerWorld(),
      new TinkerStructures(),
      // tools
      new TinkerTables(),
      new TinkerModifiers(),
      new TinkerToolParts(),
      new TinkerTools(),
      // smeltery
      new TinkerSmeltery(),
      new TinkerFluids());
  }

  /* Utils */

  /**
   * Gets a resource location for Tinkers
   * @param name  Resource path
   * @return  Location for tinkers
   */
  public static ResourceLocation getResource(String name) {
    return ResourceLocation.fromNamespaceAndPath(MOD_ID, name);
  }

  /**
   * Gets a data key for the capability, mainly used for modifier markers
   * @param name  Resource path
   * @return  Location for tinkers
   */
  public static <T> TinkerDataKey<T> createKey(String name) {
    return TinkerDataKey.of(getResource(name));
  }

  /**
   * Gets a data key for the capability, mainly used for modifier markers
   * @param name         Resource path
   * @param constructor  Constructor for compute if absent
   * @return  Location for tinkers
   */
  public static <T> ComputableDataKey<T> createKey(String name, Supplier<T> constructor) {
    return ComputableDataKey.of(getResource(name), constructor);
  }

  /**
   * Returns the given Resource prefixed with tinkers resource location. Use this function instead of hardcoding
   * resource locations.
   */
  public static String resourceString(String res) {
    return MOD_ID + ':' + res;
  }

  /**
   * Prefixes the given unlocalized name with tinkers prefix. Use this when passing unlocalized names for a uniform
   * namespace.
   */
  public static String prefix(String name) {
    return MOD_ID + "." + name.toLowerCase(Locale.US);
  }

  /** Makes a Tinker's description ID */
  public static String makeDescriptionId(String type, String name) {
    return type + "." + MOD_ID + "." + name;
  }

  /**
   * Makes a translation key for the given name
   * @param base  Base name, such as "block" or "gui"
   * @param name  Object name
   * @return  Translation key
   */
  public static String makeTranslationKey(String base, String name) {
    return Util.makeTranslationKey(base, getResource(name));
  }

  /**
   * Makes a translation text component for the given name
   * @param base  Base name, such as "block" or "gui"
   * @param name  Object name
   * @return  Translation key
   */
  public static MutableComponent makeTranslation(String base, String name) {
    return Component.translatable(makeTranslationKey(base, name));
  }

  /**
   * Makes a translation text component for the given name
   * @param base       Base name, such as "block" or "gui"
   * @param name       Object name
   * @param arguments  Additional arguments to the translation
   * @return  Translation key
   */
  public static MutableComponent makeTranslation(String base, String name, Object... arguments) {
    // 1.21 only sends arguments that are a component, string, number or boolean: anything else (ids, entities) fails to
    // encode and disconnects the player, so escape turns them into strings like they displayed before.
    // copied as escaping replaces the arguments in the array
    return Component.translatableEscape(makeTranslationKey(base, name), arguments.clone());
  }

  /**
   * This function is called in the constructor in some internal classes that are a common target for addons to wrongly extend.
   * These classes will cause issues if blindly used by the addon, and are typically trivial for the addon to implement
   * the parts they need if they just put in some effort understanding the code they are copying.
   *
   * As a reminder for addon devs, anything that is not in the library package can and will change arbitrarily. If you need to use a feature outside library, request it on our github.
   * @param self  Class to validate
   */
  public static void sealTinkersClass(Object self, String base, String solution) {
    // note for future maintainers: this does not use Java 9's sealed classes as unless you use modules those are restricted to the same package.
    // Dumb restriction but not like we can change it.
    String name = self.getClass().getName();
    if (!name.startsWith("slimeknights.tconstruct.")) {
      throw new IllegalStateException(base + " being extended from invalid package " + name + ". " + solution);
    }
  }
}
