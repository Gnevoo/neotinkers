package slimeknights.tconstruct.world.block;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FungusBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.world.TinkerWorld;

/** Update of fungus that grows on slime soil instead */
public class SlimeFungusBlock extends FungusBlock {
  public SlimeFungusBlock(Properties properties, ResourceKey<ConfiguredFeature<?,?>> fungusFeature) {
    //? if >=26.1 {
    /*super(fungusFeature, TinkerWorld.slimeDirt.get(DirtType.ICHOR), TinkerTags.Blocks.SLIMY_SOIL, properties);
    *///?} elif >=1.20.3 {
    super(fungusFeature, TinkerWorld.slimeDirt.get(DirtType.ICHOR), properties);
    //?} elif <1.19.3 {
    /*super(properties, () -> null);
    this.feature = fungusFeature;
    *///?} else {
    /*super(properties, fungusFeature, TinkerWorld.slimeDirt.get(DirtType.ICHOR));
    *///?}
  }

  //? if <1.19.3 {
  /*private final ResourceKey<ConfiguredFeature<?,?>> feature;

  @Override
  public void performBonemeal(net.minecraft.server.level.ServerLevel level, /^? if <1.19 {^//^java.util.Random^//^?} else {^/net.minecraft.util.RandomSource/^?}^/ random, BlockPos pos, BlockState state) {
    // the fungus is in the data packs, before 1.19.3 the game only grew the ones that are in its code
    level.registryAccess().registryOrThrow(net.minecraft.core.Registry.CONFIGURED_FEATURE_REGISTRY).getOptional(this.feature)
      .ifPresent(value -> value.place(level, level.getChunkSource().getGenerator(), random, pos));
  }
  *///?}

  @Override
  protected boolean mayPlaceOn(BlockState state, BlockGetter worldIn, BlockPos pos) {
    return state.is(TinkerTags.Blocks.SLIMY_SOIL);
  }

  @Override
  //? if >=1.20.2 {
  public boolean isValidBonemealTarget(LevelReader worldIn, BlockPos pos, BlockState state) {
  //?} else {
  /*public boolean isValidBonemealTarget(LevelReader worldIn, BlockPos pos, BlockState state, boolean isClient) {
  *///?}
    return worldIn.getBlockState(pos.below()).is(TinkerTags.Blocks.SLIMY_SOIL);
  }
}
