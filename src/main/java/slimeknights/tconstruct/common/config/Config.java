package slimeknights.tconstruct.common.config;

import slimeknights.mantle.config.ConfigFile.Side;
import slimeknights.mantle.config.ConfigFile.Value;
import slimeknights.mantle.config.ConfigFile;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.recipe.melting.IMeltingContainer.IOreRate;
import slimeknights.tconstruct.library.recipe.melting.IMeltingContainer.OreRateType;
import slimeknights.tconstruct.library.utils.Orientation2D;
import slimeknights.tconstruct.world.TinkerHeadType;

import java.util.EnumMap;
import java.util.Map;

public class Config {
  /**
   * Common specific configuration
   */
  public static class Common {
    public final Value<Boolean> shouldSpawnWithTinkersBook;
    public final Value<Boolean> syncKnockbackResistance;
    public final Value<ToolSyncType> toolInventorySync;

    // recipes
    public final Value<Boolean> addGravelToFlintRecipe;
    public final Value<Boolean> cheaperNetheriteAlloy;
    public final Value<Boolean> witherBoneDrop;
    public final Value<Boolean> slimeRecipeFix;
    public final Value<Boolean> glassRecipeFix;
    public final Map<TinkerHeadType,Value<Boolean>> headDrops;
    public final Value<Double> repairKitAmount;

    // loot
    public final Value<Boolean> slimyLootChests;
    public final Value<Boolean> dropDragonScales;
    public final Value<Integer> wandererAncientToolWeight;

    public final OreRate melterOreRate;
    public final OreRate smelteryOreRate;
    public final OreRate foundryOreRate, foundryByproductRate;

    // compatability
    public final Value<Boolean> allowIngotlessAlloys;
    public final Value<Double> chemthrowerShotValue;
    public final Value<Boolean> allowMonsterMeleeModifiers;

    // debug
    public final Value<Boolean> forceIntegrationMaterials;
    public final Value<Boolean> disableSideInventoryWhitelist;
    public final Value<Boolean> quickApplyToolModifiersSurvival;
    public final Value<Boolean> debugLogResourceValues;
    public final Value<LogInvalidToolStack> logInvalidToolStack;
    public enum LogInvalidToolStack { STACKTRACE, WARNING, IGNORED }

    Common(ConfigFile.Builder builder) {
      builder.comment("Everything to do with gameplay").push("gameplay");

      this.shouldSpawnWithTinkersBook = builder
        .comment("Set this to false to disable new players spawning with the Tinkers' Book.")
        .define("shouldSpawnWithTinkersBook", true);

      this.syncKnockbackResistance = builder
        .comment("If true, makes the knockback resistance attribute sync its value to client side. This allows modifiers such as springing and flinging to work properly.",
          "If false, knockback resistance will not sync so will hopefully be 0 client side. Can be disabled in case another mod relied on it not syncing.")
        .define("syncKnockbackResistance", true);

      this.repairKitAmount = builder
        .comment("Amount of durability restored by a repair kit in terms of ingots. Does not affect the cost to create the kit, that is controlled by JSON.")
        .defineInRange("repairKitAmount", 2f, 0f, Short.MAX_VALUE);

      this.toolInventorySync = builder
        .comment("Method of syncing on opening a tool inventory. Options:",
          "FULL_STACK: syncs the entire tool item stack to client. May cause issues with packet size if too many tools are inside the tool, but best for laggy servers.",
          "MINIMAL (default): syncs the minimal info to prevent an inventory desync if the client lost the stack.",
          "DISABLED: syncs nothing. May cause inventory desync issues if the client lost the tool.")
        .defineEnum("toolInventorySync", ToolSyncType.MINIMAL);

      builder.pop(); // gameplay

      builder.comment("Options related to recipes, limited options as a datapack allows most recipes to be modified").push("recipes");

      this.addGravelToFlintRecipe = builder
        .comment("Add a recipe that allows you to craft a piece of flint using 3 gravel")
        .define("addGravelToFlintRecipe", true);

      this.cheaperNetheriteAlloy = builder
        .comment("Makes the recipe to alloy netherite in the smeltery only cost 2 gold per netherite ingot. If false uses the vanilla rate of 4 gold per ingot. Disable if there are crafting duplications.")
        .define("cheaperNetheriteAlloy", true);

      this.witherBoneDrop = builder
        .comment("Makes wither skeletons drop necrotic bones")
        .define("witherBoneDrop", true);

      this.slimeRecipeFix = builder
        .comment("Slimeballs not being usable in vanilla recipes that require slimeballs. Config option exists to disable easily in case this fix is redundant to another mod")
        .define("slimeRecipeFix", true);

      this.glassRecipeFix = builder
        .comment("Fixes clear glass not being usable in vanilla recipes that require glass. Config option exists to disable easily in case this fix is redundant to another mod")
        .define("glassRecipeFix", true);

      builder.push("ore_rates");
      {
        builder.comment("Ore rates when melting in the melter").push("melter");
        this.melterOreRate = new OreRate(builder, 12, 8);
        builder.pop();

        builder.comment("Ore rates when melting in the smeltery").push("smeltery");
        this.smelteryOreRate = new OreRate(builder, 12, 8);
        builder.pop();

        builder.comment("Ore rates when melting in the foundry").push("foundry");
        this.foundryOreRate = new OreRate(builder, 9, 4);
        builder.pop();

        builder.comment("Byproduct rates when melting in the foundry").push("foundry_byproduct");
        this.foundryByproductRate = new OreRate(builder, 3, 4);
        builder.pop();
      }
      builder.pop();

      builder.comment("Entity head drops when killed by a charged creeper").push("heads");
      headDrops = new EnumMap<>(TinkerHeadType.class);
      for (TinkerHeadType headType : TinkerHeadType.values()) {
        headDrops.put(headType, builder
          .define(headType.getSerializedName(), true));
      }

      builder.pop(); // heads
      builder.pop(); // recipes

      builder.comment(
        "Options related to loot table injections. Note some of the changes are done via global loot managers, these only control injecting loot into loot pools",
        "If your modpack makes extensive loot table changes, many of these may be automatically disabled. You can also manually set up tables for more control.").push("loot");

      slimyLootChests = builder
        .comment("Adds slimy saplings and seeds into various loot chests. Helps for worlds without slime islands")
        .define("slimy_loot", true);
      dropDragonScales = builder
        .comment("If true, ender dragons will drop scales when damaged by explosions")
        .define("drop_dragon_scales", true);
      wandererAncientToolWeight = builder
        .comment("Weight of the ancient tool trade for the wandering trader. All traders randomly choose 1 rare trade, so this is roughly the chance the trade occurs compared to the vanilla options (of which there are 6).")
        .defineInRange("wanderer_ancient_tool_weight", 6, 0, 100);

      builder.pop();

      builder.comment("Configuration related to integration with other mods").push("compatibility");
      {
        this.allowIngotlessAlloys = builder
          .comment("If true, integration alloy materials will be enabled if any of their components is present, allowing creating them from their molten liquid forms.",
            "If false, they will only be only be present if another mod adds an ingot.",
            "This config option is provided as while most players prefer the additional materials, some dislike having no proper ingot. Note we do have NBT ingots for these materials.")
          .define("allowIngotlessAlloys", true);
        chemthrowerShotValue = builder
          .comment(
            "Amount of fluid each chemthrower shot projectile from Immersive Engineering is worth towards our fluid effect registry.",
            "IE launches 8 projectiles per tick while consuming the value in their config, so dividing it by 8 makes them comparable to our projectiles.",
            "However, keeping it as a separate config option gives pack makers more control over how strong TiC ends up in the chemthrower.")
          .defineInRange("immersive_engineering_chemthrower_shot_value", 1.25, 0, Integer.MAX_VALUE);
        this.allowMonsterMeleeModifiers = builder
          .comment("If true, monsters will run melee modifiers when attacking with a modifiable weapon. Provided to work around potential issues with addons allowing more monsters to use tools.",
            "Note that if its just a specific mob or damage source that has an issue, there are tag blacklists.")
          .define("allowMonsterMeleeModifiers", true);
      }
      builder.pop();

      builder.comment("Features to use in debugging gameplay and mechanics, generally should not be enabled in packs").push("debug");
      this.forceIntegrationMaterials = builder
        .comment("If true, forces integration materials to be enabled, even if the relevant metal is missing. Useful for testing material balance.",
                 "Does not provide recipes for any of them, they will only be available to cheat in creative.")
        .define("forceIntegrationMaterials", false);
      this.disableSideInventoryWhitelist = builder
        .comment("Set to true if you wish to test whether a side inventory works without constantly reloading datapacks.",
                "Once you find an inventory works, add it to the block entity tag `tconstruct:side_inventories` and disable this option; leaving it enabled will lead to crashes and dupe bugs.")
        .define("disableSideInventoryWhitelist", false);
      this.quickApplyToolModifiersSurvival = builder
        .comment("If true, modifier crystals and creative slots can be applied to tools in the inventory on right click for operators in survival. If false, this only works for players in creative mode.",
                 "This option makes testing of tools and modifiers easier, but may cause misleading assumptions about how these items will function for non-operators.")
        .define("quickApplyToolModifiersSurvival", false);
      this.debugLogResourceValues = builder
        .comment("If true, the values of data pack and resource pack registries such as materials will be dumped to the debug log. If false, the info is still accessible using the in game commands.")
        .define("debugLogResourceValues", false);
      this.logInvalidToolStack = builder
        .comment("If STACKTRACE, logs the stacktrace whenever a tool stack is created from a non-modifiable item. If WARNING (default), logs a shorter but more efficient error. If IGNORE, disables logging (useful for modpacks/players *after* they reported the issue). The stacktrace helps debug which mod is causing it, but is rather expensive on the chance they are doing it a lot.")
        .defineEnum("logInvalidToolStack", LogInvalidToolStack.WARNING);
      builder.pop();
    }
  }

  /**
   * Client specific configuration - from tconstruct-client.json5
   */
  public static class Client {
    public final Value<Boolean> tankFluidModel;
    public final Value<Boolean> logMissingMaterialTextures;
    public final Value<Boolean> logMissingModifierTextures;
    public final Value<Boolean> renderShieldSlotItem;
    public final Value<Boolean> renderSleevesItem;
    public final Value<Boolean> modifiersIDsInAdvancedTooltips;
    public final Value<Integer> maxSmelteryItemQuads;

    // JEI
    public final Value<Boolean> showModifiersInJEI;
    public final Value<String> showOnlyToolMaterial;
    public final Value<String> showOnlyPartMaterial;
    public final Value<Boolean> showAllTableVariants;
    public final Value<Boolean> showAllAnvilVariants;
    public final Value<Boolean> showAllSmelteryVariants;
    public final Value<Boolean> showFilledFluidTanks;
    public final Value<Boolean> showPotionFluidInJEI;
    public final Value<Boolean> showToolInModifiers;

    // framed modifier
    public final Value<Boolean> renderItemFrame;
    public final Value<Integer> itemFrameXOffset;
    public final Value<Integer> itemFrameYOffset;
    public final Value<Orientation2D> itemFrameLocation;
    public final Value<Integer> itemsPerRow;

    // map modifier
    public final Value<Integer> mapXOffset;
    public final Value<Integer> mapYOffset;
    public final Value<Double> mapScale;
    public final Value<Orientation2D> mapLocation;

    Client(ConfigFile.Builder builder) {
      // TODO 1.21: do we really need everything in a big "client" group? can simplify
      builder.comment("Client only settings").push("client");


      this.tankFluidModel = builder
        .comment(
          "Experimental. If true, renders fluids in tanks using a dynamic model, being more efficient when the tank is static",
          "If false, renders fluids in tanks using a TESR, which is more efficient when the tank contents are changing"
         )
        .define("tankFluidModel", false);

      this.logMissingMaterialTextures = builder
        .comment("If true, the game will log all material textures which do not exist in resource packs but can be added, can be helpful for moddevs or resourcepack makers")
        .define("logMissingMaterialTextures", false);

      this.logMissingModifierTextures = builder
        .comment("If true, the game will log all modifier textures which do not exist in resource packs but can be added, can be helpful for moddevs or resourcepack makers")
        .define("logMissingModifierTextures", false);

      builder.comment("JEI configuration").push("jei");
      {
        this.showModifiersInJEI = builder
          .comment("If true, modifiers will be added to the JEI ingredient list. If false, they will only be visible in the modifiers recipe tab.")
          .define("showModifiers", true);

        this.showOnlyToolMaterial = builder
          .comment("If non-empty, only this material will be shown on tools in JEI (or the first valid material if this is invalid for the tool).", "If empty, all materials will show")
          .define("showOnlyToolMaterial", "");

        this.showOnlyPartMaterial = builder
          .comment("If non-empty, only material will be shown on parts in JEI (or the first valid material if this is invalid for the part).", "If empty, all materials will show")
          .define("showOnlyPartMaterial", "");

        this.showAllTableVariants = builder
          .comment("If true, tables such as the part builder and tinker station will show all variants in JEI. If false the variants only show in the table variants tab")
          .define("showAllTableVariants", false);

        this.showAllAnvilVariants = builder
          .comment("If true, anvils will show all metal variants in JEI. If false, the variants only show in the table variants tab")
          .define("showAllAnvilVariants", true);

        this.showAllSmelteryVariants = builder
          .comment("If true, smeltery and foundry controllers, drains, ducts, and chutes will show all variants in JEI. If false, the variants only shows in the table variants tab")
          .define("showAllSmelteryVariants", false);

        this.showFilledFluidTanks = builder
          .comment("If true, filled copper cans and fluid gauges will show in JEI. If false only empty ones will show")
          .define("showFilledFluidTanks", false);

        this.showPotionFluidInJEI = builder
          .comment("If true, variants of our potion fluid for every potion will show in JEI. If false it will be hidden, but still usable.")
          .define("showPotionFluid", true);

        this.showToolInModifiers = builder
          .comment("[Experimental] If true, modifier recipe lookup from a specific tool will show your tool in JEI. If false, a generic display tool will be shown.")
          .define("showToolInModifiers", true);
      }
      builder.pop(); // jei



      this.maxSmelteryItemQuads = builder
        .comment("Maximum number of quads to render for items in the smeltery. Most blocks are about 6 quads, items like ingots are around 26.",
                 "Setting this lower will cause fewer items to be renderer (but never a partial item). Set to -1 to allow unlimited quads, and 0 to disable the item renderer.")
        .defineInRange("maxSmelteryItemQuads", 3500, -1, Short.MAX_VALUE);

      this.modifiersIDsInAdvancedTooltips = builder
        .comment("If true, shows modifier IDs in advanced tooltips for tools and tool parts.",
                 "They are more intrusive than most advanced tooltip content, so this option is provided in case some mod made poor design decisions and put essential gameplay info in tooltips or for pack makers who do not need modifier info.")
        .define("modifiersIDsInAdvancedTooltips", true);

      builder.comment("Settings related to modifiers").push("modifiers");
      {

        this.renderShieldSlotItem = builder
          .comment("If true, the shield slot legging modifier will render the next offhand item above the offhand slot.")
          .define("renderShieldSlotItem", true);
        this.renderSleevesItem = builder
          .comment("If true, the selected item from sleeves will render next to the offhand slit.")
          .define("renderSleevesItem", true);

        builder.comment("Settings related to the frame helmet modifier").push("itemFrame");
        {
          this.renderItemFrame = builder
            .comment("If true, the item frame modifier for helmets will render its items. Turning this to false makes the modifier useless.")
            .define("render", true);
          this.itemFrameXOffset = builder
            .comment("Offset in the X direction for the frame items.")
            .defineInRange("xOffset", 0, Short.MIN_VALUE, Short.MAX_VALUE);
          this.itemFrameYOffset = builder
            .comment("Offset in the Y direction for the frame items.")
            .defineInRange("yOffset", 0, Short.MIN_VALUE, Short.MAX_VALUE);
          this.itemFrameLocation = builder
            .comment("Location of the frame on the screen.")
            .defineEnum("location", Orientation2D.TOP_LEFT);
          this.itemsPerRow = builder
            .comment("Number of items to display in each row of the item frame.")
            .defineInRange("itemsPerRow", 5, 0, 100);
        }
        builder.pop();

        builder.comment("Settings related to the minimap modifier").push("minimap");
        {
          this.mapXOffset = builder
            .comment("Offset in the X direction for the minimap.")
            .defineInRange("xOffset", 0, Short.MIN_VALUE, Short.MAX_VALUE);
          this.mapYOffset = builder
            .comment("Offset in the Y direction for the minimap.")
            .defineInRange("yOffset", 0, Short.MIN_VALUE, Short.MAX_VALUE);
          this.mapScale = builder
            .comment("Size to render the minimap. Set to 0 to disable the renderer")
            .defineInRange("scale", 0.75f, 0, 100);
          this.mapLocation = builder
            .comment("Location of the minimap on the screen.")
            .defineEnum("location", Orientation2D.TOP_LEFT);
        }
        builder.pop();

      }
      builder.pop();

      builder.pop();
    }
  }

  public static final Common COMMON;
  public static final Client CLIENT;

  static {
    ConfigFile.Builder common = ConfigFile.builder(TConstruct.MOD_ID + "-common", Side.LOCAL);
    COMMON = new Common(common);
    common.load();

    ConfigFile.Builder client = ConfigFile.builder(TConstruct.MOD_ID + "-client", Side.LOCAL);
    CLIENT = new Client(client);
    client.load();
  }

  /** Loads the class, which reads the files */
  public static void init() {}

  /** Method of syncing the tool inventory on open to prevent desyncs down the line. */
  public enum ToolSyncType {
    FULL_STACK,
    MINIMAL,
    DISABLED;
  }

  /** Configuration for an ore rate, such as melter or foundry */
  public static class OreRate implements IOreRate {
    private final Value<Integer> nuggetsPerMetal;
    private final Value<Integer> shardsPerGem;

    public OreRate(ConfigFile.Builder builder, int defaultNuggets, int defaultQuarters) {
      nuggetsPerMetal = builder
        .comment("Number of nuggets produced per metal ore unit melted. 9 nuggets would give 1 ingot")
        .defineInRange("nuggetsPerMetal", defaultNuggets, 1, 45);
      shardsPerGem = builder
        .comment("Number of gem shards produced per gem ore unit melted. 4 gem shards would give 1 gem")
        .defineInRange("shardsPerGem", defaultQuarters, 1, 20);
    }

    @Override
    public int applyOreBoost(OreRateType rate, int amount) {
      return switch (rate) {
        case METAL -> amount * nuggetsPerMetal.get() / 9;
        case GEM -> amount * shardsPerGem.get() / 4;
        default -> amount;
      };
    }
  }
}
