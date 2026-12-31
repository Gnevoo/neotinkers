package slimeknights.tconstruct.compat;

//? if <1.18.2 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import slimeknights.mantle.compat.tag.TagKey;

import java.util.function.BiPredicate;

// The only block predicate that our trees need, there were none before 1.18
public record BlockPredicate(TagKey<Block> tag) implements BiPredicate<LevelAccessor,BlockPos> {
  public static final Codec<BlockPredicate> CODEC = RecordCodecBuilder.create(inst -> inst.group(
    ResourceLocation.CODEC.fieldOf("tag").forGetter(predicate -> predicate.tag.location())
  ).apply(inst, name -> matchesTag(TagKey.create(Registry.BLOCK_REGISTRY, name))));

  public static BlockPredicate matchesTag(TagKey<Block> tag) {
    return new BlockPredicate(tag);
  }

  public static BlockPredicate replaceable() {
    return matchesTag(TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation("replaceable")));
  }

  @Override
  public boolean test(LevelAccessor level, BlockPos pos) {
    return level.getBlockState(pos).is(tag);
  }
}
*///?}
