package slimeknights.tconstruct.common.data.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import slimeknights.tconstruct.common.TinkerTags;

import java.util.concurrent.CompletableFuture;

import static net.minecraft.tags.BiomeTags.IS_BADLANDS;
import static net.minecraft.tags.BiomeTags.IS_BEACH;
import static net.minecraft.tags.BiomeTags.IS_DEEP_OCEAN;
import static net.minecraft.tags.BiomeTags.IS_FOREST;
import static net.minecraft.tags.BiomeTags.IS_HILL;
import static net.minecraft.tags.BiomeTags.IS_MOUNTAIN;
import static net.minecraft.tags.BiomeTags.IS_NETHER;
import static net.minecraft.tags.BiomeTags.IS_OCEAN;
import static net.minecraft.tags.BiomeTags.IS_RIVER;
import static net.minecraft.tags.BiomeTags.IS_TAIGA;
import static net.minecraft.world.level.biome.Biomes.END_BARRENS;
import static net.minecraft.world.level.biome.Biomes.END_HIGHLANDS;
import static net.minecraft.world.level.biome.Biomes.END_MIDLANDS;
import static net.minecraft.world.level.biome.Biomes.SMALL_END_ISLANDS;

@SuppressWarnings("unchecked")
public class BiomeTagProvider extends FabricTagProvider<Biome> {
  public BiomeTagProvider(FabricDataOutput packOutput, CompletableFuture<Provider> lookupProvider) {
    super(packOutput, Registries.BIOME, lookupProvider);
  }

  @Override
  protected void addTags(Provider provider) {
    this.getOrCreateTagBuilder(TinkerTags.Biomes.CLAY_ISLANDS).forceAddTag(IS_DEEP_OCEAN)
      .forceAddTag(IS_OCEAN)
      .forceAddTag(IS_BEACH)
      .forceAddTag(IS_RIVER)
      .forceAddTag(IS_MOUNTAIN)
      .forceAddTag(IS_BADLANDS)
      .forceAddTag(IS_HILL);
    this.getOrCreateTagBuilder(TinkerTags.Biomes.EARTHSLIME_ISLANDS).forceAddTag(IS_DEEP_OCEAN).forceAddTag(IS_OCEAN);
    this.getOrCreateTagBuilder(TinkerTags.Biomes.SKYSLIME_ISLANDS).forceAddTag(IS_DEEP_OCEAN)
      .forceAddTag(IS_OCEAN)
      .forceAddTag(IS_BEACH)
      .forceAddTag(IS_RIVER)
      .forceAddTag(IS_MOUNTAIN)
      .forceAddTag(IS_BADLANDS)
      .forceAddTag(IS_HILL)
      .forceAddTag(IS_TAIGA)
      .forceAddTag(IS_FOREST);
    this.getOrCreateTagBuilder(TinkerTags.Biomes.BLOOD_ISLANDS).forceAddTag(IS_NETHER);
    this.getOrCreateTagBuilder(TinkerTags.Biomes.ENDERSLIME_ISLANDS).add(END_HIGHLANDS, END_MIDLANDS, SMALL_END_ISLANDS, END_BARRENS);

    // filling common tag as Forge doesn't provide it. TODO 1.21: can switch to Neo tag
    this.getOrCreateTagBuilder(TinkerTags.Biomes.NO_DEFAULT_MONSTERS).add(Biomes.MUSHROOM_FIELDS, Biomes.DEEP_DARK);
  }

  @Override
  public String getName() {
    return "Neo Tinkers' Biome Tags";
  }
}
