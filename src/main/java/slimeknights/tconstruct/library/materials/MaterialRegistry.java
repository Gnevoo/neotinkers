package slimeknights.tconstruct.library.materials;

import com.google.common.annotations.VisibleForTesting;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.mantle.command.argument.TagSource;
import slimeknights.mantle.data.listener.ReloadListeners;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.events.MaterialsLoadedCallback;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialManager;
import slimeknights.tconstruct.library.materials.definition.UpdateMaterialsPacket;
import slimeknights.tconstruct.library.materials.stats.MaterialStatType;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsManager;
import slimeknights.tconstruct.library.materials.stats.UpdateMaterialStatsPacket;
import slimeknights.tconstruct.library.materials.traits.MaterialTraitsManager;
import slimeknights.tconstruct.library.materials.traits.UpdateMaterialTraitsPacket;
import slimeknights.tconstruct.shared.command.argument.MaterialTagSource;
import slimeknights.tconstruct.tools.stats.GripMaterialStats;
import slimeknights.tconstruct.tools.stats.HandleMaterialStats;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;
import slimeknights.tconstruct.tools.stats.LimbMaterialStats;
import slimeknights.tconstruct.tools.stats.PlatingMaterialStats;
import slimeknights.tconstruct.tools.stats.RepairStats;
import slimeknights.tconstruct.tools.stats.SkullStats;
import slimeknights.tconstruct.tools.stats.SlimeStats;
import slimeknights.tconstruct.tools.stats.StatlessMaterialStats;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public final class MaterialRegistry {
  /** Internal material stats ID for the sake of adding traits exclusive to melee or harvest materials */
  public static final MaterialStatsId MELEE_HARVEST = new MaterialStatsId(TConstruct.getResource("melee_harvest"));
  /** Internal material stats ID for the sake of adding traits exclusive to ranged materials */
  public static final MaterialStatsId RANGED = new MaterialStatsId(TConstruct.getResource("ranged"));
  /** Internal material stats ID for the sake of adding traits exclusive to armor materials */
  public static final MaterialStatsId ARMOR = new MaterialStatsId(TConstruct.getResource("armor"));
  /** Internal material stats ID for the sake of adding traits exclusive to ammo materials */
  public static final MaterialStatsId AMMO = new MaterialStatsId(TConstruct.getResource("ammo"));

  static MaterialRegistry INSTANCE;

  /** Map of each stat type to its first material */
  private static final Map<MaterialStatsId,IMaterial> FIRST_MATERIALS = new HashMap<>();

  private final MaterialManager materialManager;
  private final MaterialStatsManager materialStatsManager;
  private final MaterialTraitsManager materialTraitsManager;
  private final IMaterialRegistry registry;

  // booleans to keep track of which packets the client has received
  private static boolean materialsLoaded = false;
  private static boolean statsLoaded = false;
  private static boolean traitsLoaded = false;
  /** True if the material registry is fully loaded on the client */
  @VisibleForTesting
  static boolean fullyLoaded = false;

  /**
   * Gets the created instance of the material registry.
   * Only valid after {@link #init()} has been called in {@link TConstruct}, so do not call during mod constructor or static init.
   * Registry events are the recommended time to use {@link IMaterialRegistry#registerStatType(MaterialStatType)}.
   */
  public static IMaterialRegistry getInstance() {
    return INSTANCE.registry;
  }

  /** @apiNote Internal method to initialize the material registry. Addons should never call this as it may break the registry state. */
  @Internal
  public static void init() {
    // create registry instance
    INSTANCE = new MaterialRegistry();
    // register the data pack listeners
    ReloadListeners.data(TConstruct.getResource("material_definition"), registries -> {
      INSTANCE.materialManager.setRegistries(registries);
      return INSTANCE.materialManager;
    });
    ReloadListeners.data(TConstruct.getResource("material_stats"), INSTANCE.materialStatsManager);
    ReloadListeners.data(TConstruct.getResource("material_traits"), INSTANCE.materialTraitsManager);
    // send all material data to players on join and after data pack reloads
    TinkerNetwork network = TinkerNetwork.getInstance();
    ReloadListeners.sync(network, () -> INSTANCE.materialManager.getUpdatePacket());
    ReloadListeners.sync(network, () -> INSTANCE.materialStatsManager.getUpdatePacket());
    ReloadListeners.sync(network, () -> INSTANCE.materialTraitsManager.getUpdatePacket());
  }

  /**
   * Returns true if the material registry is initialized
   * @return  True when initialized
   */
  public static boolean isFullyLoaded() {
    return INSTANCE != null && fullyLoaded;
  }

  public MaterialRegistry() {
    materialManager = new MaterialManager(() -> {
      materialsLoaded = true;
      checkAllLoaded();
    });
    materialStatsManager = new MaterialStatsManager(() -> {
      statsLoaded = true;
      checkAllLoaded();
    });
    materialTraitsManager = new MaterialTraitsManager(() -> {
      traitsLoaded = true;
      checkAllLoaded();
    });
    registry = new MaterialRegistryImpl(materialManager, materialStatsManager, materialTraitsManager);

    // melee harvest
    registry.registerStatType(HeadMaterialStats.TYPE, MELEE_HARVEST);
    registry.registerStatType(HandleMaterialStats.TYPE, MELEE_HARVEST);
    registry.registerStatType(StatlessMaterialStats.BINDING.getType(), MELEE_HARVEST);
    // ranged
    registry.registerStatType(LimbMaterialStats.TYPE, RANGED);
    registry.registerStatType(GripMaterialStats.TYPE, RANGED);
    registry.registerStatType(StatlessMaterialStats.BOWSTRING.getType(), RANGED);
    // armor
    for (MaterialStatType<?> type : PlatingMaterialStats.TYPES) {
      registry.registerStatType(type, ARMOR);
    }
    registry.registerStatType(StatlessMaterialStats.CUIRASS.getType(), ARMOR);
    registry.registerStatType(StatlessMaterialStats.MAILLE.getType(), ARMOR);
    registry.registerStatType(StatlessMaterialStats.SHIELD_CORE.getType(), ARMOR);
    // slimesuit
    registry.registerStatType(SlimeStats.TYPE, ARMOR);
    registry.registerStatType(SkullStats.TYPE, ARMOR);
    registry.registerStatType(RepairStats.RIBCAGE); // not registered as armor as we want melee/harvest traits to win out
    registry.registerStatType(RepairStats.SHELL, ARMOR);
    registry.registerStatType(RepairStats.LACES, ARMOR);
    // ammo
    registry.registerStatType(StatlessMaterialStats.ARROW_HEAD.getType(), AMMO);
    registry.registerStatType(StatlessMaterialStats.ARROW_SHAFT.getType(), AMMO);
    registry.registerStatType(StatlessMaterialStats.FLETCHING.getType(), AMMO);
    // misc
    registry.registerStatType(StatlessMaterialStats.REPAIR_KIT.getType());
  }

  @VisibleForTesting
  MaterialRegistry(IMaterialRegistry registry) {
    this.registry = registry;
    this.materialManager = null;
    this.materialStatsManager = null;
    this.materialTraitsManager = null;
  }


  /* Networking */

  /**
   * Updates the material list from the server list. Should only be called client side
   * @param packet  Materials packet
   */
  public static void updateMaterialsFromServer(UpdateMaterialsPacket packet) {
    INSTANCE.materialManager.updateMaterialsFromServer(packet.getMaterials(), packet.getRedirects(), packet.getTags());
  }

  /**
   * Updates material stats from the server list. Should only be called client side
   * @param packet  Materials stats packet
   */
  public static void updateMaterialStatsFromServer(UpdateMaterialStatsPacket packet) {
    INSTANCE.materialStatsManager.updateMaterialStatsFromServer(packet.getMaterialToStats());
  }

  /**
   * Updates material traits from the server list. Should only be called client side
   * @param packet  Materials traits packet
   */
  public static void updateMaterialTraitsFromServer(UpdateMaterialTraitsPacket packet) {
    INSTANCE.materialTraitsManager.updateFromServer(packet.getMaterialToTraits());
  }


  /* Materials */

  /**
   * Gets a material by ID
   * @param id  Material ID
   * @return  Material, or IMaterial.UNKNOWN if missing
   */
  public static IMaterial getMaterial(MaterialId id) {
    return getInstance().getMaterial(id);
  }

  /**
   * Gets all currently registered materials
   * @return  Collection of all materials
   */
  public static Collection<IMaterial> getMaterials() {
    return INSTANCE.registry.getVisibleMaterials();
  }

  /** Gets the tag source for materials for use in commands. Generally better to use methods from {@link IMaterialRegistry} for addons for the sake of tests */
  public static TagSource<IMaterial> getTagSource() {
    return new MaterialTagSource(INSTANCE.materialManager);
  }


  /* Stats */

  /** Loads the first material of a stat type */
  private static final Function<MaterialStatsId,IMaterial> FIRST_LOADER = statsId -> {
    IMaterialRegistry instance = getInstance();
    for (IMaterial material : instance.getVisibleMaterials()) {
      if (!material.isHidden() && instance.getMaterialStats(material.getIdentifier(), statsId).isPresent()) {
        return material;
      }
    }
    return IMaterial.UNKNOWN;
  };

  /** Gets the first material with the given stat type */
  public static IMaterial firstWithStatType(MaterialStatsId id) {
    return FIRST_MATERIALS.computeIfAbsent(id, FIRST_LOADER);
  }



  /* Loading */

  /** Checks if all three material types have loaded, running callbacks if they have */
  private static void checkAllLoaded() {
    if (materialsLoaded && statsLoaded && traitsLoaded) {
      materialsLoaded = false;
      statsLoaded = false;
      traitsLoaded = false;
      fullyLoaded = true;
      FIRST_MATERIALS.clear();
      MaterialsLoadedCallback.EVENT.invoker().onMaterialsLoaded();
    } else {
      fullyLoaded = false;
    }
  }
}
