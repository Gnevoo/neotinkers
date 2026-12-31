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
