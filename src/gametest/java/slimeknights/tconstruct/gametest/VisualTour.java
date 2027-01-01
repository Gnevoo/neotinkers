package slimeknights.tconstruct.gametest;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if <1.21.9
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.CreativeModeTab;
//? if >=1.19.3
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
//? if >=1.19.3
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.19.3
import net.minecraft.world.level.levelgen.WorldOptions;
//? if >=1.19
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import slimeknights.mantle.client.book.data.BookData;
import slimeknights.mantle.client.screen.book.BookScreen;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.library.client.book.TinkerBook;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.item.IModifiable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.function.Supplier;
import java.util.stream.IntStream;

/**
 * Drives the client through everything we draw, saving screenshots to {@code screenshots} and logging missing models.
 * Only runs with the system property {@code tconstruct.visual_tour}, see {@code docs/IN_GAME_TESTS.md}.
 */
public class VisualTour implements ClientModInitializer {
  private static final Logger LOG = LogManager.getLogger("VisualTour");
  /** Enables the tour, the value is {@code true} for everything, or the names of the parts split by commas */
  private static final String PROPERTY = "tconstruct.visual_tour";
  /** Position of the first block, far from the spawn so no slime islands or structures are around */
  private static final BlockPos ORIGIN = new BlockPos(1000, /*? if <1.18 {*//*4*//*?} else {*/-60/*?}*/, 1000);
  /** Blocks per side in each block screenshot */
  private static final int GRID = 9;
  /** Items per row and rows in each item screenshot */
  private static final int COLUMNS = 20, ROWS = 11;

  /** Action to run after waiting the given ticks */
  private record Step(int delay, Runnable action) {}

  private final Minecraft client = Minecraft.getInstance();
  private final Queue<Step> steps = new ArrayDeque<>();
  private int waited = 0;
  /** If true, the player is kept in the air */
  private boolean floating;
  /** Frames drawn since the last step, a slow machine may draw none between two steps and repeat the last screenshot */
  private int frames = 0;
  //? if >=1.21.9 {
  /*/^* Time of the last frame seen, Fabric API has no events for frames on 1.21.9 ^/
  private long lastFrame = 0;
  *///?}
  private boolean creating = false;

  @Override
  public void onInitializeClient() {
    if (System.getProperty(PROPERTY) != null) {
      ClientTickEvents.END_CLIENT_TICK.register(c -> tick());
      //? if <1.21.9
      WorldRenderEvents.START.register(context -> frames++);
    }
  }

  private void tick() {
    //? if >=1.21.9 {
    /*if (client.level != null && client.getOverlay() == null && client.getFrameTimeNs() != lastFrame) {
      lastFrame = client.getFrameTimeNs();
      frames++;
    }
    *///?}
    if (!creating) {
      if (client.screen instanceof TitleScreen && client.getOverlay() == null) {
        creating = true;
        createWorld();
        steps.add(new Step(100, this::plan));
      }
      return;
    }
    //? if <1.19 {
    /*// accept the warning of the worlds with structures from data packs
    if (client.level == null && client.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen && client.screen.children().get(0) instanceof net.minecraft.client.gui.components.Button button) {
      LOG.info("VISUAL TOUR: accepting {}", client.screen.getTitle().getString());
      button.onPress();
      return;
    }
    *///?}
    if (client.player == null || client.level == null) {
      return;
    }
    if (floating) {
      // touching the ground before the server moves the player stops flying
      client.player.getAbilities().flying = true;
    }
    Step step = steps.peek();
    if (step != null && waited++ >= step.delay && frames > 2) {
      steps.remove();
      waited = 0;
      frames = 0;
      try {
        step.action.run();
      } catch (RuntimeException e) {
        LOG.error("VISUAL TOUR: step failed", e);
      }
    }
  }

  private void createWorld() {
    //? if >=26.1 {
    /*LevelSettings settings = new LevelSettings("Visual tour", GameType.CREATIVE, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT);
    *///?} else {
    LevelSettings settings = new LevelSettings("Visual tour", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(/*? if >=1.21.2 {*//*WorldDataConfiguration.DEFAULT.enabledFeatures()*//*?}*/), /*? if <1.19.3 {*//*net.minecraft.world.level.DataPackConfig.DEFAULT*//*?} else {*/WorldDataConfiguration.DEFAULT/*?}*/);
    //?}
    //? if <1.18.2 {
    /*var registries = net.minecraft.core.RegistryAccess.builtin();
    var types = registries.registryOrThrow(net.minecraft.core.Registry.DIMENSION_TYPE_REGISTRY);
    var biomes = registries.registryOrThrow(net.minecraft.core.Registry.BIOME_REGISTRY);
    var flat = new net.minecraft.world.level.levelgen.FlatLevelSource(net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings.getDefault(biomes));
    client.createLevel("visual_tour_" + System.currentTimeMillis(), settings, registries, new net.minecraft.world.level.levelgen.WorldGenSettings(0, false, false,
      net.minecraft.world.level.levelgen.WorldGenSettings.withOverworld(types, net.minecraft.world.level.dimension.DimensionType.defaultDimensions(/^? if >=1.18 {^//^registries^//^?} else {^/types, biomes, registries.registryOrThrow(net.minecraft.core.Registry.NOISE_GENERATOR_SETTINGS_REGISTRY)/^?}^/, 0), flat)));
    *///?} elif <1.19 {
    /*net.minecraft.core.RegistryAccess registries = net.minecraft.core.RegistryAccess.BUILTIN.get();
    var structures = registries.registryOrThrow(net.minecraft.core.Registry.STRUCTURE_SET_REGISTRY);
    var flat = new net.minecraft.world.level.levelgen.FlatLevelSource(structures, net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings.getDefault(registries.registryOrThrow(net.minecraft.core.Registry.BIOME_REGISTRY), structures));
    client.createLevel("visual_tour_" + System.currentTimeMillis(), settings, registries, new net.minecraft.world.level.levelgen.WorldGenSettings(0, false, false,
      net.minecraft.world.level.levelgen.WorldGenSettings.withOverworld(registries.registryOrThrow(net.minecraft.core.Registry.DIMENSION_TYPE_REGISTRY), net.minecraft.world.level.dimension.DimensionType.defaultDimensions(registries, 0), flat)));
    *///?} elif <1.19.3 {
    /*// the screen loads what the data packs add to the registries
    net.minecraft.client.gui.screens.worldselection.CreateWorldScreen.openFresh(client, client.screen);
    net.minecraft.core.RegistryAccess registries = ((net.minecraft.client.gui.screens.worldselection.CreateWorldScreen)client.screen).worldGenSettingsComponent.settings().registryAccess();
    client.createWorldOpenFlows().createFreshLevel("visual_tour_" + System.currentTimeMillis(), settings, registries,
      registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldGenSettings(0, false, false));
    *///?} else {
    client.createWorldOpenFlows().createFreshLevel("visual_tour_" + System.currentTimeMillis(), settings, new WorldOptions(0, false, false),
      registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions()/*? if >=1.20.3 {*/, client.screen/*?}*/);
    //?}
  }


  /* Helpers */

  private void step(int wait, Runnable action) {
    steps.add(new Step(wait, action));
  }

  /** Runs an action that queues more steps, putting them before all others */
  private void expand(int delay, Runnable action) {
    step(delay, () -> {
      List<Step> after = new ArrayList<>(steps);
      steps.clear();
      action.run();
      steps.addAll(after);
    });
  }

  /** Runs commands on the server with full permissions */
  private void commands(String... commands) {
    MinecraftServer server = client.getSingleplayerServer();
    server.execute(() -> {
      for (String command : commands) {
        server.getCommands()./*? if <1.19 {*//*performCommand*//*?} else {*/performPrefixedCommand/*?}*/(server.createCommandSourceStack().withSuppressedOutput(), command);
      }
    });
  }

  private void screenshot(int wait, String name) {
    //? if >=1.17 <1.18 {
    /*step(wait, () -> grab(name + ".png"));
    *///?} else {
    step(wait, () -> Screenshot.grab(client.gameDirectory, name + ".png", /*? if <1.17 {*//*client.getMainRenderTarget().width, client.getMainRenderTarget().height, *//*?}*/client.getMainRenderTarget(), /*? if >=1.21.6 {*//*1, *//*?}*/message -> {}));
    //?}
  }

  //? if >=1.17 <1.18 {
  /*// the method also takes the size on 1.17
  private void grab(String name) {
    java.util.function.Consumer<net.minecraft.network.chat.Component> receiver = message -> {};
    try {
      Screenshot.grab(client.gameDirectory, name, client.getMainRenderTarget(), receiver);
    } catch (NoSuchMethodError e) {
      for (java.lang.reflect.Method method : Screenshot.class.getMethods()) {
        if (method.getParameterCount() == 6 && method.getParameterTypes()[1] == String.class) {
          try {
            method.invoke(null, client.gameDirectory, name, client.getWindow().getWidth(), client.getWindow().getHeight(), client.getMainRenderTarget(), receiver);
          } catch (ReflectiveOperationException error) {
            LOG.error("VISUAL TOUR: no screenshot", error);
          }
        }
      }
    }
  }
  *///?}

  private void look(double x, double y, double z, float yaw, float pitch) {
    // do not fall before the screenshot
    floating = true;
    client.player.getAbilities().flying = true;
    client.player.onUpdateAbilities();
    commands("tp @a %s %s %s %s %s".formatted(x, y, z, yaw, pitch));
  }

  private static String place(BlockPos pos, String block) {
    return "setblock %d %d %d %s".formatted(pos.getX(), pos.getY(), pos.getZ(), block);
  }


  /* Tour */

  /** Queues all steps, runs once the world is loaded */
  private void plan() {
    step(0, () -> {
      commands("gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "gamerule randomTickSpeed 0", "time set noon", "gamemode creative @a");
      /*? if >=1.21.2 {*//*client.getToastManager()*//*?} else {*/client.getToasts()/*?}*/.clear();
      logMissingModels();
    });
    Map<String,Runnable> parts = new LinkedHashMap<>();
    parts.put("items", this::items);
    parts.put("blocks", this::blocks);
    parts.put("fluids", this::fluids);
    parts.put("tables", this::tables);
    parts.put("smeltery", this::smeltery);
    parts.put("books", this::books);
    parts.put("equipment", this::equipment);
    parts.put("hud", this::hud);
    parts.put("mining", this::mining);
    parts.put("mobs", this::mobs);
    //? if >=1.21 <1.21.2 || >=1.21.5 {
    parts.put("jei", () -> recipeViewer("jei", () -> JeiTour.categories()));
    //?}
    //? if >=1.20.3 <1.21.2
    parts.put("emi", () -> recipeViewer("emi", () -> EmiTour.categories()));
    List<String> wanted = List.of(System.getProperty(PROPERTY).split(","));
    parts.forEach((name, part) -> {
      if (wanted.contains("true") || wanted.contains(name)) {
        part.run();
      }
    });
    step(20, () -> {
      LOG.info("VISUAL TOUR: finished");
      client.stop();
    });
  }

  /** Logs every item and block state of ours which draws the missing model or texture */
  private void logMissingModels() {
    BakedModel missing = /*? if >=1.21.5 {*//*BakedModel.missing()*//*?} else {*/client.getModelManager().getMissingModel()/*?}*/;
    for (Item item : BuiltInRegistries.ITEM) {
      ItemStack stack = new ItemStack(item);
      if (isOurs(BuiltInRegistries.ITEM.getKey(item).getNamespace())) {
        BakedModel model = /*? if >=1.21.4 {*//*slimeknights.mantle.client.model.item.OverridesItemModel.getModel(stack, client.level, client.player, 0)*//*?} else {*/client.getItemRenderer().getModel(stack, client.level, client.player/*? if >=1.17 {*/, 0/*?}*/)/*?}*/;
        if (model == missing || /*? if >=1.21.4 {*//*!(stack.is(net.minecraft.tags.ItemTags.SKULLS))*//*?} else {*/!model.isCustomRenderer()/*?}*/ && model.getParticleIcon() == missing.getParticleIcon()) {
          LOG.error("VISUAL TOUR: missing item model {}", item);
        }
      }
    }
    for (Block block : BuiltInRegistries.BLOCK) {
      if (isOurs(BuiltInRegistries.BLOCK.getKey(block).getNamespace())) {
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
          BakedModel model = /*? if >=1.21.5 {*//*BakedModel.wrap(client.getBlockRenderer().getBlockModel(state))*//*?} else {*/client.getBlockRenderer().getBlockModel(state)/*?}*/;
          if (model == missing || model.getParticleIcon() == missing.getParticleIcon()) {
            LOG.error("VISUAL TOUR: missing block model {}", state);
            break;
          }
        }
      }
    }
  }

  private static boolean isOurs(String namespace) {
    return namespace.equals(TConstruct.MOD_ID) || namespace.equals("mantle");
  }

  /** Draws the contents of all our creative tabs */
  private void items() {
    expand(0, () -> {
      //? if >=1.19.3 {
      CreativeModeTabs.tryRebuildTabContents(client.level.enabledFeatures(), true/*? if >=1.19.4 {*/, client.level.registryAccess()/*?}*/);
      //?}
      //? if >=1.20 {
      for (CreativeModeTab tab : BuiltInRegistries.CREATIVE_MODE_TAB) {
        ResourceLocation id = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
      //?} elif <1.19.3 {
      /*for (var ours : slimeknights.tconstruct.compat.CreativeTabs.tabs()) {
        CreativeModeTab tab = ours.tab();
        ResourceLocation id = ours.id();
      *///?} else {
      /*for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
        ResourceLocation id = ((net.fabricmc.fabric.api.itemgroup.v1.IdentifiableItemGroup)tab).getId();
      *///?}
        if (isOurs(id.getNamespace())) {
          List<ItemStack> stacks = List.copyOf(/*? if <1.19.3 {*//*ours.stacks()*//*?} else {*/tab.getDisplayItems()/*?}*/);
          LOG.info("VISUAL TOUR: tab {} has {} items", id, stacks.size());
          int perPage = COLUMNS * ROWS;
          for (int start = 0; start < stacks.size(); start += perPage) {
            int page = start / perPage;
            List<ItemStack> shown = stacks.subList(start, Math.min(stacks.size(), start + perPage));
            step(0, () -> client.setScreen(new ItemsScreen(tab.getDisplayName().copy().append(" " + page), shown)));
            screenshot(5, "items_" + id.getPath() + "_" + page);
          }
        }
      }
      step(0, () -> client.setScreen(null));
    });
  }

  /** Places all our blocks in the world, looking at them from above */
  private void blocks() {
    List<String> ids = BuiltInRegistries.BLOCK.keySet().stream().filter(id -> isOurs(id.getNamespace())).map(Object::toString).toList();
    step(0, () -> commands("gamemode spectator @a"));
    int perPage = GRID * GRID;
    for (int start = 0, page = 0; start < ids.size(); start += perPage, page++) {
      List<String> shown = ids.subList(start, Math.min(ids.size(), start + perPage));
      BlockPos corner = ORIGIN.offset(page * 40, 0, 0);
      double center = GRID - 1;
      step(0, () -> look(corner.getX() + center + 0.5, corner.getY() + 9, corner.getZ() - 5, 0, 42));
      step(40, () -> commands(IntStream.range(0, shown.size())
        .mapToObj(i -> place(corner.offset(i % GRID * 2, 0, i / GRID * 2), shown.get(i))).toArray(String[]::new)));
      screenshot(40, "blocks_" + page);
      step(0, () -> LOG.info("VISUAL TOUR: blocks {}", shown));
    }
    step(0, () -> commands("gamemode creative @a"));
  }

  /** Draws some fluids in holes of the ground, starting with those of the game to compare */
  private void fluids() {
    String[] fluids = {"minecraft:lava", "minecraft:water", "tconstruct:molten_iron_fluid", "tconstruct:blazing_blood_fluid", "tconstruct:earth_slime_fluid", "tconstruct:sky_slime_fluid", "tconstruct:honey_fluid", "tconstruct:molten_diamond_fluid"};
    BlockPos start = ORIGIN.offset(0, -1, 40);
    step(0, () -> look(start.getX() + 7.5, start.getY() + 7, start.getZ() - 4, 0, 50));
    step(40, () -> {
      for (int i = 0; i < fluids.length; i++) {
        commands(place(start.offset(i * 2, 0, 0), fluids[i]));
        // without a hole they flow over the ground
        if (i % 4 == 2) {
          commands(place(start.offset(i * 2, 1, 7), fluids[i]));
        }
      }
    });
    screenshot(60, "fluids");
  }

  /** Clicks the south side of a block */
  private void use(BlockPos pos) {
    client.gameMode.useItemOn(client.player, /*? if <1.19 {*//*client.level, *//*?}*/InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.SOUTH, pos, false));
  }

  /** Opens the screen of the block at the given position by clicking it */
  private void open(BlockPos pos, String name) {
    step(10, () -> look(pos.getX() + 0.5, pos.getY(), pos.getZ() + 2.5, 180, 30));
    step(15, () -> use(pos));
    step(15, () -> {
      if (client.screen == null) {
        LOG.error("VISUAL TOUR: no screen for {}", name);
      }
    });
    screenshot(0, "screen_" + name);
    step(0, () -> {
      if (client.player.containerMenu != client.player.inventoryMenu) {
        client.player.closeContainer();
      }
      client.setScreen(null);
    });
  }

  private void tables() {
    String[] tables = {"crafting_station", "part_builder", "tinker_station", "tinkers_anvil", "scorched_anvil", "modifier_worktable", "tinkers_chest", "part_chest", "cast_chest"};
    BlockPos start = ORIGIN.offset(0, 0, -40);
    step(0, () -> {
      look(start.getX(), start.getY(), start.getZ() + 3, 180, 30);
      // tools and materials to have something in the inventory
      commands("give @a tconstruct:pattern 16", "give @a minecraft:oak_planks 64", "give @a minecraft:iron_ingot 64", "give @a minecraft:redstone 64");
    });
    step(40, () -> {
      for (int i = 0; i < tables.length; i++) {
        commands(place(start.offset(i * 4, 0, 0), "tconstruct:" + tables[i]));
      }
    });
    for (int i = 0; i < tables.length; i++) {
      open(start.offset(i * 4, 0, 0), tables[i]);
    }
  }

  /** Builds a small smeltery and foundry, plus the melter and alloyer */
  private void smeltery() {
    BlockPos start = ORIGIN.offset(0, 0, -80);
    step(0, () -> look(start.getX() + 2, start.getY() + 4, start.getZ() + 9, 180, 25));
    step(40, () -> {
      structure(start, "seared_bricks", "smeltery_controller", "seared_ingot_tank", "seared_drain", "seared_faucet", "seared_basin");
      structure(start.offset(10, 0, 0), "scorched_bricks", "foundry_controller", "scorched_ingot_tank", "scorched_drain", "scorched_faucet", "scorched_table");
      BlockPos melter = start.offset(20, 0, 4);
      commands(place(melter, "tconstruct:seared_heater"), place(melter.above(), "tconstruct:seared_melter[facing=south]"),
        place(melter.offset(4, 0, 0), "tconstruct:seared_fuel_tank"), place(melter.offset(4, 1, 0), "tconstruct:scorched_alloyer[facing=south]"));
    });
    step(100, () -> {
      insert(start.offset(3, 1, 4), TinkerFluids.moltenIron.get(), 3000);
      insert(start.offset(3, 1, 4), TinkerFluids.moltenGold.get(), 2000);
      insert(start.offset(13, 1, 4), TinkerFluids.moltenCobalt.get(), 3000);
    });
    step(5, () -> look(start.getX() + 2.5, start.getY() + 6, start.getZ() + 6, 180, 60));
    screenshot(30, "smeltery_inside");
    step(0, () -> look(start.getX() + 4, start.getY(), start.getZ() + 8, 170, 5));
    step(10, () -> use(start.offset(3, 1, 5)));
    screenshot(15, "smeltery");
    open(start.offset(2, 1, 4), "smeltery");
    step(10, () -> look(start.getX() + 12, start.getY() + 4, start.getZ() + 9, 180, 25));
    screenshot(40, "foundry");
    open(start.offset(12, 1, 4), "foundry");
    open(start.offset(20, 1, 4), "melter");
    open(start.offset(24, 1, 4), "alloyer");
    step(0, () -> look(start.getX() + 22, start.getY() + 2, start.getZ() + 8, 180, 20));
    screenshot(20, "melter");
    // the block that breaks the structure is drawn with an outline seen through everything
    // without destroy the command does not tell the structure since 1.21.5
    step(0, () -> look(start.getX() + 2, start.getY() + 4, start.getZ() + 9, 180, 25));
    step(20, () -> commands(place(start.offset(0, 1, 2), "minecraft:dirt destroy")));
    screenshot(40, "smeltery_error");
  }

  /** Our slimes, next to the magma cube that the terracube is based on */
  private void mobs() {
    BlockPos start = ORIGIN.offset(0, 0, -240);
    String[] mobs = {"tconstruct:sky_slime", "tconstruct:ender_slime", "tconstruct:terracube", "minecraft:magma_cube"};
    step(0, () -> look(start.getX() + 4.5, start.getY() + 2, start.getZ() - 5, 0, 15));
    step(40, () -> {
      // the world is peaceful, where they would vanish
      commands("difficulty easy");
      for (int i = 0; i < mobs.length; i++) {
        commands("summon %s %d %d %d {Size:1,NoAI:1b,PersistenceRequired:1b,Rotation:[150f,0f]}".formatted(mobs[i], start.getX() + i * 3, start.getY(), start.getZ()));
      }
    });
    screenshot(40, "mobs");
    step(0, () -> commands("difficulty peaceful"));
  }

  /** Adds fluid through the south side of a drain */
  private void insert(BlockPos drain, Fluid fluid, int amount) {
    MinecraftServer server = client.getSingleplayerServer();
    server.execute(() -> {
      Storage<FluidVariant> storage = FluidStorage.SIDED.find(server.overworld(), drain, Direction.SOUTH);
      if (storage == null) {
        LOG.error("VISUAL TOUR: the drain at {} is not part of a structure", drain);
        return;
      }
      try (Transaction transaction = Transaction.openOuter()) {
        storage.insert(FluidVariant.of(fluid), FluidStack.toDroplets(amount), transaction);
        transaction.commit();
      }
    });
  }

  /** Builds a structure with an inside of 3x2x3, the front looks south */
  private void structure(BlockPos corner, String brick, String controller, String tank, String drain, String faucet, String basin) {
    int x = corner.getX(), y = corner.getY(), z = corner.getZ();
    commands(
      "fill %d %d %d %d %d %d tconstruct:%s".formatted(x, y, z, x + 4, y + 2, z + 4, brick),
      "fill %d %d %d %d %d %d air".formatted(x + 1, y + 1, z + 1, x + 3, y + 2, z + 3),
      place(corner.offset(1, 1, 4), "tconstruct:" + tank + "{tank:{Fluid:{id:\"minecraft:lava\",amount:4000}}}"),
      place(corner.offset(3, 1, 4), "tconstruct:" + drain + "[facing=south]"),
      place(corner.offset(3, 1, 5), "tconstruct:" + faucet + "[facing=south]"),
      place(corner.offset(3, 0, 5), "tconstruct:" + basin),
      place(corner.offset(2, 1, 4), "tconstruct:" + controller + "[facing=south]"));
  }

  private void books() {
    Map<String,BookData> books = Map.of("materials_and_you", TinkerBook.MATERIALS_AND_YOU, "puny_smelting", TinkerBook.PUNY_SMELTING, "mighty_smelting", TinkerBook.MIGHTY_SMELTING,
      "tinkers_gadgetry", TinkerBook.TINKERS_GADGETRY, "fantastic_foundry", TinkerBook.FANTASTIC_FOUNDRY, "encyclopedia", TinkerBook.ENCYCLOPEDIA);
    books.forEach((name, book) -> {
      step(5, () -> book.openGui(Component.literal(name), "", null));
      screenshot(15, "book_" + name + "_cover");
      // show every page to log the errors, but save only some
      expand(0, () -> {
        int pages = book.getPageCount(null);
        LOG.info("VISUAL TOUR: book {} has {} pages", name, pages);
        for (int page = 1, spread = 0; page <= pages; page += 2, spread++) {
          int shown = page;
          step(1, () -> {
            if (client.screen instanceof BookScreen screen) {
              screen.openPage(shown);
            }
          });
          if (spread % 6 == 1) {
            screenshot(3, "book_%s_%03d".formatted(name, page));
          }
        }
      });
      step(0, () -> client.setScreen(null));
    });
  }

  /** Shows the armor and tools on armor stands and in hand */
  private void equipment() {
    BlockPos start = ORIGIN.offset(0, 0, -120);
    step(0, () -> look(start.getX() + 5, start.getY() + 0.5, start.getZ() + 5, 180, 10));
    step(40, () -> {
      String[] sets = {"travelers_goggles travelers_chestplate travelers_pants travelers_boots", "plate_helmet plate_chestplate plate_leggings plate_boots", "slime_helmet slime_wings slime_leggings slime_boots"};
      EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
      MinecraftServer server = client.getSingleplayerServer();
      server.execute(() -> {
        for (int i = 0; i < sets.length; i++) {
          ArmorStand stand = EntityType.ARMOR_STAND.create(server.overworld()/*? if >=1.21.2 {*//*, net.minecraft.world.entity.EntitySpawnReason.COMMAND*//*?}*/);
          stand./*? if >=1.21.5 {*//*snapTo*//*?} else {*/moveTo/*?}*/(start.getX() + 2 + i * 3, start.getY(), start.getZ(), 0, 0);
          String[] items = sets[i].split(" ");
          for (int j = 0; j < slots.length; j++) {
            Item item = BuiltInRegistries.ITEM.get(TConstruct.getResource(items[j]));
            stand.setItemSlot(slots[j], tool(item));
          }
          server.overworld().addFreshEntity(stand);
        }
      });
    });
    screenshot(40, "armor");
    for (String tool : new String[] {"pickaxe", "sledge_hammer", "broad_axe", "sword", "longbow", "crossbow", "travelers_shield"}) {
      step(0, () -> {
        MinecraftServer server = client.getSingleplayerServer();
        server.execute(() -> server.getPlayerList().getPlayers().get(0).setItemInHand(InteractionHand.MAIN_HAND, tool(BuiltInRegistries.ITEM.get(TConstruct.getResource(tool)))));
      });
      screenshot(30, "hand_" + tool);
      step(0, () -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
      screenshot(15, "hand_" + tool + "_third");
      step(0, () -> client.options.setCameraType(CameraType.FIRST_PERSON));
    }
  }

  /** Outline and cracks of the blocks that a hammer breaks at once */
  private void mining() {
    BlockPos start = ORIGIN.offset(0, 0, -200);
    step(0, () -> look(start.getX() + 0.5, start.getY(), start.getZ() + 0.5, 180, 0));
    // the chunks have to load first
    step(120, () -> {
      commands("fill %d %d %d %d %d %d minecraft:iron_block".formatted(start.getX() - 3, start.getY(), start.getZ() - 3, start.getX() + 3, start.getY() + 4, start.getZ() - 3));
      MinecraftServer server = client.getSingleplayerServer();
      server.execute(() -> server.getPlayerList().getPlayers().get(0).setItemInHand(InteractionHand.MAIN_HAND, tool(BuiltInRegistries.ITEM.get(TConstruct.getResource("sledge_hammer")))));
    });
    screenshot(60, "mining_outline");
    step(0, () -> {
      commands("gamemode survival @a");
      client.mouseHandler.grabMouse();
    });
    step(10, () -> client.options.keyAttack.setDown(true));
    screenshot(14, "mining_cracks");
    step(0, () -> {
      client.options.keyAttack.setDown(false);
      commands("gamemode creative @a");
    });
  }

  /** Shows the health, the armor and the food of a player in survival, also under water */
  private void hud() {
    BlockPos start = ORIGIN.offset(0, 0, -160);
    step(0, () -> {
      look(start.getX() + 0.5, start.getY(), start.getZ() + 0.5, 180, 0);
      commands("gamemode survival @a", "item replace entity @a armor.chest with minecraft:iron_chestplate", "effect give @a minecraft:absorption 60 1 true",
        "effect give @a minecraft:hunger 3 100 true");
    });
    screenshot(80, "hud");
    step(0, () -> commands("fill ~-2 ~ ~-2 ~2 ~3 ~2 minecraft:water"));
    screenshot(80, "hud_water");
    step(0, () -> commands("fill ~-2 ~ ~-2 ~2 ~3 ~2 minecraft:air", "gamemode creative @a", "item replace entity @a armor.chest with minecraft:air", "effect clear @a"));
  }

  /** Opens all our categories in a recipe viewer, if installed */
  private void recipeViewer(String mod, Supplier<Map<String,Runnable>> getCategories) {
    if (!FabricLoader.getInstance().isModLoaded(mod)) {
      return;
    }
    // the inventory shows the item list of the viewer
    step(0, () -> client.setScreen(new InventoryScreen(client.player)));
    screenshot(100, mod);
    expand(0, () -> {
      Map<String,Runnable> categories = getCategories.get();
      LOG.info("VISUAL TOUR: {} categories in {}: {}", categories.size(), mod, categories.keySet());
      categories.forEach((name, open) -> {
        step(0, open);
        screenshot(15, mod + "_" + name.replace('/', '_'));
      });
    });
    step(0, () -> client.setScreen(null));
  }

  /** Creates a tool with the materials it shows in recipes */
  private static ItemStack tool(Item item) {
    return item instanceof IModifiable modifiable ? ToolBuildHandler.buildItemRandomMaterials(modifiable, RandomSource.create(1)) : new ItemStack(item);
  }

  /** Screen drawing a grid of items */
  private static class ItemsScreen extends Screen {
    private final List<ItemStack> stacks;

    private ItemsScreen(Component title, List<ItemStack> stacks) {
      super(title);
      this.stacks = stacks;
    }

    @Override
    //? if >=1.20 {
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    //?} else {
    /*public void render(com.mojang.blaze3d.vertex.PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
      GuiGraphics graphics = new GuiGraphics(poseStack);
    *///?}
      graphics.fill(0, 0, width, height, 0xFF8B8B8B);
      graphics.drawString(font, title, 10, 8, -1);
      float scale = Math.min((width - 20) / (COLUMNS * 18f), (height - 30) / (ROWS * 18f));
      graphics.pose().pushPose();
      graphics.pose().translate(10, 20, 0);
      graphics.pose().scale(scale, scale, 1);
      for (int i = 0; i < stacks.size(); i++) {
        graphics.renderItem(stacks.get(i), i % COLUMNS * 18, i / COLUMNS * 18);
      }
      graphics.pose().popPose();
    }
  }
}
