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
