package slimeknights.tconstruct.common.data.model;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricCodecDataProvider;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.client.renderer.texture.atlas.sources.DirectoryLister;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.client.renderer.texture.atlas.sources.SingleFile;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimMaterials;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.client.modifiers.model.TrimModifierModel;
import slimeknights.tconstruct.library.client.modifiers.model.TrimModifierModel.Armor;
import slimeknights.tconstruct.tools.client.ShieldBannerModifierSpriteSource;
import slimeknights.tconstruct.tools.data.material.MaterialIds;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Provider to stitch textures from additional folders
 */
public class TinkerSpriteSourceProvider extends FabricCodecDataProvider<List<SpriteSource>> {
  /** List of trim variants supported, must all exist in vanilla */
  private static final String[] TRIMS = {
    "coast", "sentry", "dune", "wild", "ward", "eye", "vex", "tide", "snout",
    "rib", "spire", "wayfinder", "shaper", "silence", "raiser", "host"
  };
  private static final String PALETTE_FOLDER = "trims/color_palettes/";
  private static final String TRIM_FOLDER = "trims/models/armor/";
  /** Atlas generated, the vanilla blocks atlas */
  private static final ResourceLocation BLOCKS_ATLAS = ResourceLocation.withDefaultNamespace("blocks");

  public TinkerSpriteSourceProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
    super(output, lookupProvider, PackOutput.Target.RESOURCE_PACK, "atlases", SpriteSources.FILE_CODEC);
  }

  @Override
  public String getName() {
    return "Tinkers Sprite Source Provider";
  }

  @Override
  protected void configure(BiConsumer<ResourceLocation, List<SpriteSource>> provider, HolderLookup.Provider lookup) {
    ResourceLocation trimPalette = ResourceLocation.withDefaultNamespace(PALETTE_FOLDER + "trim_palette");
    // map of material suffix to material palette for trims
    Map<String,ResourceLocation> tinkerMaterials = Arrays.stream(MaterialIds.TRIM_MATERIALS).collect(Collectors.toMap(id -> id.getNamespace() + "_" + id.getPath(), id -> id.withPrefix(PALETTE_FOLDER)));
    Map<String,ResourceLocation> vanillaMaterials = new HashMap<>();
    addVanilla(vanillaMaterials, TrimMaterials.QUARTZ);
    addVanilla(vanillaMaterials, TrimMaterials.IRON);
    addVanilla(vanillaMaterials, TrimMaterials.NETHERITE);
    addVanilla(vanillaMaterials, TrimMaterials.REDSTONE);
    addVanilla(vanillaMaterials, TrimMaterials.COPPER);
    addVanilla(vanillaMaterials, TrimMaterials.GOLD);
    addVanilla(vanillaMaterials, TrimMaterials.EMERALD);
    addVanilla(vanillaMaterials, TrimMaterials.DIAMOND);
    addVanilla(vanillaMaterials, TrimMaterials.LAPIS);
    addVanilla(vanillaMaterials, TrimMaterials.AMETHYST);
    // custom armor "modifier" textures that use the trim materials
    List<ResourceLocation> customItemTrims = Stream.of("item/tool/armor/travelers/goggles/trim", "item/tool/armor/slime/wings/trim").map(TConstruct::getResource).toList();

    List<SpriteSource> blocks = new ArrayList<>();
    // we typically use this directory for modifier icons that are not items nor blocks
    blocks.add(directory("gui/modifiers"));
    // patterns load from this directory
    blocks.add(directory("gui/tinker_pattern"));
    // trim armor icons
    blocks.add(new PalettedPermutations(
      Stream.concat(Arrays.stream(Armor.values()).map(Armor::getRoot), customItemTrims.stream()).toList(),
      trimPalette, tinkerMaterials));
    // trim shield icons
    blocks.add(new PalettedPermutations(customItemTrims, trimPalette, vanillaMaterials));
    // banner modifier icons
    blocks.add(new ShieldBannerModifierSpriteSource(2, 2, 10, 20, TConstruct.getResource("item/tool/armor/plate/shield/banner_large/"), 11, 8, 32));
    // add untinted trim textures, we use them as fallbacks
    for (Armor armor : Armor.values()) {
      blocks.add(new SingleFile(armor.getRoot(), Optional.empty()));
    }
    provider.accept(BLOCKS_ATLAS, blocks);
    // add armor trims in our materials
    provider.accept(ResourceLocation.withDefaultNamespace("armor_trims"), List.of(new PalettedPermutations(
      Arrays.stream(TRIMS).flatMap(name -> Stream.of(ResourceLocation.withDefaultNamespace(TRIM_FOLDER + name), ResourceLocation.withDefaultNamespace(TRIM_FOLDER + name + "_leggings"))).toList(),
      trimPalette, tinkerMaterials)));
  }

  /** Creates a directory lister where the source matches the prefix. */
  private static DirectoryLister directory(String path) {
    return new DirectoryLister(path, path + '/');
  }

  /** Adds a vanilla material to the map */
  private static void addVanilla(Map<String,ResourceLocation> map, ResourceKey<TrimMaterial> material) {
    ResourceLocation path = material.location();
    map.put(path.getPath(), path.withPrefix(PALETTE_FOLDER));
  }
}
