package slimeknights.tconstruct.common.data.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import slimeknights.mantle.datagen.MantleTags;
import slimeknights.mantle.registration.object.EnumObject;
import slimeknights.mantle.registration.object.FluidObject;
import slimeknights.mantle.registration.object.IdAwareObject;
import slimeknights.mantle.registration.object.MetalItemObject;
import slimeknights.mantle.registration.object.WoodBlockObject;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.registration.CastItemObject;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.gadgets.TinkerGadgets;
import slimeknights.tconstruct.gadgets.entity.FrameType;
import slimeknights.tconstruct.library.data.recipe.CostTagAppender;
import slimeknights.tconstruct.shared.TinkerCommons;
import slimeknights.tconstruct.shared.TinkerMaterials;
import slimeknights.tconstruct.shared.block.SlimeType;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.tables.TinkerTables;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.TinkerToolParts;
import slimeknights.tconstruct.tools.TinkerTools;
import slimeknights.tconstruct.world.TinkerHeadType;
import slimeknights.tconstruct.world.TinkerWorld;
import slimeknights.tconstruct.world.block.DirtType;
import slimeknights.tconstruct.world.block.FoliageType;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;

import static net.minecraft.tags.ItemTags.CLUSTER_MAX_HARVESTABLES;
import static slimeknights.mantle.Mantle.commonResource;
import static slimeknights.tconstruct.common.TinkerTags.Items.AMMO;
import static slimeknights.tconstruct.common.TinkerTags.Items.ANCIENT_TOOLS;
import static slimeknights.tconstruct.common.TinkerTags.Items.AOE;
import static slimeknights.tconstruct.common.TinkerTags.Items.ARMOR;
import static slimeknights.tconstruct.common.TinkerTags.Items.BALLISTAS;
import static slimeknights.tconstruct.common.TinkerTags.Items.BALLISTA_AMMO;
import static slimeknights.tconstruct.common.TinkerTags.Items.BANNER;
import static slimeknights.tconstruct.common.TinkerTags.Items.BASIC_ARMOR;
import static slimeknights.tconstruct.common.TinkerTags.Items.BONUS_SLOTS;
import static slimeknights.tconstruct.common.TinkerTags.Items.BOOK_ARMOR;
import static slimeknights.tconstruct.common.TinkerTags.Items.BOOTS;
import static slimeknights.tconstruct.common.TinkerTags.Items.BOWS;
import static slimeknights.tconstruct.common.TinkerTags.Items.BROAD_RANGED;
import static slimeknights.tconstruct.common.TinkerTags.Items.BROAD_TOOLS;
import static slimeknights.tconstruct.common.TinkerTags.Items.CHESTPLATES;
import static slimeknights.tconstruct.common.TinkerTags.Items.CROSSBOWS;
import static slimeknights.tconstruct.common.TinkerTags.Items.DURABILITY;
import static slimeknights.tconstruct.common.TinkerTags.Items.DYEABLE;
import static slimeknights.tconstruct.common.TinkerTags.Items.EMBELLISHMENT_WOOD;
import static slimeknights.tconstruct.common.TinkerTags.Items.FANTASTIC_ARMOR;
import static slimeknights.tconstruct.common.TinkerTags.Items.FISHING_RODS;
import static slimeknights.tconstruct.common.TinkerTags.Items.GADGETRY_ARMOR;
import static slimeknights.tconstruct.common.TinkerTags.Items.HARVEST;
import static slimeknights.tconstruct.common.TinkerTags.Items.HARVEST_PRIMARY;
import static slimeknights.tconstruct.common.TinkerTags.Items.HELD;
import static slimeknights.tconstruct.common.TinkerTags.Items.HELD_ARMOR;
import static slimeknights.tconstruct.common.TinkerTags.Items.HELMETS;
import static slimeknights.tconstruct.common.TinkerTags.Items.HIDDEN_IN_RECIPE_VIEWERS;
import static slimeknights.tconstruct.common.TinkerTags.Items.INTERACTABLE;
import static slimeknights.tconstruct.common.TinkerTags.Items.INTERACTABLE_ARMOR;
import static slimeknights.tconstruct.common.TinkerTags.Items.INTERACTABLE_CHARGE;
import static slimeknights.tconstruct.common.TinkerTags.Items.INTERACTABLE_CHARGE_MODIFIER;
import static slimeknights.tconstruct.common.TinkerTags.Items.INTERACTABLE_DUAL;
import static slimeknights.tconstruct.common.TinkerTags.Items.INTERACTABLE_LEFT;
import static slimeknights.tconstruct.common.TinkerTags.Items.INTERACTABLE_RIGHT;
import static slimeknights.tconstruct.common.TinkerTags.Items.LAUNCHERS;
import static slimeknights.tconstruct.common.TinkerTags.Items.LEGGINGS;
import static slimeknights.tconstruct.common.TinkerTags.Items.LONGBOWS;
import static slimeknights.tconstruct.common.TinkerTags.Items.LOOT_CAPABLE_TOOL;
import static slimeknights.tconstruct.common.TinkerTags.Items.MELEE;
import static slimeknights.tconstruct.common.TinkerTags.Items.MELEE_PRIMARY;
import static slimeknights.tconstruct.common.TinkerTags.Items.MELEE_WEAPON;
import static slimeknights.tconstruct.common.TinkerTags.Items.MIGHTY_ARMOR;
import static slimeknights.tconstruct.common.TinkerTags.Items.MODIFIABLE;
import static slimeknights.tconstruct.common.TinkerTags.Items.MULTIPART_TOOL;
import static slimeknights.tconstruct.common.TinkerTags.Items.PARRY;
import static slimeknights.tconstruct.common.TinkerTags.Items.PUNY_ARMOR;
import static slimeknights.tconstruct.common.TinkerTags.Items.RANGED;
import static slimeknights.tconstruct.common.TinkerTags.Items.RANGED_BOUNCE;
import static slimeknights.tconstruct.common.TinkerTags.Items.RANGED_POWER;
import static slimeknights.tconstruct.common.TinkerTags.Items.RANGED_QUICK_CHARGE;
import static slimeknights.tconstruct.common.TinkerTags.Items.SHIELDS;
import static slimeknights.tconstruct.common.TinkerTags.Items.SINGLEPART_TOOL;
import static slimeknights.tconstruct.common.TinkerTags.Items.SINGLE_USE;
import static slimeknights.tconstruct.common.TinkerTags.Items.SKULLS;
import static slimeknights.tconstruct.common.TinkerTags.Items.SMALL_RANGED;
import static slimeknights.tconstruct.common.TinkerTags.Items.SMALL_TOOLS;
import static slimeknights.tconstruct.common.TinkerTags.Items.SPECIAL_TOOLS;
import static slimeknights.tconstruct.common.TinkerTags.Items.STAFFS;
import static slimeknights.tconstruct.common.TinkerTags.Items.STONE_HARVEST;
import static slimeknights.tconstruct.common.TinkerTags.Items.SWAPPABLE_SKULLS;
import static slimeknights.tconstruct.common.TinkerTags.Items.SWORD;
import static slimeknights.tconstruct.common.TinkerTags.Items.THROWN_AMMO;
import static slimeknights.tconstruct.common.TinkerTags.Items.TOOL_PARTS;
import static slimeknights.tconstruct.common.TinkerTags.Items.TRADER_TOOLS;
import static slimeknights.tconstruct.common.TinkerTags.Items.TRIM;
import static slimeknights.tconstruct.common.TinkerTags.Items.TRIM_NO_PATTERN;
import static slimeknights.tconstruct.common.TinkerTags.Items.UNARMED;
import static slimeknights.tconstruct.common.TinkerTags.Items.UNRECYCLABLE;
import static slimeknights.tconstruct.common.TinkerTags.Items.UNSALVAGABLE;
import static slimeknights.tconstruct.common.TinkerTags.Items.UNSWAPPABLE;
import static slimeknights.tconstruct.common.TinkerTags.Items.UNSWAPPABLE_PARTS;
import static slimeknights.tconstruct.common.TinkerTags.Items.UNSWAPPABLE_TOOLS;
import static slimeknights.tconstruct.common.TinkerTags.Items.WORN_ARMOR;

@SuppressWarnings({"unchecked", "removal"})
public class ItemTagProvider extends FabricTagProvider.ItemTagProvider {
  /** Twlight forest uncrafting table blacklist */
  private static final TagKey<Item> BANNED_UNCRAFTABLE = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("twilightforest", "banned_uncraftables"));

  /* Glass tags: colorless and tinted are shared with other mods, the rest were removed from NeoForge in 1.21 and are recreated here */
  private static final TagKey<Block> GLASS_SILICA_BLOCK = TagKey.create(Registries.BLOCK, commonResource("glass/silica"));
  private static final TagKey<Item> GLASS_SILICA_ITEM = TagKey.create(Registries.ITEM, commonResource("glass/silica"));
  private static final TagKey<Block> GLASS_TINTED_BLOCK = TagKey.create(Registries.BLOCK, commonResource("glass_blocks/tinted"));
  private static final TagKey<Item> GLASS_TINTED_ITEM = TagKey.create(Registries.ITEM, commonResource("glass_blocks/tinted"));
  private static final TagKey<Block> GLASS_COLORLESS_BLOCK = TagKey.create(Registries.BLOCK, commonResource("glass_blocks/colorless"));
  private static final TagKey<Item> GLASS_COLORLESS_ITEM = TagKey.create(Registries.ITEM, commonResource("glass_blocks/colorless"));
  private static final TagKey<Block> STAINED_GLASS_BLOCK = TagKey.create(Registries.BLOCK, commonResource("stained_glass"));
  private static final TagKey<Item> STAINED_GLASS_ITEM = TagKey.create(Registries.ITEM, commonResource("stained_glass"));
  private static final TagKey<Block> STAINED_GLASS_PANES_BLOCK = TagKey.create(Registries.BLOCK, commonResource("stained_glass_panes"));
  private static final TagKey<Item> STAINED_GLASS_PANES_ITEM = TagKey.create(Registries.ITEM, commonResource("stained_glass_panes"));
  private final Function<ResourceLocation,FabricTagBuilder> MAKE_TAG = tag -> getOrCreateTagBuilder(TagKey.create(Registries.ITEM, tag));

  public ItemTagProvider(FabricDataOutput output, CompletableFuture<Provider> lookupProvider, BlockTagProvider blockTagProvider) {
    super(output, lookupProvider, blockTagProvider);
  }

  @Override
  protected void addTags(HolderLookup.Provider lookupProvider) {
    //? if <1.21 {
    /*ConventionalTags.addContents(ConventionalTags.Items.CONTENTS, this::getOrCreateTagBuilder);
    *///?}
    this.addCommon();
    this.addWorld();
    this.addSmeltery();
    this.addTools();
  }

  @SuppressWarnings("unchecked")
  private void addCommon() {
    this.getOrCreateTagBuilder(TinkerTags.Items.TINKERS_GUIDES)
        .add(TinkerCommons.materialsAndYou.get(), TinkerCommons.tinkersGadgetry.get(),
             TinkerCommons.punySmelting.get(), TinkerCommons.mightySmelting.get(),
             TinkerCommons.fantasticFoundry.get(), TinkerCommons.encyclopedia.get());
    this.getOrCreateTagBuilder(ItemTags.LECTERN_BOOKS).forceAddTag(TinkerTags.Items.TINKERS_GUIDES);
    this.getOrCreateTagBuilder(ItemTags.BOOKSHELF_BOOKS).forceAddTag(TinkerTags.Items.TINKERS_GUIDES);
    this.getOrCreateTagBuilder(TinkerTags.Items.GUIDEBOOKS).forceAddTag(TinkerTags.Items.TINKERS_GUIDES);
    this.getOrCreateTagBuilder(TinkerTags.Items.BOOKS).forceAddTag(TinkerTags.Items.GUIDEBOOKS);

    FabricTagBuilder slimeballs = this.getOrCreateTagBuilder(ConventionalItemTags.SLIME_BALLS);
    FabricTagBuilder slimeballAmmo = this.getOrCreateTagBuilder(TinkerTags.Items.SLIMEBALL_AMMO);
    for (SlimeType type : SlimeType.values()) {
      slimeballs.forceAddTag(type.getSlimeballTag());
      slimeballAmmo.forceAddTag(type.getSlimeballTag());
    }
    TinkerCommons.slimeball.forEach((type, ball) -> this.getOrCreateTagBuilder(type.getSlimeballTag()).add(ball));
    this.getOrCreateTagBuilder(TinkerTags.Items.SLIMEBALL_AMMO).add(Items.MAGMA_CREAM);

    this.getOrCreateTagBuilder(ConventionalItemTags.INGOTS).add(TinkerSmeltery.searedBrick.get(), TinkerSmeltery.scorchedBrick.get(), TinkerToolParts.fakeIngot.get()).forceAddTag(TinkerTags.Items.INGOTS_NETHERITE_SCRAP);
    this.getOrCreateTagBuilder(ConventionalItemTags.NUGGETS).forceAddTag(TinkerTags.Items.NUGGETS_COPPER)
      .forceAddTag(TinkerTags.Items.NUGGETS_NETHERITE)
      .forceAddTag(TinkerTags.Items.NUGGETS_NETHERITE_SCRAP);
    this.getOrCreateTagBuilder(TinkerTags.Items.BONES).add(Items.BONE);
    this.getOrCreateTagBuilder(TinkerTags.Items.WITHER_BONES).add(TinkerMaterials.necroticBone.get()).forceAddTag(TinkerTags.Items.WEIRD_WITHER_BONES_TAG);
    this.getOrCreateTagBuilder(TinkerTags.Items.WEIRD_WITHER_BONES_TAG).add(TinkerMaterials.necroticBone.get());

    this.getOrCreateTagBuilder(TinkerTags.Items.NUGGETS_COPPER).add(TinkerMaterials.copperNugget.get());
    this.getOrCreateTagBuilder(TinkerTags.Items.INGOTS_NETHERITE_SCRAP).add(Items.NETHERITE_SCRAP);
    this.getOrCreateTagBuilder(TinkerTags.Items.NUGGETS_NETHERITE).add(TinkerMaterials.netheriteNugget.get());
    this.getOrCreateTagBuilder(TinkerTags.Items.NUGGETS_NETHERITE_SCRAP).add(TinkerMaterials.debrisNugget.get());

    this.getOrCreateTagBuilder(TinkerTags.Items.STEEL_SHARD).add(TinkerWorld.steelShard.get());
    this.getOrCreateTagBuilder(TinkerTags.Items.COBALT_SHARD).add(TinkerWorld.cobaltShard.get());
    this.getOrCreateTagBuilder(TinkerTags.Items.KNIGHTMETAL_SHARD).add(TinkerWorld.knightmetalShard.get());

    // ores
    addMetalTags(TinkerMaterials.steel);
    addMetalTags(TinkerMaterials.cobalt);
    // tier 3
    addMetalTags(TinkerMaterials.slimesteel);
    addMetalTags(TinkerMaterials.amethystBronze);
    addMetalTags(TinkerMaterials.roseGold);
    addMetalTags(TinkerMaterials.pigIron);
    // tier 4
    addMetalTags(TinkerMaterials.cinderslime);
    addMetalTags(TinkerMaterials.queensSlime);
    addMetalTags(TinkerMaterials.manyullyn);
    addMetalTags(TinkerMaterials.hepatizon);
    addMetalTags(TinkerMaterials.soulsteel);
    // tier 5
    addMetalTags(TinkerMaterials.knightmetal);
    addMetalTags(TinkerMaterials.knightslime);
    this.copy(ConventionalBlockTags.STORAGE_BLOCKS, ConventionalItemTags.STORAGE_BLOCKS);
    this.copy(slimeknights.tconstruct.common.data.tags.BlockTagProvider.STORAGE_BLOCKS_QUARTZ, TagKey.create(Registries.ITEM, commonResource("storage_blocks/quartz")));
    this.copy(slimeknights.tconstruct.common.data.tags.BlockTagProvider.STORAGE_BLOCKS_AMETHYST, TagKey.create(Registries.ITEM, commonResource("storage_blocks/amethyst")));

    // glass
    copy(ConventionalBlockTags.GLASS_BLOCKS, ConventionalItemTags.GLASS_BLOCKS);
    copy(ConventionalBlockTags.GLASS_PANES, ConventionalItemTags.GLASS_PANES);
    copy(GLASS_SILICA_BLOCK, GLASS_SILICA_ITEM);
    copy(GLASS_TINTED_BLOCK, GLASS_TINTED_ITEM);
    copy(TinkerTags.Blocks.GLASS_PANES_SILICA, TinkerTags.Items.GLASS_PANES_SILICA);
    copy(GLASS_COLORLESS_BLOCK, GLASS_COLORLESS_ITEM);
    copy(ConventionalBlockTags.GLASS_PANES_COLORLESS, ConventionalItemTags.GLASS_PANES_COLORLESS);
    copy(STAINED_GLASS_BLOCK, STAINED_GLASS_ITEM);
    copy(STAINED_GLASS_PANES_BLOCK, STAINED_GLASS_PANES_ITEM);
    for (DyeColor color : DyeColor.values()) {
      ResourceLocation name = commonResource("glass/" + color.getSerializedName());
      copy(TagKey.create(Registries.BLOCK, name), TagKey.create(Registries.ITEM, name));
      name = commonResource("glass_panes/" + color.getSerializedName());
      copy(TagKey.create(Registries.BLOCK, name), TagKey.create(Registries.ITEM, name));
    }

    copy(TinkerTags.Blocks.WORKBENCHES, TinkerTags.Items.WORKBENCHES);
    copy(TinkerTags.Blocks.TABLES, TinkerTags.Items.TABLES);
    copy(TinkerTags.Blocks.WORKSTATION_ROCK, TinkerTags.Items.WORKSTATION_ROCK);
    copy(TinkerTags.Blocks.ANVIL_METAL, TinkerTags.Items.ANVIL_METAL);
    copy(TinkerTags.Blocks.PLANKLIKE, TinkerTags.Items.PLANKLIKE);

    // piglins like gold and dislike zombie piglin heads
    this.getOrCreateTagBuilder(ItemTags.PIGLIN_LOVED)
        .add(TinkerModifiers.goldReinforcement.get(), TinkerGadgets.itemFrame.get(FrameType.GOLD), TinkerGadgets.itemFrame.get(FrameType.REVERSED_GOLD), TinkerFluids.moltenGold.asItem(), TinkerCommons.goldBars.asItem(), TinkerCommons.goldPlatform.asItem())
        .forceAddTag(TinkerTags.Items.GOLD_CASTS);
    this.getOrCreateTagBuilder(ItemTags.PIGLIN_REPELLENTS).add(TinkerWorld.headItems.get(TinkerHeadType.ZOMBIFIED_PIGLIN));

    // beacons are happy to accept any expensive ingots
    // mirrors the block list
    this.getOrCreateTagBuilder(ItemTags.BEACON_PAYMENT_ITEMS).forceAddTag(// ores
      TinkerMaterials.steel.getIngotTag())
      .forceAddTag(TinkerMaterials.cobalt.getIngotTag())
      .forceAddTag(// tier 3
      TinkerMaterials.slimesteel.getIngotTag())
      .forceAddTag(// tier 4
      TinkerMaterials.cinderslime.getIngotTag())
      .forceAddTag(TinkerMaterials.queensSlime.getIngotTag())
      .forceAddTag(TinkerMaterials.manyullyn.getIngotTag())
      .forceAddTag(TinkerMaterials.hepatizon.getIngotTag())
      .forceAddTag(TinkerMaterials.knightmetal.getIngotTag())
      .forceAddTag(TinkerMaterials.knightslime.getIngotTag());

    this.copy(TinkerTags.Blocks.COPPER_PLATFORMS, TinkerTags.Items.COPPER_PLATFORMS);

    this.getOrCreateTagBuilder(MantleTags.Items.SPLASH_BOTTLE).add(TinkerFluids.splashBottle.get());
    this.getOrCreateTagBuilder(MantleTags.Items.LINGERING_BOTTLE).add(TinkerFluids.lingeringBottle.get());

    // trim materials
    this.getOrCreateTagBuilder(ItemTags.TRIM_MATERIALS).add(
      TinkerMaterials.slimesteel.getIngot(), TinkerMaterials.amethystBronze.getIngot(), TinkerMaterials.pigIron.getIngot(), TinkerMaterials.roseGold.getIngot(),
      TinkerMaterials.steel.getIngot(), TinkerMaterials.cobalt.getIngot(), TinkerMaterials.manyullyn.getIngot(), TinkerMaterials.hepatizon.getIngot(), TinkerMaterials.cinderslime.getIngot(), TinkerMaterials.queensSlime.getIngot(),
      TinkerMaterials.knightmetal.getIngot(), TinkerMaterials.knightslime.getIngot(),
      TinkerWorld.earthGeode.asItem(), TinkerWorld.skyGeode.asItem(), TinkerWorld.ichorGeode.asItem(), TinkerWorld.enderGeode.asItem()
    );

    this.getOrCreateTagBuilder(TinkerTags.Items.TREE_ATTACHMENTS).add(TinkerWorld.slimeSapling.get(FoliageType.ENDER).asItem());

    // items to fully hide from JEI
    FabricTagBuilder hidden = getOrCreateTagBuilder(HIDDEN_IN_RECIPE_VIEWERS);
    hidden.add(
      // internal item for modifiers
      TinkerTools.crystalshotItem.asItem(),
      // unused future fluids
      TinkerFluids.moltenSoulsteel.asItem()
    );
    // unused future material items
    TinkerMaterials.soulsteel.forEach(item -> hidden.add(item.asItem()));
    // ichor foliage
    hidden.add(
      TinkerWorld.slimeLeaves.get(FoliageType.ICHOR).asItem(),
      TinkerWorld.slimeTallGrass.get(FoliageType.ICHOR).asItem(),
      TinkerWorld.slimeFern.get(FoliageType.ICHOR).asItem(),
      TinkerWorld.slimeSapling.get(FoliageType.ICHOR).asItem(),
      TinkerWorld.slimeGrassSeeds.get(FoliageType.ICHOR).asItem()
    );
    for (DirtType dirtType : DirtType.values()) {
      hidden.add(TinkerWorld.slimeGrass.get(dirtType).get(FoliageType.ICHOR).asItem());
    }
  }

  private void addWorld() {
    FabricTagBuilder heads = this.getOrCreateTagBuilder(ItemTags.SKULLS);
    heads.add(Items.PIGLIN_HEAD);
    TinkerWorld.heads.forEach(head -> heads.add(head.asItem()));

    this.copy(TinkerTags.Blocks.SLIME_BLOCK, TinkerTags.Items.SLIME_BLOCK);
    this.copy(TinkerTags.Blocks.CONGEALED_SLIME, TinkerTags.Items.CONGEALED_SLIME);
    this.copy(TinkerTags.Blocks.SLIMY_LOGS, TinkerTags.Items.SLIMY_LOGS);
    this.copy(TinkerTags.Blocks.SLIMY_PLANKS, TinkerTags.Items.SLIMY_PLANKS);
    this.copy(TinkerTags.Blocks.SLIMY_LEAVES, TinkerTags.Items.SLIMY_LEAVES);
    this.copy(TinkerTags.Blocks.SLIMY_VINES, TinkerTags.Items.SLIMY_VINES);
    this.copy(TinkerTags.Blocks.SLIMY_SAPLINGS, TinkerTags.Items.SLIMY_SAPLINGS);
    this.copy(TinkerTags.Blocks.ENDERBARK_ROOTS, TinkerTags.Items.ENDERBARK_ROOTS);
    this.copy(BlockTags.LEAVES, ItemTags.LEAVES);
    this.copy(BlockTags.SAPLINGS, ItemTags.SAPLINGS);

    this.copy(ConventionalBlockTags.ORES, ConventionalItemTags.ORES);
    this.copy(ConventionalBlockTags.ORE_RATES_SINGULAR, ConventionalItemTags.ORE_RATES_SINGULAR);
    this.copy(ConventionalBlockTags.ORES_IN_GROUND_NETHERRACK, ConventionalItemTags.ORES_IN_GROUND_NETHERRACK);
    this.copy(TinkerTags.Blocks.ORES_COBALT, TinkerTags.Items.ORES_COBALT);
    this.copy(TinkerTags.Blocks.RAW_BLOCK_COBALT, TinkerTags.Items.RAW_BLOCK_COBALT);
    this.getOrCreateTagBuilder(TinkerTags.Items.RAW_COBALT).add(TinkerWorld.rawCobalt.get());
    this.getOrCreateTagBuilder(ConventionalItemTags.RAW_MATERIALS).forceAddTag(TinkerTags.Items.RAW_COBALT);

    // wood
    this.addNonFlammableTag(TinkerWorld.greenheart);
    this.addNonFlammableTag(TinkerWorld.skyroot);
    this.addNonFlammableTag(TinkerWorld.bloodshroom);
    this.addNonFlammableTag(TinkerWorld.enderbark);
    // planks
    this.copy(BlockTags.PLANKS, ItemTags.PLANKS);
    this.copy(BlockTags.WOODEN_SLABS, ItemTags.WOODEN_SLABS);
    this.copy(BlockTags.WOODEN_STAIRS, ItemTags.WOODEN_STAIRS);
    // logs
    this.copy(TinkerWorld.greenheart.getLogBlockTag(), TinkerWorld.greenheart.getLogItemTag());
    this.copy(TinkerWorld.skyroot.getLogBlockTag(), TinkerWorld.skyroot.getLogItemTag());
    this.copy(TinkerWorld.bloodshroom.getLogBlockTag(), TinkerWorld.bloodshroom.getLogItemTag());
    this.copy(TinkerWorld.enderbark.getLogBlockTag(), TinkerWorld.enderbark.getLogItemTag());
    this.copy(BlockTags.LOGS, ItemTags.LOGS);
    // no burnable woods presently
    //this.copy(BlockTags.LOGS_THAT_BURN, ItemTags.LOGS_THAT_BURN);
    // doors
    this.copy(BlockTags.WOODEN_FENCES, ItemTags.WOODEN_FENCES);
    this.copy(BlockTags.FENCE_GATES, ItemTags.FENCE_GATES);
    this.copy(ConventionalBlockTags.WOODEN_FENCES, ConventionalItemTags.WOODEN_FENCES);
    this.copy(ConventionalBlockTags.WOODEN_FENCE_GATES, ConventionalItemTags.WOODEN_FENCE_GATES);
    this.copy(BlockTags.WOODEN_DOORS, ItemTags.WOODEN_DOORS);
    this.copy(BlockTags.WOODEN_TRAPDOORS, ItemTags.WOODEN_TRAPDOORS);
    // redstone
    this.copy(BlockTags.WOODEN_BUTTONS, ItemTags.WOODEN_BUTTONS);
    this.copy(BlockTags.WOODEN_PRESSURE_PLATES, ItemTags.WOODEN_PRESSURE_PLATES);
    this.copy(BlockTags.STANDING_SIGNS, ItemTags.SIGNS);
    this.copy(BlockTags.CEILING_HANGING_SIGNS, ItemTags.HANGING_SIGNS);
  }

  private void addTools() {
    // stone
    addToolTags(TinkerTools.pickaxe,      MULTIPART_TOOL, DURABILITY, HARVEST_PRIMARY, STONE_HARVEST, MELEE_WEAPON,  INTERACTABLE_RIGHT, AOE, CLUSTER_MAX_HARVESTABLES, SMALL_TOOLS, BONUS_SLOTS, ItemTags.PICKAXES);
    addToolTags(TinkerTools.sledgeHammer, MULTIPART_TOOL, DURABILITY, HARVEST_PRIMARY, STONE_HARVEST, MELEE_PRIMARY, INTERACTABLE_RIGHT, AOE, CLUSTER_MAX_HARVESTABLES, BROAD_TOOLS, BONUS_SLOTS, ItemTags.PICKAXES);
    addToolTags(TinkerTools.veinHammer,   MULTIPART_TOOL, DURABILITY, HARVEST_PRIMARY, STONE_HARVEST, MELEE_WEAPON,  INTERACTABLE_RIGHT, AOE, CLUSTER_MAX_HARVESTABLES, BROAD_TOOLS, BONUS_SLOTS, ItemTags.PICKAXES);
    // dirtD
    addToolTags(TinkerTools.mattock,   MULTIPART_TOOL, DURABILITY, HARVEST_PRIMARY, MELEE_WEAPON, INTERACTABLE_RIGHT, AOE, SMALL_TOOLS, BONUS_SLOTS, ItemTags.SHOVELS, ItemTags.AXES);
    addToolTags(TinkerTools.pickadze,  MULTIPART_TOOL, DURABILITY, HARVEST_PRIMARY, MELEE_WEAPON, INTERACTABLE_RIGHT, AOE, SMALL_TOOLS, BONUS_SLOTS, ItemTags.SHOVELS, STONE_HARVEST, ItemTags.PICKAXES);
    addToolTags(TinkerTools.excavator, MULTIPART_TOOL, DURABILITY, HARVEST_PRIMARY, MELEE_WEAPON, INTERACTABLE_RIGHT, AOE, BROAD_TOOLS, BONUS_SLOTS, ItemTags.SHOVELS);
    // wood
    addToolTags(TinkerTools.handAxe,  MULTIPART_TOOL, DURABILITY, HARVEST_PRIMARY, MELEE_PRIMARY, INTERACTABLE_RIGHT, AOE, SMALL_TOOLS, BONUS_SLOTS, ItemTags.AXES);
    addToolTags(TinkerTools.broadAxe, MULTIPART_TOOL, DURABILITY, HARVEST_PRIMARY, MELEE_PRIMARY, INTERACTABLE_RIGHT, AOE, BROAD_TOOLS, BONUS_SLOTS, ItemTags.AXES);
    // plants
    addToolTags(TinkerTools.kama,   MULTIPART_TOOL, DURABILITY, HARVEST_PRIMARY, MELEE_WEAPON,  INTERACTABLE_RIGHT, AOE, SMALL_TOOLS, BONUS_SLOTS, ItemTags.HOES);
    addToolTags(TinkerTools.scythe, MULTIPART_TOOL, DURABILITY, HARVEST_PRIMARY, MELEE_PRIMARY, INTERACTABLE_RIGHT, AOE, BROAD_TOOLS, BONUS_SLOTS, ItemTags.HOES);
    // sword
    addToolTags(TinkerTools.dagger,  MULTIPART_TOOL, DURABILITY, HARVEST, MELEE_PRIMARY, INTERACTABLE_RIGHT, PARRY, SMALL_TOOLS, BONUS_SLOTS, ItemTags.SWORDS, UNSALVAGABLE);
    addToolTags(TinkerTools.sword,   MULTIPART_TOOL, DURABILITY, HARVEST, MELEE_PRIMARY, INTERACTABLE_RIGHT, SWORD, SMALL_TOOLS, BONUS_SLOTS, ItemTags.SWORDS, AOE);
    addToolTags(TinkerTools.cleaver, MULTIPART_TOOL, DURABILITY, HARVEST, MELEE_PRIMARY, INTERACTABLE_RIGHT, SWORD, BROAD_TOOLS, BONUS_SLOTS, ItemTags.SWORDS, AOE);
    // ranged
    addToolTags(TinkerTools.crossbow,   MULTIPART_TOOL, DURABILITY, MELEE_WEAPON, CROSSBOWS,    INTERACTABLE_LEFT,  SMALL_RANGED, BONUS_SLOTS, ConventionalItemTags.CROSSBOW_TOOLS);
    addToolTags(TinkerTools.longbow,    MULTIPART_TOOL, DURABILITY, MELEE_WEAPON, LONGBOWS,     INTERACTABLE_LEFT,  BROAD_RANGED, BONUS_SLOTS, ConventionalItemTags.BOW_TOOLS, BALLISTAS);
    addToolTags(TinkerTools.fishingRod, MULTIPART_TOOL, DURABILITY, MELEE_WEAPON, FISHING_RODS, INTERACTABLE_DUAL,  SMALL_RANGED, BONUS_SLOTS, ConventionalItemTags.FISHING_ROD_TOOLS);
    addToolTags(TinkerTools.javelin,    MULTIPART_TOOL, DURABILITY, MELEE_PRIMARY, RANGED,      INTERACTABLE_RIGHT, BROAD_RANGED, BONUS_SLOTS, ConventionalItemTags.SPEAR_TOOLS);
    addToolTags(TinkerTools.arrow,       MULTIPART_TOOL, AMMO,        UNSALVAGABLE, UNSWAPPABLE, SINGLE_USE, DYEABLE, ItemTags.ARROWS);
    addToolTags(TinkerTools.shuriken,    MULTIPART_TOOL, THROWN_AMMO, UNSALVAGABLE, UNSWAPPABLE, SINGLE_USE);
    addToolTags(TinkerTools.throwingAxe, MULTIPART_TOOL, THROWN_AMMO, UNSALVAGABLE, UNSWAPPABLE, SINGLE_USE);
    // specialized
    addToolTags(TinkerTools.flintAndBrick, DURABILITY, MELEE_WEAPON, INTERACTABLE_RIGHT, AOE, SMALL_TOOLS, BONUS_SLOTS);
    addToolTags(TinkerTools.skyStaff,      DURABILITY, STAFFS, SPECIAL_TOOLS, HELD_ARMOR, INTERACTABLE_DUAL, AOE, DYEABLE, EMBELLISHMENT_WOOD, BONUS_SLOTS);
    addToolTags(TinkerTools.earthStaff,    DURABILITY, STAFFS, SPECIAL_TOOLS, HELD_ARMOR, INTERACTABLE_DUAL, AOE, DYEABLE, EMBELLISHMENT_WOOD, BONUS_SLOTS);
    addToolTags(TinkerTools.ichorStaff,    DURABILITY, STAFFS, SPECIAL_TOOLS, HELD_ARMOR, INTERACTABLE_DUAL, AOE, DYEABLE, EMBELLISHMENT_WOOD, BONUS_SLOTS);
    addToolTags(TinkerTools.enderStaff,    DURABILITY, STAFFS, SPECIAL_TOOLS, HELD_ARMOR, INTERACTABLE_DUAL, AOE, DYEABLE, EMBELLISHMENT_WOOD, BONUS_SLOTS);
    // ancient
    addToolTags(TinkerTools.meltingPan, MULTIPART_TOOL, DURABILITY, ANCIENT_TOOLS, TRADER_TOOLS, HARVEST_PRIMARY, STAFFS, HELD_ARMOR, INTERACTABLE_DUAL, AOE, BONUS_SLOTS);
    addToolTags(TinkerTools.warPick,    MULTIPART_TOOL, DURABILITY, ANCIENT_TOOLS, TRADER_TOOLS, HARVEST_PRIMARY, STONE_HARVEST, MELEE_WEAPON, HELD, AOE, CLUSTER_MAX_HARVESTABLES, CROSSBOWS, BONUS_SLOTS, ItemTags.PICKAXES, ConventionalItemTags.CROSSBOW_TOOLS);
    addToolTags(TinkerTools.battlesign, MULTIPART_TOOL, DURABILITY, ANCIENT_TOOLS, TRADER_TOOLS, MELEE_PRIMARY, SHIELDS, BONUS_SLOTS, ConventionalItemTags.SHIELD_TOOLS);
    addToolTags(TinkerTools.swasher,    MULTIPART_TOOL, DURABILITY, ANCIENT_TOOLS, TRADER_TOOLS, HARVEST, MELEE_PRIMARY, LAUNCHERS, HELD, BONUS_SLOTS, ItemTags.SWORDS, RANGED_POWER, RANGED_QUICK_CHARGE, RANGED_BOUNCE, INTERACTABLE_CHARGE_MODIFIER);
    optionalToolTags(TinkerTools.minotaurAxe, MULTIPART_TOOL, DURABILITY, ANCIENT_TOOLS, HARVEST_PRIMARY, MELEE_PRIMARY, INTERACTABLE_RIGHT, AOE, BONUS_SLOTS, ItemTags.AXES);

    // armor
    addArmorTags(TinkerTools.travelersGear, MULTIPART_TOOL, DURABILITY, BONUS_SLOTS, DYEABLE, TRIM, UNRECYCLABLE, ItemTags.FREEZE_IMMUNE_WEARABLES);
    addArmorTags(TinkerTools.plateArmor,    MULTIPART_TOOL, DURABILITY, BONUS_SLOTS, DYEABLE, TRIM);
    addArmorTags(TinkerTools.slimesuit,     DURABILITY, BONUS_SLOTS, DYEABLE, TRIM, UNRECYCLABLE);
    FabricTagBuilder multipart = getOrCreateTagBuilder(MULTIPART_TOOL);
    // iterate the object rather than ArmorItem.Type.values(), 1.21 added a BODY type that slimesuit does not have
    TinkerTools.slimesuit.forEach((type, item) -> {
      if (type != ArmorItem.Type.HELMET) {
        multipart.add(item);
      }
    });
    addToolTags(TinkerTools.slimeWings, DURABILITY, BONUS_SLOTS, DYEABLE, TRIM, UNRECYCLABLE, MULTIPART_TOOL, CHESTPLATES, ItemTags.CHEST_ARMOR);
    addToolTags(TinkerTools.slimesuit.get(ArmorItem.Type.HELMET), MULTIPART_TOOL, SWAPPABLE_SKULLS);

    // shields
    addToolTags(TinkerTools.travelersShield, DURABILITY, BONUS_SLOTS, SHIELDS, INTERACTABLE_LEFT, ConventionalItemTags.SHIELD_TOOLS, MULTIPART_TOOL, UNRECYCLABLE, BANNER, DYEABLE);
    addToolTags(TinkerTools.plateShield,     DURABILITY, BONUS_SLOTS, SHIELDS, INTERACTABLE_LEFT, ConventionalItemTags.SHIELD_TOOLS, MULTIPART_TOOL, UNRECYCLABLE, BANNER);

    // care about order for armor in the book
    getOrCreateTagBuilder(BASIC_ARMOR);
    FabricTagBuilder bookArmor = getOrCreateTagBuilder(PUNY_ARMOR);
    for (ArmorItem.Type slotType : new ArmorItem.Type[]{ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS}) { // 1.21 BODY type unused by Tinkers armor
      bookArmor.add(TinkerTools.travelersGear.get(slotType));
    }
    bookArmor.add(TinkerTools.travelersShield.get());
    for (ArmorItem.Type slotType : new ArmorItem.Type[]{ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS}) { // 1.21 BODY type unused by Tinkers armor
      bookArmor.add(TinkerTools.plateArmor.get(slotType));
    }
    bookArmor.add(TinkerTools.plateShield.get());
    getOrCreateTagBuilder(MIGHTY_ARMOR);
    getOrCreateTagBuilder(FANTASTIC_ARMOR);
    bookArmor = getOrCreateTagBuilder(GADGETRY_ARMOR);
    for (ArmorItem.Type slotType : new ArmorItem.Type[]{ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS}) { // 1.21 BODY type unused by Tinkers armor
      bookArmor.add(TinkerTools.slimesuit.get(slotType));
    }
    bookArmor.add(TinkerTools.slimeWings.asItem());
    getOrCreateTagBuilder(BOOK_ARMOR).forceAddTag(BASIC_ARMOR)
      .forceAddTag(PUNY_ARMOR)
      .forceAddTag(MIGHTY_ARMOR)
      .forceAddTag(FANTASTIC_ARMOR)
      .forceAddTag(GADGETRY_ARMOR);


    // add tags to other tags
    // harvest primary and stone harvest are both automatically harvest
    this.getOrCreateTagBuilder(TinkerTags.Items.HARVEST).forceAddTag(HARVEST_PRIMARY).forceAddTag(STONE_HARVEST);
    // melee nesting - currently most all sub-tags are held exclusive as they revolve around tool damage or having an item in hand
    this.getOrCreateTagBuilder(MELEE_WEAPON).forceAddTag(MELEE_PRIMARY)
      .forceAddTag(SWORD)
      .forceAddTag(PARRY);
    this.getOrCreateTagBuilder(AMMO).forceAddTag(THROWN_AMMO);
    // by default, this tag just redirects to melee weapon, but you can reconfigure it to suit your pack
    this.getOrCreateTagBuilder(BALLISTA_AMMO).forceAddTag(MELEE_WEAPON).forceAddTag(HARVEST);
    this.getOrCreateTagBuilder(MELEE).forceAddTag(MELEE_WEAPON).forceAddTag(UNARMED);
    // modifier helper tags
    this.getOrCreateTagBuilder(LOOT_CAPABLE_TOOL).forceAddTag(MELEE)
      .forceAddTag(HARVEST)
      .forceAddTag(FISHING_RODS);
    this.getOrCreateTagBuilder(UNARMED).forceAddTag(CHESTPLATES);
    this.getOrCreateTagBuilder(INTERACTABLE_RIGHT).forceAddTag(INTERACTABLE_DUAL);
    this.getOrCreateTagBuilder(INTERACTABLE_LEFT).forceAddTag(INTERACTABLE_DUAL);
    this.getOrCreateTagBuilder(INTERACTABLE_CHARGE_MODIFIER).forceAddTag(INTERACTABLE_RIGHT).forceAddTag(SHIELDS);
    this.getOrCreateTagBuilder(INTERACTABLE_CHARGE).forceAddTag(INTERACTABLE_CHARGE_MODIFIER).forceAddTag(BOWS);
    // interactable armor is mostly so some mod could disable all chestplate interactions in one swing
    this.getOrCreateTagBuilder(INTERACTABLE_ARMOR).forceAddTag(CHESTPLATES);
    // left and right handed are held, but not armor
    this.getOrCreateTagBuilder(HELD).forceAddTag(INTERACTABLE_RIGHT)
      .forceAddTag(INTERACTABLE_LEFT)
      .forceAddTag(HELD_ARMOR);
    this.getOrCreateTagBuilder(INTERACTABLE).forceAddTag(INTERACTABLE_LEFT)
      .forceAddTag(INTERACTABLE_RIGHT)
      .forceAddTag(INTERACTABLE_ARMOR);
    this.getOrCreateTagBuilder(WORN_ARMOR).forceAddTag(BOOTS)
      .forceAddTag(LEGGINGS)
      .forceAddTag(CHESTPLATES)
      .forceAddTag(HELMETS);
    this.getOrCreateTagBuilder(HELD_ARMOR).forceAddTag(SHIELDS);
    this.getOrCreateTagBuilder(ARMOR).forceAddTag(WORN_ARMOR).forceAddTag(HELD_ARMOR);
    this.getOrCreateTagBuilder(TRIM).forceAddTag(TRIM_NO_PATTERN);
    this.getOrCreateTagBuilder(TRIM_NO_PATTERN);
    this.getOrCreateTagBuilder(SKULLS).forceAddTag(SWAPPABLE_SKULLS);
    this.getOrCreateTagBuilder(AOE).forceAddTag(BOOTS); // boot walk modifiers
    this.getOrCreateTagBuilder(LAUNCHERS).forceAddTag(BOWS)
      .forceAddTag(STAFFS)
      .forceAddTag(FISHING_RODS);
    this.getOrCreateTagBuilder(RANGED).forceAddTag(LAUNCHERS)
      .forceAddTag(SMALL_RANGED)
      .forceAddTag(BROAD_RANGED);
    this.getOrCreateTagBuilder(BOWS).forceAddTag(LONGBOWS).forceAddTag(CROSSBOWS);
    this.getOrCreateTagBuilder(RANGED_POWER).forceAddTag(LONGBOWS)
      .forceAddTag(STAFFS)
      .forceAddTag(FISHING_RODS);
    this.getOrCreateTagBuilder(RANGED_QUICK_CHARGE).forceAddTag(CROSSBOWS)
      .forceAddTag(STAFFS)
      .forceAddTag(FISHING_RODS);
    this.getOrCreateTagBuilder(RANGED_BOUNCE).forceAddTag(LONGBOWS).forceAddTag(STAFFS);
    // TODO 1.21: consider dropping unsalvagable from this tag
    this.getOrCreateTagBuilder(UNRECYCLABLE).forceAddTag(UNSALVAGABLE).forceAddTag(ANCIENT_TOOLS); // ancient tools lack tool parts, but may have special override recipes to salvage
    this.getOrCreateTagBuilder(UNSWAPPABLE_TOOLS).forceAddTag(UNSWAPPABLE);
    this.getOrCreateTagBuilder(UNSWAPPABLE_PARTS).forceAddTag(UNSWAPPABLE);
    // headlight support
    this.getOrCreateTagBuilder(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("headlight", "headlight_helmets"))).forceAddTag(HELMETS);

    // general
    this.getOrCreateTagBuilder(MULTIPART_TOOL).addOptionalTag(SINGLEPART_TOOL);
    this.getOrCreateTagBuilder(MODIFIABLE).forceAddTag(MULTIPART_TOOL)
      .forceAddTag(DURABILITY)
      .forceAddTag(MELEE)
      .forceAddTag(HARVEST)
      .forceAddTag(RANGED)
      .forceAddTag(AMMO)
      .forceAddTag(AOE)
      .forceAddTag(HELD)
      .forceAddTag(BONUS_SLOTS);
    // disable parry mod on our items, we have our own modifier for that
    this.getOrCreateTagBuilder(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("parry", "excluded_shields"))).forceAddTag(HELD);

    // kamas are a shear type, when broken we don't pass it to loot tables
    this.getOrCreateTagBuilder(ConventionalItemTags.SHEAR_TOOLS).add(TinkerTools.kama.get());
    // mark kama and scythe for mods like thermal to use
    this.getOrCreateTagBuilder(TinkerTags.Items.SCYTHES).add(TinkerTools.kama.get(), TinkerTools.scythe.get());
    // nothing to blacklist, just want the empty tag so it appears in datapacks
    this.getOrCreateTagBuilder(TinkerTags.Items.AUTOSMELT_BLACKLIST);
    this.getOrCreateTagBuilder(TinkerTags.Items.AUTOSMELT_PLUS_BLACKLIST);

    // carrots and potatoes are not seeds in vanilla, so make a tag with them
    this.getOrCreateTagBuilder(TinkerTags.Items.SEEDS)
        .forceAddTag(ConventionalItemTags.SEEDS)
        .add(Items.CARROT, Items.POTATO, Items.NETHER_WART, Items.SWEET_BERRIES);

    // tags for modifiers
    copy(TinkerTags.Blocks.CHRYSOPHILITE_ORES, TinkerTags.Items.CHRYSOPHILITE_ORES);

    // tag for tool parts, mostly used by JEI right now
    this.getOrCreateTagBuilder(TinkerTags.Items.TOOL_PARTS).add(
      // arrow part bartering is weird as they have such low tiers
      TinkerToolParts.arrowHead.get(), TinkerToolParts.arrowShaft.get(), TinkerToolParts.fletching.get(),
      // slimesuit parts are pretty niche, not much you can do with them
      TinkerToolParts.ribcage.get(), TinkerToolParts.shell.get(), TinkerToolParts.laces.get(),
      // repair kit is not strictly a tool part, but this list just helps out JEI
      TinkerToolParts.repairKit.get(), TinkerToolParts.fakeIngot.get(), TinkerToolParts.fakeStorageBlock.asItem()
    ).forceAddTag(TinkerTags.Items.BARTERED_PARTS); // all bartered parts must be tool parts
    this.getOrCreateTagBuilder(TinkerTags.Items.BARTERED_PARTS)
        .add(
          TinkerToolParts.pickHead.get(), TinkerToolParts.hammerHead.get(),
          TinkerToolParts.smallAxeHead.get(), TinkerToolParts.broadAxeHead.get(),
          TinkerToolParts.smallBlade.get(), TinkerToolParts.broadBlade.get(),
          TinkerToolParts.adzeHead.get(), TinkerToolParts.largePlate.get(),
          TinkerToolParts.toolBinding.get(), TinkerToolParts.toughBinding.get(),
          TinkerToolParts.toolHandle.get(), TinkerToolParts.toughHandle.get(),
          TinkerToolParts.bowLimb.get(), TinkerToolParts.bowGrip.get(), TinkerToolParts.bowstring.get(),
          TinkerToolParts.maille.get(), TinkerToolParts.shieldCore.get())
        .add(TinkerToolParts.plating.values().toArray(new Item[0]));
    // tag for the part chest items
    this.getOrCreateTagBuilder(TinkerTags.Items.CHEST_PARTS).forceAddTag(TinkerTags.Items.TOOL_PARTS).add(TinkerSmeltery.dummyPlating.values().toArray(new Item[0]));

    FabricTagBuilder slimySeeds = this.getOrCreateTagBuilder(TinkerTags.Items.SLIMY_SEEDS);
    TinkerWorld.slimeGrassSeeds.values().forEach(slimySeeds::add);

    // contains any ground stones
    this.getOrCreateTagBuilder(TinkerTags.Items.STONESHIELDS)
        .forceAddTag(ConventionalItemTags.STONES)
        .forceAddTag(ConventionalItemTags.COBBLESTONES)
        .forceAddTag(ConventionalItemTags.SANDSTONE_BLOCKS)
        .forceAddTag(ConventionalItemTags.END_STONES)
        .forceAddTag(ConventionalItemTags.GRAVELS) // for shovels and axes to use
        .add(Items.NETHERRACK, Items.BASALT, Items.POLISHED_BASALT, Items.BLACKSTONE, Items.POLISHED_BLACKSTONE);
    this.getOrCreateTagBuilder(TinkerTags.Items.FIREBALLS).add(Items.FIRE_CHARGE);
    this.getOrCreateTagBuilder(TinkerTags.Items.TOOL_INVENTORY_BLACKLIST)
        .add(Items.BUNDLE, Items.SHULKER_BOX,
             Items.WHITE_SHULKER_BOX, Items.ORANGE_SHULKER_BOX, Items.MAGENTA_SHULKER_BOX, Items.LIGHT_BLUE_SHULKER_BOX,
             Items.YELLOW_SHULKER_BOX, Items.LIME_SHULKER_BOX, Items.PINK_SHULKER_BOX, Items.GRAY_SHULKER_BOX,
             Items.LIGHT_GRAY_SHULKER_BOX, Items.CYAN_SHULKER_BOX, Items.PURPLE_SHULKER_BOX, Items.BLUE_SHULKER_BOX,
             Items.BROWN_SHULKER_BOX, Items.GREEN_SHULKER_BOX, Items.RED_SHULKER_BOX, Items.BLACK_SHULKER_BOX);
    this.getOrCreateTagBuilder(TinkerTags.Items.THROWABLE)
      .add(Items.SNOWBALL, Items.EGG, Items.ENDER_PEARL, Items.SPLASH_POTION, Items.LINGERING_POTION, Items.EXPERIENCE_BOTTLE, Items.ENDER_EYE, Items.FIREWORK_ROCKET)
      .add(TinkerGadgets.efln.get(), TinkerGadgets.flintShuriken.get(), TinkerGadgets.quartzShuriken.get(), TinkerGadgets.glowBall.get())
      .forceAddTag(THROWN_AMMO);
    this.getOrCreateTagBuilder(TinkerTags.Items.WHITESTONE_INGOTS)
      .addOptionalTag(commonResource("ingots/aluminum"))
      .addOptionalTag(commonResource("ingots/tin"))
      .addOptionalTag(commonResource("ingots/zinc"))
      .addOptionalTag(commonResource("ingots/nickel"))
      .addOptionalTag(commonResource("ingots/chromium"))
      .addOptionalTag(commonResource("ingots/cadmium"));

    this.getOrCreateTagBuilder(TinkerTags.Items.VARIANT_PLANKS)
        .add(Items.CRIMSON_PLANKS, Items.WARPED_PLANKS)
        .forceAddTag(TinkerTags.Items.SLIMY_PLANKS);
    // the logs have "variants" as they have their own recipes
    this.getOrCreateTagBuilder(TinkerTags.Items.VARIANT_LOGS).forceAddTag(ItemTags.OAK_LOGS)
      .forceAddTag(ItemTags.SPRUCE_LOGS)
      .forceAddTag(ItemTags.BIRCH_LOGS)
      .forceAddTag(ItemTags.JUNGLE_LOGS)
      .forceAddTag(ItemTags.DARK_OAK_LOGS)
      .forceAddTag(ItemTags.ACACIA_LOGS)
      .forceAddTag(ItemTags.MANGROVE_LOGS)
      .forceAddTag(ItemTags.CHERRY_LOGS)
      .forceAddTag(ItemTags.CRIMSON_STEMS)
      .forceAddTag(ItemTags.WARPED_STEMS)
      .forceAddTag(TinkerTags.Items.SLIMY_LOGS);

    // part builder
    this.getOrCreateTagBuilder(TinkerTags.Items.DEFAULT_PATTERNS).add(TinkerTables.pattern.get());
    this.getOrCreateTagBuilder(TinkerTags.Items.REUSABLE_PATTERNS).forceAddTag(TinkerTags.Items.GOLD_CASTS).add(Items.ELYTRA);
    this.getOrCreateTagBuilder(TinkerTags.Items.PATTERNS)
        .forceAddTag(TinkerTags.Items.DEFAULT_PATTERNS)
        .forceAddTag(TinkerTags.Items.REUSABLE_PATTERNS)
        .forceAddTag(TinkerTags.Items.SAND_CASTS)
        .forceAddTag(TinkerTags.Items.RED_SAND_CASTS)
        .add(Items.SAND, Items.RED_SAND, TinkerFluids.venomBottle.get());
    // the Tinkers' chest is dyed through the vanilla dye recipe, which on 1.21 only accepts items in this tag
    this.getOrCreateTagBuilder(ItemTags.DYEABLE).add(TinkerTables.tinkersChest.asItem());

    // stone
    this.copy(TinkerTags.Blocks.STONE,      TinkerTags.Items.STONE);
    this.copy(TinkerTags.Blocks.GRANITE,    TinkerTags.Items.GRANITE);
    this.copy(TinkerTags.Blocks.DIORITE,    TinkerTags.Items.DIORITE);
    this.copy(TinkerTags.Blocks.ANDESITE,   TinkerTags.Items.ANDESITE);
    this.copy(TinkerTags.Blocks.BLACKSTONE, TinkerTags.Items.BLACKSTONE);
    this.copy(TinkerTags.Blocks.DEEPSLATE,  TinkerTags.Items.DEEPSLATE);
    this.copy(TinkerTags.Blocks.BASALT,     TinkerTags.Items.BASALT);

    // twilight forest
    this.getOrCreateTagBuilder(BANNED_UNCRAFTABLE).forceAddTag(MODIFIABLE).forceAddTag(TOOL_PARTS).add(
      TinkerTables.tinkersAnvil.asItem(), TinkerTables.scorchedAnvil.asItem(), TinkerTables.modifierWorktable.asItem()
    );
    String tf = "twilightforest";
    Function<String,ResourceLocation> trophy = name -> ResourceLocation.fromNamespaceAndPath(tf, name + "_trophy");
    this.getOrCreateTagBuilder(TinkerTags.Items.BOSS_TROPHIES)
      .addOptional(trophy.apply("naga"))
      .addOptional(trophy.apply("lich"))
      .addOptional(trophy.apply("minoshroom"))
      .addOptional(trophy.apply("hydra"))
      .addOptional(trophy.apply("knight_phantom"))
      .addOptional(trophy.apply("ur_ghast"))
      .addOptional(trophy.apply("alpha_yeti"))
      .addOptional(trophy.apply("snow_queen"))
      .addOptional(trophy.apply("quest_ram"));
    this.getOrCreateTagBuilder(TinkerTags.Items.THROWABLE)
      .addOptional(ResourceLocation.fromNamespaceAndPath(tf, "ice_bomb"));
    this.getOrCreateTagBuilder(TinkerTags.Items.KNIGHTMETAL_SHARD).addOptional(ResourceLocation.fromNamespaceAndPath(tf, "armor_shard"));
  }

  private void addSmeltery() {
    this.copy(TinkerTags.Blocks.SEARED_BRICKS, TinkerTags.Items.SEARED_BRICKS);
    this.copy(TinkerTags.Blocks.SEARED_BLOCKS, TinkerTags.Items.SEARED_BLOCKS);
    this.copy(TinkerTags.Blocks.SMELTERY_BRICKS, TinkerTags.Items.SMELTERY_BRICKS);
    this.copy(TinkerTags.Blocks.SCORCHED_BLOCKS, TinkerTags.Items.SCORCHED_BLOCKS);
    this.copy(TinkerTags.Blocks.FOUNDRY_BRICKS, TinkerTags.Items.FOUNDRY_BRICKS);
    this.copy(BlockTags.SOUL_FIRE_BASE_BLOCKS, ItemTags.SOUL_FIRE_BASE_BLOCKS);

    this.getOrCreateTagBuilder(TinkerTags.Items.NON_SINGULAR_ORE_RATES).forceAddTag(ConventionalItemTags.ORE_RATES_DENSE).forceAddTag(ConventionalItemTags.ORE_RATES_SPARSE);

    // smeltery and foundry structure blocks
    this.getOrCreateTagBuilder(TinkerTags.Items.SMELTERY)
        .forceAddTag(TinkerTags.Items.SEARED_BLOCKS)
        .forceAddTag(TinkerTags.Items.SEARED_TANKS)
        .add(TinkerSmeltery.smelteryController.asItem(), TinkerSmeltery.searedLadder.asItem(),
             TinkerSmeltery.searedDrain.asItem(), TinkerSmeltery.searedChute.asItem(), TinkerSmeltery.searedDuct.asItem(),
             TinkerSmeltery.searedGlass.asItem(), TinkerSmeltery.searedSoulGlass.asItem(), TinkerSmeltery.searedTintedGlass.asItem());
    this.getOrCreateTagBuilder(TinkerTags.Items.FOUNDRY)
        .forceAddTag(TinkerTags.Items.SCORCHED_BLOCKS)
        .forceAddTag(TinkerTags.Items.SCORCHED_TANKS)
        .add(TinkerSmeltery.foundryController.asItem(), TinkerSmeltery.scorchedLadder.asItem(),
             TinkerSmeltery.scorchedDrain.asItem(), TinkerSmeltery.scorchedChute.asItem(), TinkerSmeltery.scorchedDuct.asItem(),
             TinkerSmeltery.scorchedGlass.asItem(), TinkerSmeltery.scorchedSoulGlass.asItem(), TinkerSmeltery.scorchedTintedGlass.asItem());
    // structure debug
    this.getOrCreateTagBuilder(TinkerTags.Items.GENERAL_STRUCTURE_DEBUG);
    this.getOrCreateTagBuilder(TinkerTags.Items.SMELTERY_DEBUG).forceAddTag(TinkerTags.Items.GENERAL_STRUCTURE_DEBUG).forceAddTag(TinkerTags.Items.SMELTERY);
    this.getOrCreateTagBuilder(TinkerTags.Items.FOUNDRY_DEBUG).forceAddTag(TinkerTags.Items.GENERAL_STRUCTURE_DEBUG).forceAddTag(TinkerTags.Items.FOUNDRY);

    // tag each type of cast
    FabricTagBuilder goldCasts = this.getOrCreateTagBuilder(TinkerTags.Items.GOLD_CASTS);
    FabricTagBuilder sandCasts = this.getOrCreateTagBuilder(TinkerTags.Items.SAND_CASTS);
    FabricTagBuilder redSandCasts = this.getOrCreateTagBuilder(TinkerTags.Items.RED_SAND_CASTS);
    FabricTagBuilder singleUseCasts = this.getOrCreateTagBuilder(TinkerTags.Items.SINGLE_USE_CASTS);
    FabricTagBuilder multiUseCasts = this.getOrCreateTagBuilder(TinkerTags.Items.MULTI_USE_CASTS);
    Consumer<CastItemObject> addCast = cast -> {
      // tag based on material
      goldCasts.add(cast.get());
      sandCasts.add(cast.getSand());
      redSandCasts.add(cast.getRedSand());
      // tag based on usage
      singleUseCasts.forceAddTag(cast.getSingleUseTag());
      this.getOrCreateTagBuilder(cast.getSingleUseTag()).add(cast.getSand(), cast.getRedSand());
      multiUseCasts.forceAddTag(cast.getMultiUseTag());
      this.getOrCreateTagBuilder(cast.getMultiUseTag()).add(cast.get());
    };
    // blank sand casts, no blank gold or this would use the helper
    sandCasts.add(TinkerSmeltery.blankSandCast.get());
    redSandCasts.add(TinkerSmeltery.blankRedSandCast.get());
    singleUseCasts.forceAddTag(TinkerTags.Items.BLANK_SINGLE_USE_CASTS);
    this.getOrCreateTagBuilder(TinkerTags.Items.BLANK_SINGLE_USE_CASTS).add(TinkerSmeltery.blankSandCast.get(), TinkerSmeltery.blankRedSandCast.get());
    // basic
    addCast.accept(TinkerSmeltery.ingotCast);
    addCast.accept(TinkerSmeltery.nuggetCast);
    addCast.accept(TinkerSmeltery.gemCast);
    addCast.accept(TinkerSmeltery.rodCast);
    addCast.accept(TinkerSmeltery.repairKitCast);
    // compatibility
    addCast.accept(TinkerSmeltery.plateCast);
    addCast.accept(TinkerSmeltery.gearCast);
    addCast.accept(TinkerSmeltery.coinCast);
    addCast.accept(TinkerSmeltery.wireCast);
    // small heads
    addCast.accept(TinkerSmeltery.pickHeadCast);
    addCast.accept(TinkerSmeltery.smallAxeHeadCast);
    addCast.accept(TinkerSmeltery.smallBladeCast);
    addCast.accept(TinkerSmeltery.adzeHeadCast);
    // large heads
    addCast.accept(TinkerSmeltery.hammerHeadCast);
    addCast.accept(TinkerSmeltery.broadAxeHeadCast);
    addCast.accept(TinkerSmeltery.broadBladeCast);
    addCast.accept(TinkerSmeltery.largePlateCast);
    // bindings
    addCast.accept(TinkerSmeltery.toolBindingCast);
    addCast.accept(TinkerSmeltery.toughBindingCast);
    // tool rods
    addCast.accept(TinkerSmeltery.toolHandleCast);
    addCast.accept(TinkerSmeltery.toughHandleCast);
    // bow
    addCast.accept(TinkerSmeltery.bowLimbCast);
    addCast.accept(TinkerSmeltery.bowGripCast);
    // armor
    addCast.accept(TinkerSmeltery.helmetPlatingCast);
    addCast.accept(TinkerSmeltery.chestplatePlatingCast);
    addCast.accept(TinkerSmeltery.leggingsPlatingCast);
    addCast.accept(TinkerSmeltery.bootsPlatingCast);
    addCast.accept(TinkerSmeltery.mailleCast);

    // arrow patterns are basically a gold cast
    goldCasts.add(TinkerSmeltery.arrowCast.get());

    // add all casts to a common tag
    this.getOrCreateTagBuilder(TinkerTags.Items.CASTS)
        .forceAddTag(TinkerTags.Items.GOLD_CASTS)
        .forceAddTag(TinkerTags.Items.SAND_CASTS)
        .forceAddTag(TinkerTags.Items.RED_SAND_CASTS)
        .forceAddTag(TinkerTags.Items.TABLE_EMPTY_CASTS)
        .forceAddTag(TinkerTags.Items.BASIN_EMPTY_CASTS);
    this.getOrCreateTagBuilder(TinkerTags.Items.TABLE_EMPTY_CASTS).add(TinkerCommons.goldBars.asItem());
    this.getOrCreateTagBuilder(TinkerTags.Items.BASIN_EMPTY_CASTS).add(TinkerCommons.goldPlatform.asItem());

    this.getOrCreateTagBuilder(TinkerTags.Items.DUCT_CONTAINERS).add(Items.BUCKET, TinkerSmeltery.copperCan.get(), TinkerSmeltery.searedLantern.asItem(), TinkerSmeltery.scorchedLantern.asItem());
    this.getOrCreateTagBuilder(TinkerTags.Items.FUEL_EXAMPLES).add(Items.COAL, Items.CHARCOAL, Items.COAL_BLOCK, Items.OAK_LOG, Items.OAK_PLANKS, Items.BLAZE_ROD);

    // tank tag
    this.copy(TinkerTags.Blocks.SEARED_TANKS, TinkerTags.Items.SEARED_TANKS);
    this.copy(TinkerTags.Blocks.SCORCHED_TANKS, TinkerTags.Items.SCORCHED_TANKS);
    this.getOrCreateTagBuilder(TinkerTags.Items.TANKS)
        .forceAddTag(TinkerTags.Items.SEARED_TANKS)
        .forceAddTag(TinkerTags.Items.SCORCHED_TANKS);

    // blacklist for proxy tank - mostly to encourage you to use the better suited casting tank
    this.getOrCreateTagBuilder(TinkerTags.Items.PROXY_TANK_BLACKLIST)
      .add(Items.BUCKET, Items.GLASS_BOTTLE, Items.BOWL, TinkerSmeltery.copperCan.get())
      .forceAddTag(TinkerTags.Items.AMMO); // ammo has exact size tanks, unlike other modifiable items that have variable sized

    // melting tags //
    // ores
    Function<String,ResourceLocation> ie = path -> ResourceLocation.fromNamespaceAndPath("immersiveengineering", path);
    String tf = "twilightforest";
    moltenTools(TinkerFluids.moltenCopper).add(1, Items.BRUSH).toolTags().toolsComplement();
    moltenTools(TinkerFluids.moltenIron).minecraft()
      .add(1, Items.FLINT_AND_STEEL, Items.SHIELD).fdKnife()
      .add(2, Items.SHEARS)
      .add(2, true, ie.apply("hammer"))
      .crowbar().excavatorSpikeMaul();
    moltenTools(TinkerFluids.moltenGold).minecraft("golden")
      .add(1, true,  ResourceLocation.fromNamespaceAndPath("farmersdelight", "golden_knife"))
      .add(4, false, ResourceLocation.parse("golden_boots"))
      .add(4, true,  ResourceLocation.fromNamespaceAndPath(tf, "gold_minotaur_axe"));
    moltenTools(TinkerFluids.moltenSteel).toolTags().leggingsPaxel().crowbar()
      .toolTag(1, "shovel")
      .add(1, true, ie.apply("shovel_steel"))
      .add(2, true, ie.apply("sword_steel")).add(2, true, ie.apply("hoe_steel"))
      .add(3, true, ie.apply("axe_steel")).add(3, true, ie.apply("pickaxe_steel"))
      .armorTag(5, "helmets"    ).add(5, true, ie.apply("armor_steel_helmet"))
      .armorTag(8, "chestplates").add(8, true, ie.apply("armor_steel_chestplate"))
                                              .add(7, true, ie.apply("armor_steel_leggings"))
      .armorTag(4, "boots"      ).add(4, true, ie.apply("armor_steel_boots"));
    moltenTools(TinkerFluids.moltenNetherite).minecraft().fdKnife();
    moltenTools(TinkerFluids.moltenKnightmetal)
      .optionalMetal(3, tf, "axe", "pickaxe")
      .optionalMetal(7, tf, "leggings", "shield");
    // gems
    moltenTools(TinkerFluids.moltenDiamond).minecraft().excavatorSpikeMaul().crowbar().fdKnife()
      .add(4, false, ResourceLocation.parse("diamond_boots"))
      .add(4, true,  ResourceLocation.fromNamespaceAndPath(tf, "diamond_minotaur_axe"));
    // mod ores
    moltenTools(TinkerFluids.moltenTin).toolTags().toolsComplement();
    moltenTools(TinkerFluids.moltenLead).toolTags().toolsComplement();
    moltenTools(TinkerFluids.moltenSilver).toolTags().toolsComplement();
    moltenTools(TinkerFluids.moltenNickel).toolTags().toolsComplement();
    moltenTools(TinkerFluids.moltenOsmium).toolTags().leggingsPaxel();
    // mod alloys
    moltenTools(TinkerFluids.moltenBronze).toolTags().toolsComplement().leggingsPaxel();
    moltenTools(TinkerFluids.moltenElectrum).toolTags().toolsComplement();
    moltenTools(TinkerFluids.moltenInvar).toolTags().toolsComplement();
    moltenTools(TinkerFluids.moltenConstantan).toolTags().toolsComplement();
    // special alloys
    moltenTools(TinkerFluids.moltenRefinedGlowstone).toolTags().leggingsPaxel();
    moltenTools(TinkerFluids.moltenRefinedObsidian).toolTags().leggingsPaxel();
    // twilight forest
    CostTagAppender.moltenToolMelting(TConstruct.MOD_ID, "ironwood", MAKE_TAG)
      .optionalMetal(2, tf, "sword", "hoe")
      .optionalMetal(3, tf, "axe", "pickaxe");
    moltenTools(TinkerFluids.moltenSteeleaf)
      .optionalMetal(2, tf, "sword", "hoe")
      .optionalMetal(3, tf, "axe", "pickaxe");
  }

  @Override
  public String getName() {
    return "Neo Tinkers' Item Tags";
  }


  /** Adds the non-flammable wood tag to all relevant wood in the object */
  private void addNonFlammableTag(WoodBlockObject object) {
    this.getOrCreateTagBuilder(ItemTags.NON_FLAMMABLE_WOOD)
        .add(object.asItem(), object.getSlab().asItem(), object.getStairs().asItem(),
             object.getFence().asItem(), object.getFenceGate().asItem(), object.getDoor().asItem(), object.getTrapdoor().asItem(),
             object.getPressurePlate().asItem(), object.getButton().asItem())
        .forceAddTag(object.getLogItemTag());
  }

  /**
   * Adds relevant tags for a metal object
   * @param metal  Metal object
   */
  private void addMetalTags(MetalItemObject metal) {
    this.getOrCreateTagBuilder(metal.getIngotTag()).add(metal.getIngot());
    this.getOrCreateTagBuilder(ConventionalItemTags.INGOTS).forceAddTag(metal.getIngotTag());
    this.getOrCreateTagBuilder(metal.getNuggetTag()).add(metal.getNugget());
    this.getOrCreateTagBuilder(ConventionalItemTags.NUGGETS).forceAddTag(metal.getNuggetTag());
    this.copy(metal.getBlockTag(), metal.getBlockItemTag());
  }

  @SafeVarargs
  private void addToolTags(ItemLike tool, TagKey<Item>... tags) {
    Item item = tool.asItem();
    for (TagKey<Item> tag : tags) {
      this.getOrCreateTagBuilder(tag).add(item);
    }
  }

  @SafeVarargs
  private void optionalToolTags(IdAwareObject tool, TagKey<Item>... tags) {
    ResourceLocation id = tool.getId();
    for (TagKey<Item> tag : tags) {
      this.getOrCreateTagBuilder(tag).addOptional(id);
    }
  }

  private TagKey<Item> getArmorTag(ArmorItem.Type slotType) {
    return switch (slotType) {
      case BOOTS -> BOOTS;
      case LEGGINGS -> LEGGINGS;
      case CHESTPLATE -> CHESTPLATES;
      case HELMET -> HELMETS;
      default -> throw new IllegalArgumentException("No tconstruct armor tag for slot type " + slotType);
    };
  }

  private TagKey<Item> getForgeArmorTag(ArmorItem.Type slotType) {
    return switch (slotType) {
      case BOOTS -> ItemTags.FOOT_ARMOR;
      case LEGGINGS -> ItemTags.LEG_ARMOR;
      case CHESTPLATE -> ItemTags.CHEST_ARMOR;
      case HELMET -> ItemTags.HEAD_ARMOR;
      default -> throw new IllegalArgumentException("No armor tag for slot type " + slotType);
    };
  }

  @SafeVarargs
  private void addArmorTags(EnumObject<ArmorItem.Type,? extends Item> armor, TagKey<Item>... tags) {
    armor.forEach((type, item) -> {
      for (TagKey<Item> tag : tags) {
        this.getOrCreateTagBuilder(tag).add(item);
      }
      this.getOrCreateTagBuilder(getArmorTag(type)).add(item);
      this.getOrCreateTagBuilder(getForgeArmorTag(type)).add(item);
    });
  }

  /** Creates a builder for a melting tag with a molten fluid */
  protected CostTagAppender moltenTools(FluidObject<?> fluid) {
    return CostTagAppender.moltenToolMelting(fluid, MAKE_TAG);
  }
}
