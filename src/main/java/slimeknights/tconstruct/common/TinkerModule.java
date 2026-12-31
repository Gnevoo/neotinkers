package slimeknights.tconstruct.common;

import java.util.List;
//? if >=1.17
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.HolderSet.Named;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import slimeknights.mantle.item.BlockTooltipItem;
import slimeknights.mantle.item.TooltipItem;
import slimeknights.mantle.registration.deferred.BlockEntityTypeDeferredRegister;
import slimeknights.mantle.registration.deferred.EntityTypeDeferredRegister;
import slimeknights.mantle.registration.deferred.EnumDeferredRegister;
import slimeknights.mantle.registration.deferred.MenuTypeDeferredRegister;
import slimeknights.mantle.registration.deferred.SynchronizedDeferredRegister;
import slimeknights.mantle.registration.object.BuildingBlockObject;
import slimeknights.mantle.registration.object.EnumObject;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.registration.BlockDeferredRegisterExtension;
import slimeknights.tconstruct.common.registration.FluidDeferredRegisterExtension;
import slimeknights.tconstruct.common.registration.ItemDeferredRegisterExtension;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialId;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Contains base helpers for all Tinker modules. Should not be extended by other mods, this is only for internal usage.
 */
public abstract class TinkerModule {
  protected TinkerModule() {
    TConstruct.sealTinkersClass(this, "TinkerModule", "This is a bug with the mod containing that class, they should create their own deferred registers.");
  }

  // deferred register instances
  // gameplay singleton
  protected static final BlockDeferredRegisterExtension BLOCKS = new BlockDeferredRegisterExtension(TConstruct.MOD_ID);
  protected static final ItemDeferredRegisterExtension ITEMS = new ItemDeferredRegisterExtension(TConstruct.MOD_ID);
  protected static final FluidDeferredRegisterExtension FLUIDS = new FluidDeferredRegisterExtension(TConstruct.MOD_ID);
  protected static final EnumDeferredRegister<MobEffect> MOB_EFFECTS = new EnumDeferredRegister<>(Registries.MOB_EFFECT, TConstruct.MOD_ID);
  protected static final SynchronizedDeferredRegister<ParticleType<?>> PARTICLE_TYPES = SynchronizedDeferredRegister.create(Registries.PARTICLE_TYPE, TConstruct.MOD_ID);
  //? if <1.20 {
  /*protected static final CreativeTabRegister CREATIVE_TABS = new CreativeTabRegister();
  protected static final class CreativeTabRegister {
    public java.util.function.Supplier<CreativeModeTab> register(String name, java.util.function.Supplier<CreativeModeTab> factory) {
      CreativeModeTab tab = factory.get();
      return () -> tab;
    }
  }
  *///?} else {
  protected static final SynchronizedDeferredRegister<CreativeModeTab> CREATIVE_TABS = SynchronizedDeferredRegister.create(Registries.CREATIVE_MODE_TAB, TConstruct.MOD_ID);
  //?}
  // gameplay instances
  protected static final BlockEntityTypeDeferredRegister BLOCK_ENTITIES = new BlockEntityTypeDeferredRegister(TConstruct.MOD_ID);
  protected static final EntityTypeDeferredRegister ENTITIES = new EntityTypeDeferredRegister(TConstruct.MOD_ID);
  protected static final MenuTypeDeferredRegister MENUS = new MenuTypeDeferredRegister(TConstruct.MOD_ID);
  // datapacks
  protected static final SynchronizedDeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = SynchronizedDeferredRegister.create(Registries.RECIPE_SERIALIZER, TConstruct.MOD_ID);
  protected static final SynchronizedDeferredRegister<LootItemConditionType> LOOT_CONDITIONS = SynchronizedDeferredRegister.create(Registries.LOOT_CONDITION_TYPE, TConstruct.MOD_ID);
  protected static final SynchronizedDeferredRegister<LootItemFunctionType<?>> LOOT_FUNCTIONS = SynchronizedDeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, TConstruct.MOD_ID);
  protected static final SynchronizedDeferredRegister<LootPoolEntryType> LOOT_ENTRIES = SynchronizedDeferredRegister.create(Registries.LOOT_POOL_ENTRY_TYPE, TConstruct.MOD_ID);

  // base item properties
  protected static final Item.Properties ITEM_PROPS = new Item.Properties();
  protected static final Item.Properties UNSTACKABLE_PROPS = new Item.Properties().stacksTo(1);
  protected static final Function<Block,? extends BlockItem> BLOCK_ITEM = (b) -> new BlockItem(b, ITEM_PROPS);
  protected static final Function<Block,? extends BlockItem> TOOLTIP_BLOCK_ITEM = (b) -> new BlockTooltipItem(b, ITEM_PROPS);
  protected static final Function<Block,? extends BlockItem> UNSTACKABLE_BLOCK_ITEM = (b) -> new BlockTooltipItem(b, UNSTACKABLE_PROPS);
  protected static final Supplier<Item> TOOLTIP_ITEM = () -> new TooltipItem(ITEM_PROPS);

  /** Adds the data generators of all modules to the pack */
  //? if >=1.17 {
  public static void generateAll(List<TinkerModule> modules, FabricDataGenerator.Pack pack) {
    modules.forEach(module -> module.generateData(pack));
  }
  //?}

  /** Sets up all modules, called once their objects are registered */
  public static void setupAll(List<TinkerModule> modules) {
    modules.forEach(TinkerModule::registerLoaders);
    modules.forEach(TinkerModule::setup);
  }

  /** Registers the loaders of JSON objects. Runs after the registration of all modules, before {@link #setup()}. */
  protected void registerLoaders() {}

  /** Changes to vanilla and other actions that need the registered objects */
  protected void setup() {}

  /** Adds the data generators of this module */
  //? if >=1.17
  protected void generateData(FabricDataGenerator.Pack pack) {}

  //? if >=26.1 {
  /*/^* Registers a serializer that knows its recipe type. Minecraft made its serializers a record, so the registered one is created from ours. ^/
  protected static <T extends net.minecraft.world.item.crafting.Recipe<?>> java.util.function.Supplier<slimeknights.mantle.recipe.helper.TypeAwareRecipeSerializer<T>> registerTyped(String name, java.util.function.Supplier<slimeknights.mantle.recipe.helper.TypeAwareRecipeSerializer<T>> constructor) {
    java.util.function.Supplier<slimeknights.mantle.recipe.helper.TypeAwareRecipeSerializer<T>> serializer = com.google.common.base.Suppliers.memoize(constructor::get);
    RECIPE_SERIALIZERS.register(name, () -> serializer.get().toSerializer());
    return serializer;
  }
  *///?}

  /**
   * We use this builder to ensure that our blocks all have the most important properties set.
   * This way it'll stick out if a block doesn't have a sound set.
   * It may be a bit less clear at first, since the actual builder methods tell you what each value means,
   * but as long as we don't statically import the enums it should be just as readable.
   */
  protected static BlockBehaviour.Properties builder(SoundType soundType) {
    //? if <1.20 {
    /*return Block.Properties.of(materialForSound(soundType)).sound(soundType);
    *///?} else {
    return Block.Properties.of().sound(soundType);
    //?}
  }

  /** Same as above, but with a color */
  protected static BlockBehaviour.Properties builder(MapColor color, SoundType soundType) {
    //? if <1.20 {
    /*return Block.Properties.of(materialForSound(soundType), color).sound(soundType);
    *///?} else {
    return builder(soundType).mapColor(color);
    //?}
  }

  //? if <1.20 {
  /*private static net.minecraft.world.level.material.Material materialForSound(SoundType soundType) {
    if (soundType == SoundType.METAL || soundType == SoundType.ANVIL || soundType == SoundType.COPPER) {
      return net.minecraft.world.level.material.Material.METAL;
    }
    if (soundType == SoundType.WOOD) {
      return net.minecraft.world.level.material.Material.WOOD;
    }
    if (soundType == SoundType.GLASS) {
      return net.minecraft.world.level.material.Material.GLASS;
    }
    if (soundType == SoundType.SAND || soundType == SoundType.SOUL_SOIL) {
      return net.minecraft.world.level.material.Material.SAND;
    }
    if (soundType == SoundType.WOOL) {
      return net.minecraft.world.level.material.Material.WOOL;
    }
    if (soundType == SoundType.SLIME_BLOCK || soundType == SoundType.HONEY_BLOCK) {
      return net.minecraft.world.level.material.Material.CLAY;
    }
    if (soundType == SoundType.WART_BLOCK) {
      return net.minecraft.world.level.material.Material.GRASS;
    }
    if (soundType == SoundType.GRASS || soundType == SoundType.FUNGUS) {
      return net.minecraft.world.level.material.Material.PLANT;
    }
    return net.minecraft.world.level.material.Material.STONE;
  }
  *///?}

  /** Builder that pre-supplies metal properties */
  protected static BlockBehaviour.Properties metalBuilder(MapColor color) {
    return builder(color, SoundType.METAL)/*? if >=1.20 {*/.instrument(NoteBlockInstrument.IRON_XYLOPHONE)/*?}*/.requiresCorrectToolForDrops().strength(5.0f);
  }

  /** Builder that pre-supplies glass properties */
  protected static BlockBehaviour.Properties glassBuilder(MapColor color) {
    return builder(color, SoundType.GLASS)
      /*? if >=1.20 {*/.instrument(NoteBlockInstrument.HAT)/*?}*/
      .strength(0.3F).noOcclusion().isValidSpawn(Blocks::never)
      .isRedstoneConductor((state, level, pos) -> false).isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false);
  }

  /** Builder that pre-supplies glass properties */
  protected static BlockBehaviour.Properties woodBuilder(MapColor color) {
    return builder(color, SoundType.WOOD)/*? if >=1.20 {*/.instrument(NoteBlockInstrument.BASS)/*?}*/.strength(2.0F, 7.0F)/*? if >=1.20 {*/.ignitedByLava()/*?}*/;
  }

  /** Creates a new resource key for tinkers */
  protected static <T> ResourceKey<T> key(ResourceKey<? extends Registry<T>> registry, String name) {
    return ResourceKey.create(registry, TConstruct.getResource(name));
  }


  /* Creative tab helpers */

  /** Adds an enum object to the given tab */
  protected static void accept(CreativeModeTab.Output output, EnumObject<?,? extends ItemLike> items, TabVisibility visibility) {
    items.forEach(item -> output.accept(item, visibility));
  }

  /** Adds an enum object to the given tab with default visbility */
  protected static void accept(CreativeModeTab.Output output, EnumObject<?,? extends ItemLike> items) {
    accept(output, items, TabVisibility.PARENT_AND_SEARCH_TABS);
  }

  /** Adds an building block object to the given tab with default visbility */
  protected static void accept(CreativeModeTab.Output output, BuildingBlockObject object, TabVisibility visibility) {
    object.forEach(item -> output.accept(item, visibility));
  }

  /** Adds an building block object to the given tab with default visbility */
  protected static void accept(CreativeModeTab.Output output, BuildingBlockObject object) {
    accept(output, object, TabVisibility.PARENT_AND_SEARCH_TABS);
  }

  /** Accepts the given item if the passed tag has items */
  @SuppressWarnings({"deprecation", "SameParameterValue"})
  protected static boolean acceptIfTag(CreativeModeTab.Output output, ItemLike item, TabVisibility visibility, TagKey<Item> tagCondition) {
    Optional<Named<Item>> tag = BuiltInRegistries.ITEM.getTag(tagCondition);
    if (tag.isPresent() && tag.get().size() > 0) {
      output.accept(item, visibility);
      return true;
    }
    return false;
  }

  /** Accepts the given item if the passed tag has items */
  @SuppressWarnings("UnusedReturnValue")
  protected static boolean acceptIfTag(CreativeModeTab.Output output, ItemLike item, TagKey<Item> tagCondition) {
    return acceptIfTag(output, item, TabVisibility.PARENT_AND_SEARCH_TABS, tagCondition);
  }

  /** Accepts the given item if the given material is present */
  protected static boolean acceptIfMaterial(CreativeModeTab.Output output, ItemLike item, MaterialId material) {
    if (MaterialRegistry.getMaterial(material) != IMaterial.UNKNOWN) {
      output.accept(item);
      return true;
    }
    return false;
  }
}
