package slimeknights.tconstruct.library.json.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import slimeknights.mantle.data.loadable.LoadableCodec;
import slimeknights.mantle.util.RegistryHelper;
import slimeknights.tconstruct.library.materials.RandomMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.IToolPart;
import slimeknights.tconstruct.tools.TinkerToolParts;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

/** Entry for a random tool part from a list with a random material */
public class ToolPartLootEntry extends LootPoolSingletonContainer {
  /** Codec for this entry */
  //? if >=1.20.2 {
  public static final MapCodec<ToolPartLootEntry> CODEC = RecordCodecBuilder.mapCodec(inst ->
    inst.group(
        TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter(e -> e.tag),
        new LoadableCodec<>(RandomMaterial.LOADER).fieldOf("material").forGetter(e -> e.material))
      .and(singletonFields(inst))
      .apply(inst, ToolPartLootEntry::new));
  //?} else {
  /*public static final MapCodec<ToolPartLootEntry> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
    TagKey.codec(Registries.ITEM).fieldOf("tag").forGetter(e -> e.tag),
    new LoadableCodec<>(RandomMaterial.LOADER).fieldOf("material").forGetter(e -> e.material),
    com.mojang.serialization.Codec.INT.optionalFieldOf("weight", /^? if <1.17 {^//^1^//^?} else {^/DEFAULT_WEIGHT/^?}^/).forGetter(e -> e.weight),
    com.mojang.serialization.Codec.INT.optionalFieldOf("quality", /^? if <1.17 {^//^0^//^?} else {^/DEFAULT_QUALITY/^?}^/).forGetter(e -> e.quality),
    slimeknights.mantle.compat.loot.LootCompat.LOOT_CONDITION_CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(e -> List.of(e.conditions)),
    slimeknights.mantle.compat.loot.LootCompat.LOOT_FUNCTION_CODEC.listOf().optionalFieldOf("functions", List.of()).forGetter(e -> List.of(e.functions))
  ).apply(inst, ToolPartLootEntry::new));
  *///?}

  private final TagKey<Item> tag;
  private final RandomMaterial material;

  protected ToolPartLootEntry(TagKey<Item> tag, RandomMaterial material, int weight, int quality, List<LootItemCondition> conditions, List<LootItemFunction> functions) {
    super(weight, quality, conditions/*? if <1.20.2 {*//*.toArray(new LootItemCondition[0])*//*?}*/, functions/*? if <1.20.2 {*//*.toArray(new LootItemFunction[0])*//*?}*/);
    this.tag = tag;
    this.material = material;
  }

  //? if >=26.1 {
  /*@Override
  public MapCodec<ToolPartLootEntry> codec() {
    return CODEC;
  }
  *///?} else {
  @Override
  public LootPoolEntryType getType() {
    return TinkerToolParts.toolPartLootEntry.get();
  }
  //?}

  @SuppressWarnings("deprecation")
  @Override
  protected void createItemStack(Consumer<ItemStack> consumer, LootContext context) {
    List<IToolPart> options = RegistryHelper.getTagValueStream(BuiltInRegistries.ITEM, tag)
      .flatMap(item -> item instanceof IToolPart mat ? Stream.of(mat) : Stream.empty()).toList();
    if (!options.isEmpty()) {
      RandomSource random = context.getRandom();
      IToolPart choice = options.get(random.nextInt(options.size()));
      MaterialVariantId material = this.material.getMaterial(choice.getStatType(), random);
      if (choice.canUseMaterial(material.getId())) {
        consumer.accept(choice.withMaterial(material));
      }
    }
  }


  /* Builders */

  /** Creates a builder with the given material */
  public static LootPoolSingletonContainer.Builder<?> entry(TagKey<Item> tag, RandomMaterial material) {
    return simpleBuilder((weight, quality, conditions, functions) -> new ToolPartLootEntry(tag, material, weight, quality, /*? if >=1.20.2 {*/conditions/*?} else {*//*List.of(conditions)*//*?}*/, /*? if >=1.20.2 {*/functions/*?} else {*//*List.of(functions)*//*?}*/));
  }

  /** Creates a builder for a fixed material */
  public static LootPoolSingletonContainer.Builder<?> fixed(TagKey<Item> tag, MaterialVariantId material) {
    return entry(tag, RandomMaterial.fixed(material));
  }
}
