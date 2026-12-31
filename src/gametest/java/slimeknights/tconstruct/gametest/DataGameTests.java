package slimeknights.tconstruct.gametest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.ModifierManager;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.modifiers.adding.IDisplayModifierRecipe;
import slimeknights.tconstruct.library.tools.item.IModifiable;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Tests that the data packs of the mod load completely */
public class DataGameTests implements FabricGameTest {
  private static void assertRecipes(GameTestHelper helper, RecipeType<?> type, int minimum) {
    long count = TestRecipes.all(helper).stream().filter(recipe -> recipe.value().getType() == type).count();
    helper.assertTrue(count >= minimum, "Only " + count + " recipes of type " + type);
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void recipesLoad(GameTestHelper helper) {
    assertRecipes(helper, TinkerRecipeTypes.MELTING.get(), 100);
    assertRecipes(helper, TinkerRecipeTypes.CASTING_TABLE.get(), 100);
    assertRecipes(helper, TinkerRecipeTypes.CASTING_BASIN.get(), 20);
    assertRecipes(helper, TinkerRecipeTypes.ALLOYING.get(), 5);
    assertRecipes(helper, TinkerRecipeTypes.PART_BUILDER.get(), 10);
    assertRecipes(helper, TinkerRecipeTypes.TINKER_STATION.get(), 100);
    assertRecipes(helper, TinkerRecipeTypes.MATERIAL.get(), 20);
    helper.succeed();
  }

  /** A recipe with a mistake is just skipped with an error in the log */
  @GameTest(template = EMPTY_STRUCTURE)
  public void everyRecipeLoads(GameTestHelper helper) throws IOException {
    Set<ResourceLocation> loaded = TestRecipes.all(helper).stream()
      .map(recipe -> recipe.id()/*? if >=1.21.11 {*//*.identifier()*//*?} elif >=1.21.2 {*//*.location()*//*?}*/).collect(Collectors.toSet());
    FileToIdConverter files = FileToIdConverter.json(/*? if >=1.21 {*/"recipe"/*?} else {*//*"recipes"*//*?}*/);
    List<ResourceLocation> missing = new ArrayList<>();
    for (Map.Entry<ResourceLocation,Resource> entry : files.listMatchingResources(helper.getLevel().getServer().getResourceManager()).entrySet()) {
      ResourceLocation id = files.fileToId(entry.getKey());
      if (id.getNamespace().equals(TConstruct.MOD_ID) && !loaded.contains(id)) {
        try (BufferedReader reader = entry.getValue().openAsReader()) {
          // those with conditions may need other mods
          if (!GsonHelper.parse(reader).has("fabric:load_conditions")) {
            missing.add(id);
          }
        }
      }
    }
    helper.assertTrue(missing.isEmpty(), "Recipes that did not load: " + missing);
    helper.succeed();
  }

  /** Books and recipe viewers list these, a recipe without tools is left out or shown empty */
  @GameTest(template = EMPTY_STRUCTURE)
  public void modifierRecipesHaveTools(GameTestHelper helper) {
    List<ResourceLocation> broken = new ArrayList<>();
    for (RecipeHolder<?> recipe : TestRecipes.all(helper)) {
      if (recipe.value() instanceof IDisplayModifierRecipe display && recipe.id()/*? if >=1.21.11 {*//*.identifier()*//*?} elif >=1.21.2 {*//*.location()*//*?}*/.getNamespace().equals(TConstruct.MOD_ID)
        && (display.getToolWithoutModifier().isEmpty() || display.getToolWithModifier().isEmpty())) {
        broken.add(recipe.id()/*? if >=1.21.11 {*//*.identifier()*//*?} elif >=1.21.2 {*//*.location()*//*?}*/);
      }
    }
    helper.assertTrue(broken.isEmpty(), "Modifier recipes without tools: " + broken);
    helper.succeed();
  }

  /** The forges are the anvils with another name, which is in the data of the result */
  @GameTest(template = EMPTY_STRUCTURE)
  public void recipeResultsHaveTheirData(GameTestHelper helper) {
    int forges = 0;
    for (RecipeHolder<?> recipe : TestRecipes.all(helper)) {
      ResourceLocation id = recipe.id()/*? if >=1.21.11 {*//*.identifier()*//*?} elif >=1.21.2 {*//*.location()*//*?}*/;
      if (id.getNamespace().equals(TConstruct.MOD_ID) && id.getPath().matches("tables/.*_forge(_material)?") && recipe.value() instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped) {
        net.minecraft.network.chat.Component name = /*? if >=26.1 {*//*shaped.result.create()*//*?} elif >=1.21.2 {*//*shaped.result*//*?} elif >=1.19.4 {*/shaped.getResultItem(helper.getLevel().registryAccess())/*?} else {*//*shaped.getResultItem()*//*?}*/.getHoverName();
        boolean isForge = /*? if <1.19 {*//*name*//*?} else {*/name.getContents()/*?}*/ instanceof /*? if <1.19 {*//*net.minecraft.network.chat.TranslatableComponent*//*?} else {*/net.minecraft.network.chat.contents.TranslatableContents/*?}*/ text && text.getKey().equals("block.tconstruct.tool_forge");
        helper.assertTrue(isForge, "Wrong name in " + id + ": " + name);
        forges++;
      }
    }
    helper.assertTrue(forges == 4, "Found " + forges + " recipes");
    helper.succeed();
  }

  /** Tanks are checked by their data, which has to be exactly what the item stores */
  @GameTest(template = EMPTY_STRUCTURE)
  public void tankAdvancementMatches(GameTestHelper helper) {
    ItemStack full = slimeknights.tconstruct.smeltery.item.TankItem.fillTank(slimeknights.tconstruct.smeltery.TinkerSmeltery.searedTank,
      slimeknights.tconstruct.smeltery.block.component.SearedTankBlock.TankType.FUEL_TANK, slimeknights.tconstruct.fluids.TinkerFluids.blazingBlood.get());
    var criterion = helper.getLevel().getServer().getAdvancements()/*? if >=1.20.2 {*/.get(TConstruct.getResource("foundry/blaze")).value().criteria()/*?} else {*//*.getAdvancement(TConstruct.getResource("foundry/blaze")).getCriteria()*//*?}*/.get("seared_fuel_tank");
    var trigger = (net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance) criterion./*? if >=1.20.2 {*/triggerInstance/*?} else {*//*getTrigger*//*?}*/();
    //? if >=1.20.3 {
    var items = trigger.items();
    boolean fullMatches = items.get(0)./*? if >=1.20.5 {*/test/*?} else {*//*matches*//*?}*/(full);
    boolean emptyMatches = items.get(0)./*? if >=1.20.5 {*/test/*?} else {*//*matches*//*?}*/(new ItemStack(full.getItem()));
    helper.assertTrue(fullMatches, "Full tank does not match " + items);
    helper.assertFalse(emptyMatches, "Empty tank matches");
    //?} else {
    /*// with a single item only the changed stack is checked, the inventory is not used
    helper.assertTrue(trigger.matches(null, full, 0, 0, 0), "Full tank does not match");
    helper.assertFalse(trigger.matches(null, new ItemStack(full.getItem()), 0, 0, 0), "Empty tank matches");
    *///?}
    helper.succeed();
  }

  /** The game ignores the fields it does not know, which makes the criteria of an advancement or the conditions of a drop always pass */
  @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
  public void advancementsAndLootUseKnownFields(GameTestHelper helper) throws IOException {
    List<String> ignored = new ArrayList<>();
    int advancements = findIgnoredFields(helper, /*? if >=1.21 {*/"advancement"/*?} else {*//*"advancements"*//*?}*/, /*? if >=1.20.3 {*/net.minecraft.advancements.Advancement.CODEC/*?} else {*//*advancementCodec(helper)*//*?}*/, ignored);
    int tables = findIgnoredFields(helper, /*? if >=1.21 {*/"loot_table"/*?} else {*//*"loot_tables"*//*?}*/, /*? if >=1.20.5 {*/net.minecraft.world.level.storage.loot.LootTable.DIRECT_CODEC/*?} elif >=1.20.2 {*//*net.minecraft.world.level.storage.loot.LootTable.CODEC*//*?} else {*//*slimeknights.mantle.compat.loot.LootCompat.LOOT_TABLE_CODEC*//*?}*/, ignored);
    helper.assertTrue(ignored.isEmpty(), "" + ignored.size() + " fields that the game does not read: " + ignored.subList(0, Math.min(30, ignored.size())));
    helper.assertTrue(advancements > 50 && tables > 50, "Only checked " + advancements + " advancements and " + tables + " loot tables");
    helper.succeed();
  }

  //? if <1.20.3 {
  /*// advancements had no codec yet
  private static Codec<net.minecraft.advancements.Advancement/^? if <1.20.2 {^//^.Builder^//^?}^/> advancementCodec(GameTestHelper helper) {
    var context = new net.minecraft.advancements.critereon.DeserializationContext(TConstruct.getResource("test"), helper.getLevel().getServer()./^? if >=1.20 {^/getLootData/^?} else {^//^getPredicateManager^//^?}^/());
    return net.minecraft.util.ExtraCodecs.JSON.comapFlatMap(json -> {
      try {
        return com.mojang.serialization.DataResult.success(net.minecraft.advancements.Advancement/^? if <1.20.2 {^//^.Builder^//^?}^/.fromJson(json.getAsJsonObject(), context));
      } catch (RuntimeException e) {
        return com.mojang.serialization.DataResult.error(/^? if <1.19.4 {^//^e.toString()^//^?} else {^/e::toString/^?}^/);
      }
    }, advancement -> {
      // Gson leaves out the null fields, which cannot be converted
      com.google.gson.Gson gson = new com.google.gson.Gson();
      return gson.fromJson(gson.toJson(advancement.serializeToJson()), JsonElement.class);
    });
  }
  *///?}

  private static <T> int findIgnoredFields(GameTestHelper helper, String folder, Codec<T> codec, List<String> ignored) throws IOException {
    DynamicOps<JsonElement> ops = net.minecraft.resources.RegistryOps.create(JsonOps.INSTANCE, helper.getLevel()/*? if >=26.3 {*//*.getServer().reloadableRegistries().lookup()*//*?} else {*/.registryAccess()/*?}*/);
    int checked = 0;
    for (Map.Entry<ResourceLocation,Resource> entry : FileToIdConverter.json(folder).listMatchingResources(helper.getLevel().getServer().getResourceManager()).entrySet()) {
      if (!entry.getKey().getNamespace().equals(TConstruct.MOD_ID)) {
        continue;
      }
      try (BufferedReader reader = entry.getValue().openAsReader()) {
        JsonObject json = GsonHelper.parse(reader);
        // may need other mods
        if (json.has("fabric:load_conditions")) {
          continue;
        }
        DataResult<T> result = codec.parse(ops, json);
        T value = result.result().orElse(null);
        if (value == null) {
          ignored.add(entry.getKey() + " does not load: " + result.error().map(error -> error.message()).orElse(""));
          continue;
        }
        JsonElement written = codec.encodeStart(ops, value).result().orElse(null);
        findIgnoredFields(json, json, written, codec, ops, entry.getKey() + " ", ignored);
        checked++;
      }
    }
    return checked;
  }

  /** Looks for fields that are lost when writing the object again. Those with the default value are lost as well, but the game complains if they are something else */
  private static void findIgnoredFields(JsonElement root, JsonElement read, JsonElement written, Codec<?> codec, DynamicOps<JsonElement> ops, String path, List<String> ignored) {
    if (read instanceof JsonObject object) {
      for (String key : List.copyOf(object.keySet())) {
        JsonElement child = object.get(key);
        if (written instanceof JsonObject other && other.has(key)) {
          findIgnoredFields(root, child, other.get(key), codec, ops, path + "/" + key, ignored);
        } else if (written instanceof JsonObject) {
          JsonObject wrong = new JsonObject();
          wrong.addProperty("tconstruct:wrong", true);
          object.add(key, wrong);
          if (codec.parse(ops, root).result().isPresent()) {
            ignored.add(path + "/" + key);
          }
          object.add(key, child);
        }
      }
    } else if (read instanceof JsonArray array && written instanceof JsonArray other && array.size() == other.size()) {
      for (int i = 0; i < array.size(); i++) {
        findIgnoredFields(root, array.get(i), other.get(i), codec, ops, path + "/" + i, ignored);
      }
    }
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void materialsAndModifiersLoad(GameTestHelper helper) throws IOException {
    helper.assertTrue(MaterialRegistry.isFullyLoaded(), "Materials are not loaded");
    int materials = MaterialRegistry.getMaterials().size();
    helper.assertTrue(materials >= 30, "Only " + materials + " materials");
    long modifiers = ModifierManager.INSTANCE.getAllValues().count();
    helper.assertTrue(modifiers >= 150, "Only " + modifiers + " modifiers");
    // those that fail to load only leave a message in the log
    FileToIdConverter files = FileToIdConverter.json(ModifierManager.FOLDER);
    List<ResourceLocation> missing = new ArrayList<>();
    for (Map.Entry<ResourceLocation,Resource> entry : files.listMatchingResources(helper.getLevel().getServer().getResourceManager()).entrySet()) {
      ResourceLocation id = files.fileToId(entry.getKey());
      if (id.getNamespace().equals(TConstruct.MOD_ID) && !ModifierManager.INSTANCE.contains(new ModifierId(id))) {
        try (BufferedReader reader = entry.getValue().openAsReader()) {
          // those with conditions may need other mods
          if (!GsonHelper.parse(reader).has("condition")) {
            missing.add(id);
          }
        }
      }
    }
    helper.assertTrue(missing.isEmpty(), "Modifiers that did not load: " + missing);
    helper.succeed();
  }

  /** A recipe for a modifier that did not load gives the empty one */
  @GameTest(template = EMPTY_STRUCTURE)
  public void modifierRecipesHaveModifiers(GameTestHelper helper) {
    List<ResourceLocation> broken = new ArrayList<>();
    for (RecipeHolder<?> recipe : TestRecipes.all(helper)) {
      if (recipe.value() instanceof IDisplayModifierRecipe display && display.getModifier() == ModifierManager.INSTANCE.getDefaultValue()) {
        broken.add(recipe.id()/*? if >=1.21.11 {*//*.identifier()*//*?} elif >=1.21.2 {*//*.location()*//*?}*/);
      }
    }
    helper.assertTrue(broken.isEmpty(), "Recipes with missing modifiers: " + broken);
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void allToolsHaveDefinitions(GameTestHelper helper) {
    for (Item item : BuiltInRegistries.ITEM) {
      if (item instanceof IModifiable tool && BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(TConstruct.MOD_ID)) {
        helper.assertTrue(tool.getToolDefinition().isDataLoaded(), "No definition for " + item);
      }
    }
    helper.succeed();
  }

  /** The game closes if a tab lists an item twice */
  @GameTest(template = EMPTY_STRUCTURE)
  public void creativeTabsBuild(GameTestHelper helper) {
    //? if <1.19.3 {
    /*for (var tab : slimeknights.tconstruct.compat.CreativeTabs.tabs()) {
      helper.assertTrue(!tab.stacks().isEmpty(), "Empty tab " + tab.id());
    }
    *///?} else {
    //? if >=1.19.4
    var parameters = new CreativeModeTab.ItemDisplayParameters(helper.getLevel().enabledFeatures(), true, helper.getLevel().registryAccess());
    //? if >=1.20 {
    for (CreativeModeTab tab : BuiltInRegistries.CREATIVE_MODE_TAB) {
      ResourceLocation id = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
    //?} else {
    /*for (CreativeModeTab tab : net.minecraft.world.item.CreativeModeTabs.allTabs()) {
      ResourceLocation id = ((net.fabricmc.fabric.api.itemgroup.v1.IdentifiableItemGroup)tab).getId();
    *///?}
      if (id.getNamespace().equals(TConstruct.MOD_ID)) {
        tab.buildContents(/*? if <1.19.4 {*//*helper.getLevel().enabledFeatures(), true*//*?} else {*/parameters/*?}*/);
        helper.assertFalse(tab.getDisplayItems().isEmpty(), "Empty tab " + tab.getDisplayName().getString());
      }
    }
    //?}
    helper.succeed();
  }

  /** The game closes if a block creates a block entity whose type does not list the block */
  @GameTest(template = EMPTY_STRUCTURE)
  public void blockEntitiesAcceptTheirBlocks(GameTestHelper helper) {
    BlockPos pos = helper.absolutePos(BlockPos.ZERO);
    for (Block block : BuiltInRegistries.BLOCK) {
      if (block instanceof EntityBlock entityBlock && BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(TConstruct.MOD_ID)) {
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
          BlockEntity blockEntity = entityBlock.newBlockEntity(pos, state);
          boolean valid = blockEntity == null || blockEntity.getType().isValid(state/*? if <1.17 {*//*.getBlock()*//*?}*/);
          helper.assertTrue(valid, "Invalid block entity for " + state);
        }
      }
    }
    helper.succeed();
  }

  /** The book does not open if the description of an effect fails */
  @GameTest(template = EMPTY_STRUCTURE)
  public void fluidEffectsHaveDescriptions(GameTestHelper helper) {
    var access = helper.getLevel().registryAccess();
    int fluids = 0;
    for (var fluid : BuiltInRegistries.FLUID) {
      var effects = slimeknights.tconstruct.library.modifiers.fluid.FluidEffectManager.INSTANCE.find(fluid);
      if (effects.hasEffects()) {
        fluids++;
        effects.blockEffects().forEach(effect -> effect.getDescription(access));
        effects.entityEffects().forEach(effect -> effect.getDescription(access));
      }
    }
    helper.assertTrue(fluids > 0, "No fluid effects");
    helper.succeed();
  }
}
