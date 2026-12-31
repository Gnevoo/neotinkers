package slimeknights.tconstruct.gametest;

//? if >=1.18.2
import net.blay09.mods.craftingtweaks.CraftingTweaksProviderManager;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.material.Fluid;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.recipe.melting.MeltingRecipe;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.tables.TinkerTables;
import slimeknights.tconstruct.tables.menu.CraftingStationContainerMenu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Checks the integrations with other mods. The mods are only present in {@code ./gradlew runCompatGameTest}, elsewhere these tests do nothing */
public class CompatGameTests implements FabricGameTest {
  private static final BlockPos GROUND = new BlockPos(3, 1, 3);

  /** Checks if the mods are present. If they were expected but are missing, the test fails rather than being skipped */
  private static boolean skip(GameTestHelper helper, String... mods) {
    if (Arrays.stream(mods).allMatch(FabricLoader.getInstance()::isModLoaded)) {
      return false;
    }
    helper.assertFalse(Boolean.getBoolean("tconstruct.compat_test"), "Missing one of " + Arrays.toString(mods));
    helper.succeed();
    return true;
  }

  private static Item item(GameTestHelper helper, String name) {
    ResourceLocation id = ResourceLocation.parse(name);
    helper.assertTrue(BuiltInRegistries.ITEM.containsKey(id), "Missing item " + name);
    return BuiltInRegistries.ITEM.get(id);
  }

  private static void assertRecipe(GameTestHelper helper, String name) {
    boolean found = helper.getLevel()./*? if >=1.21.2 {*//*getServer().getRecipeManager().byKey(slimeknights.mantle.util.RegistryCompat.recipe(TConstruct.getResource(name)))*//*?} else {*/getRecipeManager().byKey(TConstruct.getResource(name))/*?}*/.isPresent();
    helper.assertTrue(found, "Missing recipe " + name);
  }

  /** Gets all melting recipes with a simple input */
  private static List<MeltingRecipe> meltingRecipes(GameTestHelper helper) {
    return TestRecipes.all(helper).stream().filter(recipe -> recipe.value() instanceof MeltingRecipe).map(recipe -> (MeltingRecipe)recipe.value()).toList();
  }

  /** All metals of other mods we have a fluid for must melt into that fluid */
  @GameTest(template = EMPTY_STRUCTURE)
  public void metalsMelt(GameTestHelper helper) {
    if (skip(helper, "techreborn", "energizedpower")) {
      return;
    }
    List<MeltingRecipe> recipes = meltingRecipes(helper);
    List<String> errors = new ArrayList<>();
    Set<String> metals = new TreeSet<>();
    int items = 0;
    for (String form : List.of("ingots/", "nuggets/", "storage_blocks/", "raw_materials/", "storage_blocks/raw_", "ores/", "plates/", "dusts/")) {
      for (TagKey<Item> tag : /*? if >=1.21.2 {*//*BuiltInRegistries.ITEM.getTags().map(tag -> tag.key())*//*?} else {*/BuiltInRegistries.ITEM.getTagNames()/*?}*/.toList()) {
        if (!tag.location().getNamespace().equals("c") || !tag.location().getPath().startsWith(form)) {
          continue;
        }
        String metal = tag.location().getPath().substring(form.length());
        TagKey<Fluid> molten = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "molten_" + metal));
        if (BuiltInRegistries.FLUID.getTag(molten).map(HolderSet.Named::size).orElse(0) == 0) {
          continue;
        }
        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) {
          ItemStack stack = new ItemStack(holder.value());
          if (!BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("minecraft")) {
            items++;
            metals.add(metal);
            if (recipes.stream().map(recipe -> recipe.getInput().test(stack) ? recipe.getOutput().getFluid() : net.minecraft.world.level.material.Fluids.EMPTY).noneMatch(fluid -> fluid.builtInRegistryHolder().is(molten))) {
              errors.add(stack.getItem() + " from " + tag.location());
            }
          }
        }
      }
    }
    TConstruct.LOG.info("Compat test: checked {} items of {}", items, metals);
    errors.forEach(error -> TConstruct.LOG.error("Compat test: cannot melt {}", error));
    helper.assertTrue(metals.containsAll(Set.of("tin", "lead", "silver", "nickel", "bronze", "steel")), "Only found " + metals);
    helper.assertTrue(errors.isEmpty(), "" + errors.size() + " items cannot be melted");
    helper.succeed();
  }

  /** Metals of other mods can be cast back */
  @GameTest(template = EMPTY_STRUCTURE)
  public void metalsCast(GameTestHelper helper) {
    if (skip(helper, "techreborn")) {
      return;
    }
    for (String metal : List.of("tin", "lead", "silver", "nickel", "bronze", "steel", "electrum", "invar")) {
      assertRecipe(helper, "smeltery/casting/metal/" + metal + "/ingot_gold_cast");
      assertRecipe(helper, "smeltery/casting/metal/" + metal + "/block");
    }
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void farmersDelight(GameTestHelper helper) {
    if (skip(helper, "farmersdelight")) {
      return;
    }
    assertRecipe(helper, "compat/wheat_dough");
    List<MeltingRecipe> recipes = meltingRecipes(helper);
    for (String knife : List.of("iron_knife", "golden_knife", "diamond_knife", "netherite_knife")) {
      ItemStack stack = new ItemStack(item(helper, "farmersdelight:" + knife));
      helper.assertTrue(recipes.stream().anyMatch(recipe -> recipe.getInput().test(stack)), "" + knife + " cannot be melted");
    }
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void theOneProbe(GameTestHelper helper) {
    if (skip(helper, "theoneprobe")) {
      return;
    }
    assertRecipe(helper, "tools/modifiers/compat/the_one_probe");
    helper.succeed();
  }

  /** Enchantments of other mods that are converted to our modifiers */
  @GameTest(template = EMPTY_STRUCTURE)
  public void enchantmentsAreModifiers(GameTestHelper helper) {
    if (skip(helper, "enderzoology")) {
      return;
    }
    ResourceKey<Enchantment> soulbound = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.parse("enderzoology:soulbound"));
    TagKey<Enchantment> tag = TagKey.create(Registries.ENCHANTMENT, TConstruct.getResource("modifier_like/soulbound"));
    boolean tagged = helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(soulbound).is(tag);
    helper.assertTrue(tagged, "Soulbound is not in the tag");
    helper.succeed();
  }

  /** Opens a crafting station, optionally next to another block */
  private static AbstractContainerMenu openCraftingStation(GameTestHelper helper, ServerPlayer player) {
    helper.setBlock(GROUND, TinkerTables.craftingStation.get());
    TestPlayers.useOn(helper, player, GROUND);
    helper.assertTrue(player.containerMenu instanceof CraftingStationContainerMenu, "The crafting station did not open");
    return player.containerMenu;
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void craftingStationShowsIronChests(GameTestHelper helper) {
    if (skip(helper, "ironchest")) {
      return;
    }
    ServerPlayer player = TestPlayers.create(helper, GROUND, ItemStack.EMPTY);
    int slots = openCraftingStation(helper, player).slots.size();
    player.closeContainer();
    helper.setBlock(GROUND.east(), BuiltInRegistries.BLOCK.get(ResourceLocation.parse("ironchest:iron_chest")));
    int chestSlots = openCraftingStation(helper, player).slots.size() - slots;
    TestPlayers.remove(player);
    helper.assertTrue(chestSlots >= 54, "The chest adds " + chestSlots + " slots");
    helper.succeed();
  }

  //? if >=1.18.2 {
  @GameTest(template = EMPTY_STRUCTURE)
  public void craftingTweaks(GameTestHelper helper) {
    if (skip(helper, "craftingtweaks")) {
      return;
    }
    ServerPlayer player = TestPlayers.create(helper, GROUND, ItemStack.EMPTY);
    AbstractContainerMenu menu = openCraftingStation(helper, player);
    menu.getSlot(0).set(new ItemStack(Items.STICK));
    boolean cleared = CraftingTweaks.clear(player, menu);
    TestPlayers.remove(player);
    helper.assertTrue(cleared, "Crafting Tweaks does not know the crafting station");
    helper.assertTrue(menu.getSlot(0).getItem().isEmpty(), "The grid was not cleared");
    helper.succeed();
  }
  //?}

  /** Our throwing weapons disable the shield of the dummy */
  @GameTest(template = EMPTY_STRUCTURE)
  public void dummyShield(GameTestHelper helper) {
    if (skip(helper, "dummmmmmy")) {
      return;
    }
    EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("dummmmmmy:target_dummy"));
    Entity entity = helper.spawn(type, GROUND);
    helper.assertTrue(entity instanceof LivingEntity, "Missing dummy");
    LivingEntity dummy = (LivingEntity)entity;
    // the dummy blocks with the main hand
    dummy.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.SHIELD));
    helper.assertTrue(dummy.isBlocking(), "The dummy does not block");
    ModifierUtil.disableShield(dummy);
    helper.assertFalse(dummy.isBlocking(), "The shield was not disabled");
    helper.succeed();
  }

  //? if >=1.18.2 {
  /** Separate class as it can only be loaded if the mod is present */
  private static class CraftingTweaks {
    /** Clears the grid as the button does, returning false if the menu has no grid */
    private static boolean clear(ServerPlayer player, AbstractContainerMenu menu) {
      return CraftingTweaksProviderManager.getDefaultCraftingGrid(menu).map(grid -> {
        grid.clearHandler().clearGrid(grid, player, menu, true);
        return true;
      }).orElse(false);
    }
  }
  //?}
}
