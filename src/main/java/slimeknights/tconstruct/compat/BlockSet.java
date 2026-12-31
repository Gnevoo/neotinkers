package slimeknights.tconstruct.compat;

//? if <1.18.2 {
/*import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.Tag;
import net.minecraft.world.level.block.Block;
import slimeknights.mantle.compat.tag.TagKey;

import java.util.List;
import java.util.function.Function;

// Blocks of a tag or of a list, as the sets of holders of 1.18.2
public record BlockSet(Either<TagKey<Block>,List<Block>> blocks) implements Tag<Block> {
  private static final Codec<TagKey<Block>> TAG = Codec.STRING.xmap(
    name -> TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(name.startsWith("#") ? name.substring(1) : name)),
    tag -> "#" + tag.location());
  public static final Codec<BlockSet> CODEC = Codec.either(TAG, Registry.BLOCK/^? if >=1.18 {^//^.byNameCodec()^//^?}^/.listOf()).xmap(BlockSet::new, BlockSet::blocks);

  @Override
  public boolean contains(Block block) {
    return blocks.map(tag -> block.defaultBlockState().is(tag), list -> list.contains(block));
  }

  @Override
  public List<Block> getValues() {
    return blocks.map(TagKey::getValues, Function.identity());
  }
}
*///?}
