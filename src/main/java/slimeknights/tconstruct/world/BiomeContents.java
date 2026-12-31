package slimeknights.tconstruct.world;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import slimeknights.tconstruct.common.TinkerTags;

import java.util.function.Predicate;

/** Adds our ores, geodes and slimes to the biomes */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class BiomeContents {
  static void init() {
    Predicate<BiomeSelectionContext> overworld = /*? if <1.19 {*//*BiomeSelectors.foundInOverworld()*//*?} else {*/BiomeSelectors.tag(BiomeTags.IS_OVERWORLD)/*?}*/;
    Predicate<BiomeSelectionContext> nether = BiomeSelectors.tag(BiomeTags.IS_NETHER);
    Predicate<BiomeSelectionContext> end = /*? if <1.19 {*//*BiomeSelectors.foundInTheEnd()*//*?} else {*/BiomeSelectors.tag(BiomeTags.IS_END)/*?}*/;
    Predicate<BiomeSelectionContext> nearWater = BiomeSelectors.tag(BiomeTags.IS_OCEAN)
      .or(BiomeSelectors.tag(BiomeTags.IS_DEEP_OCEAN))
      .or(BiomeSelectors.tag(BiomeTags.IS_BEACH))
      .or(BiomeSelectors.tag(BiomeTags.IS_RIVER));

    // ores
    BiomeModifications.addFeature(nether, Decoration.UNDERGROUND_DECORATION, TinkerWorld.placedSmallCobaltOre);
    BiomeModifications.addFeature(nether, Decoration.UNDERGROUND_DECORATION, TinkerWorld.placedLargeCobaltOre);
    // geodes
    BiomeModifications.addFeature(overworld, Decoration.LOCAL_MODIFICATIONS, TinkerWorld.placedEarthGeode);
    BiomeModifications.addFeature(overworld.and(nearWater.negate()), Decoration.LOCAL_MODIFICATIONS, TinkerWorld.placedSkyGeode);
    BiomeModifications.addFeature(nether, Decoration.LOCAL_MODIFICATIONS, TinkerWorld.placedIchorGeode);
    BiomeModifications.addFeature(end.and(BiomeSelectors.excludeByKey(Biomes.THE_END)), Decoration.LOCAL_MODIFICATIONS, TinkerWorld.placedEnderGeode);
    // slimes
    BiomeModifications.addSpawn(overworld, MobCategory.MONSTER, TinkerWorld.skySlimeEntity.get(), 100, 2, 4);
    BiomeModifications.addSpawn(overworld.and(BiomeSelectors.tag(TinkerTags.Biomes.NO_DEFAULT_MONSTERS).negate()), MobCategory.MONSTER, TinkerWorld.terracubeEntity.get(), 10, 2, 4);
    BiomeModifications.addSpawn(end, MobCategory.MONSTER, TinkerWorld.enderSlimeEntity.get(), 10, 2, 4);
  }
}
