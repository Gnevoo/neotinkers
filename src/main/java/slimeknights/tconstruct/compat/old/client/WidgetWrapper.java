package slimeknights.tconstruct.compat.old.client;

//? if <1.17 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Widget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import slimeknights.mantle.compat.text.Components;

// The screens only drew widgets of one class, this one uses another inside
public class WidgetWrapper<T extends Widget & GuiEventListener> extends AbstractWidget {
  private final T inner;

  public WidgetWrapper(T inner) {
    super(0, 0, 0, 0, Components.empty());
    this.inner = inner;
  }

  @Override
  public void render(PoseStack pose, int mouseX, int mouseY, float partialTicks) {
    inner.render(pose, mouseX, mouseY, partialTicks);
  }

  @Override
  public boolean isMouseOver(double mouseX, double mouseY) {
    return inner.isMouseOver(mouseX, mouseY);
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    return inner.mouseClicked(mouseX, mouseY, button);
  }

  @Override
  public boolean mouseReleased(double mouseX, double mouseY, int button) {
    return inner.mouseReleased(mouseX, mouseY, button);
  }

  @Override
  public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
    return inner.mouseDragged(mouseX, mouseY, button, dragX, dragY);
  }

  @Override
  public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
    return inner.mouseScrolled(mouseX, mouseY, amount);
  }

  @Override
  public boolean keyPressed(int key, int scanCode, int modifiers) {
    return inner.keyPressed(key, scanCode, modifiers);
  }

  @Override
  public boolean changeFocus(boolean forward) {
    return inner.changeFocus(forward);
  }
}
*///?}
