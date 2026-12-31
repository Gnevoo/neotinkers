package slimeknights.tconstruct.compat;

//? if <1.19.3 {
/*import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Explosion.BlockInteraction;
import slimeknights.mantle.data.loadable.primitive.StringLoadable;
import slimeknights.mantle.util.typed.TypedMap;

// What explosions do with the blocks, with the names that the game gives them since 1.19.3 so data packs work in all versions
public enum OldBlockInteractions implements StringLoadable<BlockInteraction> {
  LOADABLE;

  @Override
  public BlockInteraction parseString(String name, String key, TypedMap context) {
    return switch (name) {
      case "keep" -> BlockInteraction.NONE;
      case "destroy" -> BlockInteraction.BREAK;
      case "destroy_with_decay" -> BlockInteraction.DESTROY;
      default -> throw new JsonSyntaxException("Invalid BlockInteraction " + name);
    };
  }

  @Override
  public String getString(BlockInteraction object) {
    return switch (object) {
      case NONE -> "keep";
      case BREAK -> "destroy";
      case DESTROY -> "destroy_with_decay";
    };
  }

  @Override
  public BlockInteraction decode(FriendlyByteBuf buffer, TypedMap context) {
    return buffer.readEnum(BlockInteraction.class);
  }

  @Override
  public void encode(FriendlyByteBuf buffer, BlockInteraction object) {
    buffer.writeEnum(object);
  }
}
*///?}
