package slimeknights.tconstruct.gametest;

//? if <1.19 {
/*import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkGenerator;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.world.TinkerWorld;

import java.util.Random;

// Our own trees and islands, which only 1.18.2 and older versions need
public class OldWorldGameTests implements FabricGameTest {
  private static int count(ServerLevel level, BlockPos from, BlockPos to, Block block) {
    int found = 0;
    for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
      if (level.getBlockState(pos).is(block)) {
        found++;
      }
    }
    return found;
  }

  // The enderbark trees stand on their roots
  @GameTest(template = EMPTY_STRUCTURE)
  public void enderbarkTreesHaveRoots(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    ChunkGenerator generator = level.getChunkSource().getGenerator();
    for (String name : new String[]{"ender_slime_tree", "ender_slime_tree_tall"}) {
      var feature = level.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY).get(new ResourceLocation(TConstruct.MOD_ID, name));
      OldChecks.assertTrue(helper, feature != null, "Missing feature " + name);
      int grown = 0;
      Random random = new Random(0);
      BlockPos ground = helper.absolutePos(new BlockPos(3, 1, 3)).above(40);
      BlockPos from = ground.offset(-16, -8, -16), to = ground.offset(16, 40, 16);
      for (int i = 0; i < 20; i++) {
        for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
          level.setBlock(pos, (pos.getY() < ground.getY() ? net.minecraft.world.level.block.Blocks.DIRT : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 2 | 16);
        }
        if (feature.place(level, generator, random, ground)) {
          grown++;
          int logs = count(level, from, to, TinkerWorld.enderbark.getLog());
          int roots = count(level, from, to, TinkerWorld.enderbarkRoots.get());
          int leaves = count(level, from, to, TinkerWorld.slimeLeaves.get(slimeknights.tconstruct.world.block.FoliageType.ENDER));
          OldChecks.assertTrue(helper, logs >= 2 && roots >= 5 && leaves >= 10, "Wrong tree " + name + ": " + logs + " logs, " + roots + " roots and " + leaves + " leaves");
        }
      }
      for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
      }
      OldChecks.assertTrue(helper, grown >= 10, "Only " + grown + " trees grew of " + name);
    }
    helper.succeed();
  }

  // Half of the places have an island, and it puts blocks in the world
  @GameTest(template = EMPTY_STRUCTURE)
  public void islandsGenerate(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    ChunkGenerator generator = level.getChunkSource().getGenerator();
    int row = 0;
    /^? if >=1.18.2 {^/
    for (String name : new String[]{"blood_island", "clay_island", "earth_slime_island", "end_slime_island", "ocean_skyslime_island", "sky_slime_island"}) {
    /^?} else {^/
    /^String[][] places = {{"blood_island", "nether_wastes"}, {"earth_slime_island", "ocean"}, {"ocean_skyslime_island", "ocean"}, {"end_slime_island", "end_highlands"}, {"sky_slime_island", "forest"}, {"clay_island", "river"}};
    for (String[] place : places) {
      String name = place[0];
      var biome = level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).get(new ResourceLocation(place[1]));
    ^//^?}^/
      /^? if >=1.18 <1.18.2 {^//^// the island looks at the biome of the generator
      var settings = net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings.getDefault(level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY));
      settings.setBiome(() -> biome);
      generator = new net.minecraft.world.level.levelgen.FlatLevelSource(settings);
      ^//^?}^/
      var island = level.registryAccess().registryOrThrow(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY).get(new ResourceLocation(TConstruct.MOD_ID, name));
      OldChecks.assertTrue(helper, island != null, "Missing structure " + name);
      int valid = 0;
      net.minecraft.world.level.levelgen.structure.StructureStart/^? if <1.18.2 {^//^<?>^//^?}^/ start = null;
      row += 20;
      for (int x = 0; x < 200; x++) {
        var candidate = island.generate(level.registryAccess(), generator, generator.getBiomeSource(), level.getStructureManager(), level.getSeed(), new ChunkPos(200 + x, 200 + row), /^? if >=1.18.2 {^/0, level, biome -> true/^?} elif >=1.18 {^//^0, new net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration(1, 0, 0), level, any -> true^//^?} else {^//^biome, 0, new net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration(1, 0, 0), level^//^?}^/);
        if (candidate.isValid()) {
          valid++;
          start = candidate;
        }
      }
      OldChecks.assertTrue(helper, /^? if >=1.18.2 {^/valid > 60 && valid < 140/^?} else {^//^valid > 5 && valid < 140^//^?}^/, "Wrong number of islands of " + name + ": " + valid + " of 200");
      var box = start.getBoundingBox();
      // the world of the last run may still have its island
      for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
      }
      start.placeInChunk(level, level.structureFeatureManager(), generator, new Random(0), box./^? if >=1.18 {^/inflatedBy/^?} else {^//^inflate^//^?}^/(16), start.getChunkPos());
      int placed = blocks(level, box);
      OldChecks.assertTrue(helper, placed > 1000, "Only " + placed + " blocks in " + name);
    }
    helper.succeed();
  }

  private static int blocks(ServerLevel level, net.minecraft.world.level.levelgen.structure.BoundingBox box) {
    int found = 0;
    for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
      if (!level.getBlockState(pos).isAir()) {
        found++;
      }
    }
    return found;
  }
}
*///?}
