package slimeknights.tconstruct.common.json;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.core.HolderLookup;
import org.jetbrains.annotations.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import slimeknights.mantle.config.ConfigFile.Value;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.config.Config;
import slimeknights.tconstruct.shared.TinkerCommons;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;

public class ConfigEnabledCondition implements ResourceCondition {
  public static final ResourceLocation ID = TConstruct.getResource("config");
  /* Map of config names to condition cache */
  private static final Map<String,ConfigEnabledCondition> PROPS = new HashMap<>();

  /** Codec resolving a condition by its property name from the {@link #PROPS} cache */
  public static final MapCodec<ConfigEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(builder -> builder
    .group(Codec.STRING.fieldOf("prop").forGetter(c -> c.configName))
    .apply(builder, ConfigEnabledCondition::resolve));

  public static final ResourceConditionType<ConfigEnabledCondition> TYPE = ResourceConditionType.create(ID, CODEC);

  private final String configName;
  private final BooleanSupplier supplier;

  private ConfigEnabledCondition(String configName, BooleanSupplier supplier) {
    this.configName = configName;
    this.supplier = supplier;
  }

  /** Resolves a registered condition by name, throwing if missing */
  private static ConfigEnabledCondition resolve(String prop) {
    ConfigEnabledCondition config = PROPS.get(prop.toLowerCase(Locale.ROOT));
    if (config == null) {
      throw new IllegalArgumentException("Invalid property name '" + prop + "'");
    }
    return config;
  }

  @Override
  public boolean test(/*? if >=26.4 {*//*@Nullable net.minecraft.core.HolderGetter.Provider*//*?} elif >=1.21.2 {*//*@Nullable net.minecraft.resources.RegistryOps.RegistryInfoLookup*//*?} else {*/@Nullable HolderLookup.Provider/*?}*/ registries) {
    return supplier.getAsBoolean();
  }

  @Override
  public ResourceConditionType<?> getType() {
    return TYPE;
  }

  /**
   * Adds a condition
   * @param prop     Property name
   * @param supplier Boolean supplier
   * @return Added condition
   */
  private static ConfigEnabledCondition add(String prop, BooleanSupplier supplier) {
    ConfigEnabledCondition conf = new ConfigEnabledCondition(prop, supplier);
    PROPS.put(prop.toLowerCase(Locale.ROOT), conf);
    return conf;
  }

  /**
   * Adds a condition
   * @param prop     Property name
   * @param supplier Config value
   * @return Added condition
   */
  private static ConfigEnabledCondition add(String prop, Value<Boolean> supplier) {
    return add(prop, supplier::get);
  }

  /** Gets the same condition for loot tables */
  public LootItemCondition forLoot() {
    return new Loot(this);
  }

  @Override
  public String toString() {
    return "config_setting_enabled(\"" + this.configName + "\")";
  }

  /* Properties */
  public static final ConfigEnabledCondition SPAWN_WITH_BOOK = add("spawn_with_book", Config.COMMON.shouldSpawnWithTinkersBook);
  public static final ConfigEnabledCondition GRAVEL_TO_FLINT = add("gravel_to_flint", Config.COMMON.addGravelToFlintRecipe);
  public static final ConfigEnabledCondition CHEAPER_NETHERITE_ALLOY = add("cheaper_netherite_alloy", Config.COMMON.cheaperNetheriteAlloy);
  public static final ConfigEnabledCondition WITHER_BONE_DROP = add("wither_bone_drop", Config.COMMON.witherBoneDrop);
  /** @deprecated use datapacks to remove specific recipes */
  @Deprecated(forRemoval = true)
  public static final ConfigEnabledCondition WITHER_BONE_CONVERSION = add("wither_bone_conversion", () -> false);
  public static final ConfigEnabledCondition SLIME_RECIPE_FIX = add("slime_recipe_fix", Config.COMMON.slimeRecipeFix);
  public static final ConfigEnabledCondition GLASS_RECIPE_FIX = add("glass_recipe_fix", Config.COMMON.glassRecipeFix);
  public static final ConfigEnabledCondition ALLOW_INGOTLESS_ALLOYS = add("allow_ingotless_alloys", Config.COMMON.allowIngotlessAlloys);
  public static final ConfigEnabledCondition FORCE_INTEGRATION_MATERIALS = add("force_integration_materials", Config.COMMON.forceIntegrationMaterials);
  public static final ConfigEnabledCondition SLIMY_LOOT_CHESTS = add("slimy_loot_chests", Config.COMMON.slimyLootChests);
  public static final ConfigEnabledCondition SYNC_KNOCKBACK_RESISTANCE = add("sync_knockback_resistance", Config.COMMON.syncKnockbackResistance);

  /** Loot condition reading the same options, separate as both condition types declare a {@code getType()} */
  public record Loot(ConfigEnabledCondition condition) implements LootItemCondition {
    public static final MapCodec<Loot> CODEC = ConfigEnabledCondition.CODEC.xmap(Loot::new, Loot::condition);

    //? if >=26.4 {
    /*@Override
    public Boolean constantValue(LootItemCondition.ConstantConditionEvaluationContext context) {
      return null;
    }

    @Override
    public void validate(net.minecraft.world.level.storage.loot.ValidationContext context) {}
    *///?}

    @Override
    public boolean test(LootContext context) {
      return condition.supplier.getAsBoolean();
    }

    //? if >=26.1 {
    /*@Override
    public MapCodec<Loot> codec() {
      return CODEC;
    }
    *///?} else {
    @Override
    public LootItemConditionType getType() {
      return TinkerCommons.lootConfig.get();
    }
    //?}
  }
}
