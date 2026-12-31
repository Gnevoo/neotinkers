package slimeknights.tconstruct.tables.client.inventory.widget;

import lombok.Getter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import slimeknights.mantle.client.screen.ElementScreen;
import slimeknights.tconstruct.library.client.Icons;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayout;
import slimeknights.tconstruct.tables.client.inventory.TinkerStationScreen;

public class SlotButtonItem extends Button {

  public static int WIDTH = 18, HEIGHT = 18;

  protected static final ElementScreen BUTTON_PRESSED_GUI = new ElementScreen(Icons.ICONS, 144, 216, WIDTH, HEIGHT, 256, 256);
  protected static final ElementScreen BUTTON_NORMAL_GUI = new ElementScreen(Icons.ICONS, 144 + WIDTH * 2, 216, WIDTH, HEIGHT, 256, 256);
  protected static final ElementScreen BUTTON_HOVER_GUI = new ElementScreen(Icons.ICONS, 144 + WIDTH * 4, 216, WIDTH, HEIGHT, 256, 256);

  @Getter
  private final StationSlotLayout layout;
  public boolean pressed;
  public final int buttonId;

  private ElementScreen pressedGui = BUTTON_PRESSED_GUI;
  private ElementScreen normalGui = BUTTON_NORMAL_GUI;
  private ElementScreen hoverGui = BUTTON_HOVER_GUI;

  public SlotButtonItem(int buttonId, int x, int y, StationSlotLayout layout, OnPress onPress) {
    super(x, y, WIDTH, HEIGHT, layout.getDisplayName(), onPress/*? if >=1.19.3 {*/, DEFAULT_NARRATION/*?}*/);
    this.layout = layout;
    this.buttonId = buttonId;
  }

  public SlotButtonItem setGraphics(ElementScreen normal, ElementScreen hover, ElementScreen pressed) {
    this.pressedGui = pressed;
    this.normalGui = normal;
    this.hoverGui = hover;

    return this;
  }

  //? if <1.19.4 {
  /*@Override
  public void renderButton(com.mojang.blaze3d.vertex.PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
    this.renderWidget(new GuiGraphics(poseStack), mouseX, mouseY, partialTicks);
  }
  *///?} elif <1.20 {
  /*@Override
  public void renderWidget(com.mojang.blaze3d.vertex.PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
    this.renderWidget(new GuiGraphics(poseStack), mouseX, mouseY, partialTicks);
  }
  *///?} else {
  @Override
  //?}
  public void /*? if >=1.21.11 {*//*renderContents*//*?} else {*/renderWidget/*?}*/(/*? if >=26.4 {*//*GuiGraphics graphics*//*?} else {*/GuiGraphics graphics, int mouseX, int mouseY, float partialTicks/*?}*/) {
      int x = /*? if <1.19.3 {*//*this.x*//*?} else {*/getX()/*?}*/;
      int y = /*? if <1.19.3 {*//*this.y*//*?} else {*/getY()/*?}*/;
      if (this.pressed) {
        this.pressedGui.draw(graphics, x, y);
      } else if (this.isHovered) {
        this.hoverGui.draw(graphics, x, y);
      } else {
        this.normalGui.draw(graphics, x, y);
      }
      //this.drawIcon(matrices, Minecraft.getInstance());
      TinkerStationScreen.renderIcon(graphics, layout.getIcon(), x + 1, y + 1);
  }

//  protected void drawIcon(MatrixStack matrices, Minecraft mc) {
//    mc.getItemRenderer().renderItemIntoGUI(this.icon, this.x + 1, this.y + 1);
//  }
}
