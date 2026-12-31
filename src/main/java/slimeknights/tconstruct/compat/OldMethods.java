package slimeknights.tconstruct.compat;

//? if <1.19.3 {
/*import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

// Methods that these classes have since 1.19.3
public final class OldMethods {
  private OldMethods() {}

  public static ResourceLocation prefixed(ResourceLocation id, String prefix) {
    return new ResourceLocation(id.getNamespace(), prefix + id.getPath());
  }

  //? if <1.19 {
  /^public static String toLanguageKey(ResourceLocation id) {
    return id.getNamespace() + "." + id.getPath();
  }

  // Entity of a game event, if it has one
  public static net.minecraft.world.entity.Entity entity() {
    return null;
  }

  public static net.minecraft.world.entity.Entity entity(net.minecraft.world.entity.Entity entity) {
    return entity;
  }

  public static double triangle(java.util.Random random, double mode, double deviation) {
    return mode + deviation * (random.nextDouble() - random.nextDouble());
  }
  ^///?}

  //? if >=1.17 <1.18 {
  /^// Changes the stack that the player carries. The packet had no number of state in 1.17
  public static net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket carriedItem(net.minecraft.world.item.ItemStack stack) {
    net.minecraft.network.FriendlyByteBuf buffer = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
    buffer.writeByte(-1);
    if (!"1.17".equals(net.minecraft.SharedConstants.getCurrentVersion().getName())) {
      buffer.writeVarInt(-1);
    }
    buffer.writeShort(-1);
    buffer.writeItem(stack);
    return new net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket(buffer);
  }
  ^///?}

  //? if <1.18 {
  /^// Waits to update a block or a fluid
  public static void scheduleTick(net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block, int delay) {
    level.getBlockTicks().scheduleTick(pos, block, delay);
  }

  public static void scheduleTick(net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.material.Fluid fluid, int delay) {
    level.getLiquidTicks().scheduleTick(pos, fluid, delay);
  }

  public static net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider simpleProvider(net.minecraft.world.level.block.state.BlockState state) {
    return new net.minecraft.world.level.levelgen.feature.stateproviders.SimpleStateProvider(state);
  }

  public static net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider simpleProvider(net.minecraft.world.level.block.Block block) {
    return simpleProvider(block.defaultBlockState());
  }
  ^///?}

  //? if <1.18.2 {
  /^public static double distToCenterSqr(net.minecraft.core.BlockPos pos, net.minecraft.core.Position position) {
    return pos.distSqr(position, true);
  }

  public static boolean closerToCenterThan(net.minecraft.core.BlockPos pos, net.minecraft.core.Position position, double distance) {
    return distToCenterSqr(pos, position) < distance * distance;
  }

  public static net.minecraft.world.phys.Vec3 with(net.minecraft.world.phys.Vec3 vector, net.minecraft.core.Direction.Axis axis, double value) {
    return new net.minecraft.world.phys.Vec3(
      axis == net.minecraft.core.Direction.Axis.X ? value : vector.x,
      axis == net.minecraft.core.Direction.Axis.Y ? value : vector.y,
      axis == net.minecraft.core.Direction.Axis.Z ? value : vector.z);
  }

  // Name of a tag of the game
  public static slimeknights.mantle.compat.tag.TagKey<net.minecraft.world.item.Item> itemTag(net.minecraft.tags.Tag.Named<net.minecraft.world.item.Item> tag) {
    return slimeknights.mantle.compat.tag.TagKey.create(net.minecraft.core.Registry.ITEM_REGISTRY, tag.getName());
  }
  ^///?}

  // The size comes after the name and the action
  public interface ButtonPlace {
    Button apply(int x, int y, int width, int height);
  }

  public static ButtonPlace button(Component name, Button.OnPress action) {
    return (x, y, width, height) -> new Button(x, y, width, height, name, action);
  }

  public static void setX(AbstractWidget widget, int x) {
    widget.x = x;
  }

  public static void setY(AbstractWidget widget, int y) {
    widget.y = y;
  }
}
*///?}
