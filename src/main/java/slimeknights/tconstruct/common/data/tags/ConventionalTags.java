package slimeknights.tconstruct.common.data.tags;

//? if <1.21 {
/*/^? if >=1.17 {^/import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;/^?}^/
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/^* Conventional tags the mod uses that this version of Fabric API does not have. Same names and contents as in the later ones. ^/
public final class ConventionalTags {
  private ConventionalTags() {}

  /^* Adds the vanilla contents to the generated tags. Everything is optional, as the tags may name things of later versions. ^/
/^? if >=1.17 {^/  static <T> void addContents(Map<TagKey<T>,List<String>> contents, Function<TagKey<T>,FabricTagProvider<T>.FabricTagBuilder> builders) {
    contents.forEach((tag, values) -> {
      FabricTagProvider<T>.FabricTagBuilder builder = builders.apply(tag);
      for (String value : values) {
        if (value.startsWith("#")) {
          builder.addOptionalTag(new ResourceLocation(value.substring(1)));
        } else {
          builder.addOptional(new ResourceLocation(value));
        }
      }
    });
  }/^?}^/

  /^* Item tags ^/
  public static final class Items {
    private Items() {}

    /^* Vanilla contents of each tag. Names that start with # are other tags ^/
    public static final Map<TagKey<Item>,List<String>> CONTENTS = new LinkedHashMap<>();
    public static final TagKey<Item> BONES = tag("bones", "bone");
    public static final TagKey<Item> BOW_TOOLS = tag("tools/bow", "bow", "#c:tools/bows", "#c:bows");
    public static final TagKey<Item> CARROT_CROPS = tag("crops/carrot", "carrot");
    public static final TagKey<Item> COLORLESS_SANDS = tag("sands/colorless", "sand");
    public static final TagKey<Item> CROSSBOW_TOOLS = tag("tools/crossbow", "crossbow", "#c:tools/crossbows");
    public static final TagKey<Item> DIAMOND_ORES = tag("ores/diamond", "#diamond_ores");
    public static final TagKey<Item> EMERALD_ORES = tag("ores/emerald", "#emerald_ores");
    public static final TagKey<Item> ENDER_PEARLS = tag("ender_pearls", "ender_pearl");
    public static final TagKey<Item> END_STONES = tag("end_stones", "end_stone");
    public static final TagKey<Item> FEATHERS = tag("feathers", "feather");
    public static final TagKey<Item> FISHING_ROD_TOOLS = tag("tools/fishing_rod", "fishing_rod", "#c:tools/fishing_rods");
    public static final TagKey<Item> GLASS_BLOCKS_COLORLESS = tag("glass_blocks/colorless", "glass");
    public static final TagKey<Item> GLASS_BLOCKS_TINTED = tag("glass_blocks/tinted", "tinted_glass");
    public static final TagKey<Item> GLASS_PANES_COLORLESS = tag("glass_panes/colorless", "glass_pane");
    public static final TagKey<Item> GOLD_NUGGETS = tag("nuggets/gold", "gold_nugget");
    public static final TagKey<Item> GRAVELS = tag("gravels", "gravel");
    public static final TagKey<Item> GUNPOWDERS = tag("gunpowders", "gunpowder");
    public static final TagKey<Item> IRON_NUGGETS = tag("nuggets/iron", "iron_nugget");
    public static final TagKey<Item> LEATHERS = tag("leathers", "leather");
    public static final TagKey<Item> MUSHROOMS = tag("mushrooms", "red_mushroom", "brown_mushroom");
    public static final TagKey<Item> MUSIC_DISCS = tag("music_discs", "music_disc_13", "music_disc_cat", "music_disc_blocks", "music_disc_chirp", "music_disc_far", "music_disc_mall", "music_disc_mellohi", "music_disc_stal", "music_disc_strad", "music_disc_ward", "music_disc_11", "music_disc_wait", "music_disc_otherside", "music_disc_5", "music_disc_pigstep", "music_disc_relic", "music_disc_creator", "music_disc_creator_music_box", "music_disc_precipice");
    public static final TagKey<Item> OBSIDIANS = tag("obsidians", "obsidian", "crying_obsidian");
    public static final TagKey<Item> ORES_IN_GROUND_NETHERRACK = tag("ores_in_ground/netherrack", "nether_gold_ore", "nether_quartz_ore");
    public static final TagKey<Item> ORE_RATES_DENSE = tag("ore_rates/dense", "copper_ore", "deepslate_copper_ore", "deepslate_lapis_ore", "deepslate_redstone_ore", "lapis_ore", "redstone_ore");
    public static final TagKey<Item> ORE_RATES_SINGULAR = tag("ore_rates/singular", "ancient_debris", "coal_ore", "deepslate_coal_ore", "deepslate_diamond_ore", "deepslate_emerald_ore", "deepslate_gold_ore", "deepslate_iron_ore", "diamond_ore", "emerald_ore", "gold_ore", "iron_ore", "nether_quartz_ore");
    public static final TagKey<Item> ORE_RATES_SPARSE = tag("ore_rates/sparse", "nether_gold_ore");
    public static final TagKey<Item> RED_SANDS = tag("sands/red", "red_sand");
    public static final TagKey<Item> SEEDS = tag("seeds", "beetroot_seeds", "melon_seeds", "pumpkin_seeds", "torchflower_seeds", "wheat_seeds");
    public static final TagKey<Item> SHEAR_TOOLS = tag("tools/shear", "shears", "#c:tools/shears", "#c:shears");
    public static final TagKey<Item> SHIELD_TOOLS = tag("tools/shield", "shield", "#c:tools/shields", "#c:shields");
    public static final TagKey<Item> SLIME_BALLS = tag("slime_balls", "slime_ball");
    public static final TagKey<Item> SPEAR_TOOLS = tag("tools/spear", "trident", "#c:tools/spears", "#c:spears");
    public static final TagKey<Item> WOODEN_FENCES = tag("fences/wooden", "oak_fence", "spruce_fence", "birch_fence", "jungle_fence", "acacia_fence", "dark_oak_fence", "crimson_fence", "warped_fence", "mangrove_fence", "bamboo_fence", "cherry_fence");
    public static final TagKey<Item> WOODEN_FENCE_GATES = tag("fence_gates/wooden", "oak_fence_gate", "spruce_fence_gate", "birch_fence_gate", "jungle_fence_gate", "acacia_fence_gate", "dark_oak_fence_gate", "crimson_fence_gate", "warped_fence_gate", "mangrove_fence_gate", "bamboo_fence_gate", "cherry_fence_gate");
    // only used by name, from recipes and other data
    public static final TagKey<Item> CONCRETE = tag("concrete", "white_concrete", "orange_concrete", "magenta_concrete", "light_blue_concrete", "yellow_concrete", "lime_concrete", "pink_concrete", "gray_concrete", "light_gray_concrete", "cyan_concrete", "purple_concrete", "blue_concrete", "brown_concrete", "green_concrete", "black_concrete", "red_concrete");
    public static final TagKey<Item> COPPER_ORES = tag("ores/copper", "#copper_ores");
    public static final TagKey<Item> IRON_ORES = tag("ores/iron", "#iron_ores");
    // the item copies of block tags need these
    public static final TagKey<Item> FENCES = tag("fences", "#c:fences/wooden", "nether_brick_fence");
    public static final TagKey<Item> GLASS_BLOCKS_CHEAP = tag("glass_blocks/cheap", "glass", "white_stained_glass", "orange_stained_glass", "magenta_stained_glass", "light_blue_stained_glass", "yellow_stained_glass", "lime_stained_glass", "pink_stained_glass", "gray_stained_glass", "light_gray_stained_glass", "cyan_stained_glass", "purple_stained_glass", "blue_stained_glass", "brown_stained_glass", "green_stained_glass", "black_stained_glass", "red_stained_glass");
    public static final TagKey<Item> GOLD_ORES = tag("ores/gold", "#gold_ores");

    private static TagKey<Item> tag(String name, String... contents) {
      TagKey<Item> tag = TagKey.create(Registries.ITEM, new ResourceLocation("c", name));
      CONTENTS.put(tag, List.of(contents));
      return tag;
    }
  }

  /^* Block tags ^/
  public static final class Blocks {
    private Blocks() {}

    /^* Vanilla contents of each tag. Names that start with # are other tags ^/
    public static final Map<TagKey<Block>,List<String>> CONTENTS = new LinkedHashMap<>();
    public static final TagKey<Block> FENCES = tag("fences", "#c:fences/wooden", "nether_brick_fence");
    public static final TagKey<Block> GLASS_BLOCKS_CHEAP = tag("glass_blocks/cheap", "glass", "white_stained_glass", "orange_stained_glass", "magenta_stained_glass", "light_blue_stained_glass", "yellow_stained_glass", "lime_stained_glass", "pink_stained_glass", "gray_stained_glass", "light_gray_stained_glass", "cyan_stained_glass", "purple_stained_glass", "blue_stained_glass", "brown_stained_glass", "green_stained_glass", "black_stained_glass", "red_stained_glass");
    public static final TagKey<Block> GLASS_PANES_COLORLESS = tag("glass_panes/colorless", "glass_pane");
    public static final TagKey<Block> GOLD_ORES = tag("ores/gold", "#gold_ores");
    public static final TagKey<Block> ORES_IN_GROUND_NETHERRACK = tag("ores_in_ground/netherrack", "nether_gold_ore", "nether_quartz_ore");
    public static final TagKey<Block> ORE_RATES_SINGULAR = tag("ore_rates/singular", "ancient_debris", "coal_ore", "deepslate_coal_ore", "deepslate_diamond_ore", "deepslate_emerald_ore", "deepslate_gold_ore", "deepslate_iron_ore", "diamond_ore", "emerald_ore", "gold_ore", "iron_ore", "nether_quartz_ore");
    public static final TagKey<Block> WOODEN_FENCES = tag("fences/wooden", "oak_fence", "spruce_fence", "birch_fence", "jungle_fence", "acacia_fence", "dark_oak_fence", "crimson_fence", "warped_fence", "mangrove_fence", "bamboo_fence", "cherry_fence");
    public static final TagKey<Block> WOODEN_FENCE_GATES = tag("fence_gates/wooden", "oak_fence_gate", "spruce_fence_gate", "birch_fence_gate", "jungle_fence_gate", "acacia_fence_gate", "dark_oak_fence_gate", "crimson_fence_gate", "warped_fence_gate", "mangrove_fence_gate", "bamboo_fence_gate", "cherry_fence_gate");
    // only used by name, from recipes and other data
    public static final TagKey<Block> CONCRETE = tag("concrete", "white_concrete", "orange_concrete", "magenta_concrete", "light_blue_concrete", "yellow_concrete", "lime_concrete", "pink_concrete", "gray_concrete", "light_gray_concrete", "cyan_concrete", "purple_concrete", "blue_concrete", "brown_concrete", "green_concrete", "black_concrete", "red_concrete");
    public static final TagKey<Block> COPPER_ORES = tag("ores/copper", "#copper_ores");
    public static final TagKey<Block> IRON_ORES = tag("ores/iron", "#iron_ores");

    private static TagKey<Block> tag(String name, String... contents) {
      TagKey<Block> tag = TagKey.create(Registries.BLOCK, new ResourceLocation("c", name));
      CONTENTS.put(tag, List.of(contents));
      return tag;
    }
  }
}
*///?}
