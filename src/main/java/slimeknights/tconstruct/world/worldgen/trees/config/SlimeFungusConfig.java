package slimeknights.tconstruct.world.worldgen.trees.config;

//? if >=26.3 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;

/^**
 * Huge fungus settings that replace the ground state with a ground tag.
 * The vanilla huge fungus configuration is gone (the vanilla feature is a final record now), so this holds all the settings used by
 * {@link slimeknights.tconstruct.world.worldgen.trees.feature.SlimeFungusFeature}.
 * @param groundTag          Tag of blocks the fungus may grow on
 * @param stemState          Stem block
 * @param hatState           Hat block
 * @param decorState         Decoration block placed in the hat
 * @param replaceableBlocks  Blocks the stem may replace
 * @param planted            If true, the fungus was grown from a sapling
 ^/
public record SlimeFungusConfig(TagKey<Block> groundTag, BlockState stemState, BlockState hatState, BlockState decorState, BlockPredicate replaceableBlocks, boolean planted) {
  public static final MapCodec<SlimeFungusConfig> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
    TagKey.codec(Registries.BLOCK).fieldOf("valid_base").forGetter(SlimeFungusConfig::groundTag),
    BlockState.CODEC.fieldOf("stem_state").forGetter(SlimeFungusConfig::stemState),
    BlockState.CODEC.fieldOf("hat_state").forGetter(SlimeFungusConfig::hatState),
    BlockState.CODEC.fieldOf("decor_state").forGetter(SlimeFungusConfig::decorState),
    BlockPredicate.CODEC.fieldOf("replaceable_blocks").forGetter(SlimeFungusConfig::replaceableBlocks),
    Codec.BOOL.fieldOf("planted").orElse(false).forGetter(SlimeFungusConfig::planted)
  ).apply(instance, SlimeFungusConfig::new));
}
*///?} else {
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.HugeFungusConfiguration;

/**
 * Extension of huge fungus config that replaces the ground state with a ground tag
 */
public class SlimeFungusConfig extends HugeFungusConfiguration {
  public static final Codec<HugeFungusConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
    TagKey.codec(Registries.BLOCK).fieldOf("valid_base").forGetter(
      config -> config instanceof SlimeFungusConfig ? ((SlimeFungusConfig)config).getGroundTag() : /*? if <1.18.2 {*//*TagKey.create(Registries.BLOCK, BlockTags.NYLIUM.getName())*//*?} else {*/BlockTags.NYLIUM/*?}*/),
    BlockState.CODEC.fieldOf("stem_state").forGetter(config -> config.stemState),
    BlockState.CODEC.fieldOf("hat_state").forGetter(config -> config.hatState),
    BlockState.CODEC.fieldOf("decor_state").forGetter(config -> config.decorState),
    BlockPredicate.CODEC.fieldOf("replaceable_blocks").forGetter(config -> /*? if <1.20 {*//*config instanceof SlimeFungusConfig slime ? slime.replaceableBlocks : BlockPredicate.replaceable()*//*?} else {*/config.replaceableBlocks/*?}*/),
    Codec.BOOL.fieldOf("planted").orElse(false).forGetter(config -> config.planted)
  ).apply(instance, SlimeFungusConfig::new));

  @Getter
  private final TagKey<Block> groundTag;
  //? if <1.20 {
  /*public final BlockPredicate replaceableBlocks;
  *///?}
  public SlimeFungusConfig(TagKey<Block> groundTag, BlockState stem, BlockState hat, BlockState decor, BlockPredicate replaceableBlocks, boolean planted) {
    //? if <1.20 {
    /*super(Blocks.AIR.defaultBlockState(), stem, hat, decor, planted);
    this.replaceableBlocks = replaceableBlocks;
    *///?} else {
    super(Blocks.AIR.defaultBlockState(), stem, hat, decor, replaceableBlocks, planted);
    //?}
    this.groundTag = groundTag;
  }
}
//?}
