package slimeknights.tconstruct.library.recipe;

import io.netty.buffer.Unpooled;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;
import slimeknights.tconstruct.test.BaseMcTest;

import static org.assertj.core.api.Assertions.assertThat;

class TagPredicateTest extends BaseMcTest {
  /** Sends the predicate over the network */
  private static TagPredicate send(TagPredicate predicate) {
    FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
    TagPredicate.LOADABLE.encode(buffer, predicate);
    TagPredicate decoded = TagPredicate.LOADABLE.decode(buffer);
    assertThat(buffer.isReadable()).isFalse();
    return decoded;
  }

  /** Fluid effects compare with the instance */
  @Test
  void network_anyStaysAny() {
    assertThat(send(TagPredicate.ANY)).isSameAs(TagPredicate.ANY);
  }

  @Test
  void network_keepsTag() {
    CompoundTag tag = new CompoundTag();
    tag.putString("Bottle", "SPLASH");
    TagPredicate decoded = send(TagPredicate.of(tag));
    assertThat(decoded.test(tag)).isTrue();
    assertThat(decoded.test(new CompoundTag())).isFalse();
    assertThat(decoded.test(null)).isFalse();
  }
}
