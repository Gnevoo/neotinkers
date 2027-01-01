package slimeknights.tconstruct.smeltery.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import slimeknights.mantle.client.screen.ElementScreen;
import slimeknights.mantle.client.screen.MouseButtons;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.client.GuiUtil;
import slimeknights.tconstruct.smeltery.block.entity.controller.MelterBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.FuelModule;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiFuelModule;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiMeltingModule;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiTankModule;
import slimeknights.tconstruct.smeltery.menu.MelterContainerMenu;

public class MelterScreen extends AbstractContainerScreen<MelterContainerMenu> implements IScreenWithFluidTank {
  private static final ResourceLocation BACKGROUND = TConstruct.getResource("textures/gui/melter.png");
  private static final ElementScreen SCALA = new ElementScreen(BACKGROUND, 176, 0, 52, 52, 256, 256);
  private static final ElementScreen FUEL_SLOT = new ElementScreen(BACKGROUND, 176, 52, 18, 36, 256, 256);
  private static final ElementScreen FUEL_TANK = new ElementScreen(BACKGROUND, 194, 52, 14, 38, 256, 256);

  private final GuiMeltingModule melting;
  private final GuiFuelModule fuel;
  private final GuiTankModule tank;
  public MelterScreen(MelterContainerMenu container, Inventory inv, Component name) {
    super(container, inv, name);
    MelterBlockEntity te = container.getTile();
    if (te != null) {
      FuelModule fuelModule = te.getFuelModule();
      melting = new GuiMeltingModule(this, te.getItemHandler(), 0, fuelModule::getTemperature, slot -> true, BACKGROUND);
      fuel = new GuiFuelModule(this, fuelModule, 153, 32, 12, 36, 152, 15, container.isHasFuelSlot(), BACKGROUND);
      tank = new GuiTankModule(this, te.getTank(), 90, 16, 52, 52, MelterContainerMenu.TOOLTIP_FORMAT);
    } else {
      melting = null;
      fuel = null;
      tank = null;
    }
  }

  //? if <1.20 {
  /*@Override
  public void render(com.mojang.blaze3d.vertex.PoseStack poseStack, int x, int y, float partialTicks) {
    this.render(new GuiGraphics(poseStack), x, y, partialTicks);
  }
  *///?} else {
  @Override
  //?}
  public void render(GuiGraphics graphics, int x, int y, float partialTicks) {
    // 1.21: super.render() already calls renderBackground (dim overlay + renderBg/our tank fluids).
    // Calling it manually too double-rendered both (dark background panel + duplicated fluid band).
    /*? if <1.20 {*//*this.renderBackground(graphics.pose());*//*?} elif <1.20.2 {*//*this.renderBackground(graphics);*//*?}*/
    /*? if <1.20 {*//*super.render(graphics.pose(), x, y, partialTicks);*//*?} else {*/super.render(graphics, x, y, partialTicks);/*?}*/
    this.renderTooltip(graphics, x, y);
  }

  //? if <1.20 {
  /*@Override
  protected void renderBg(com.mojang.blaze3d.vertex.PoseStack poseStack, float partialTicks, int mouseX, int mouseY) {
    this.renderBg(new GuiGraphics(poseStack), partialTicks, mouseX, mouseY);
  }
  *///?} elif >=26.4 {
  /*@Override
  public void extractBackground(GuiGraphics graphics) {
    super.extractBackground(graphics);
    this.renderBg(graphics, graphics.partialTicks(), graphics.mouseX(), graphics.mouseY());
  }
  *///?} elif >=26.1 {
  /*@Override
  public void extractBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
    super.extractBackground(graphics, mouseX, mouseY, partialTicks);
    this.renderBg(graphics, partialTicks, mouseX, mouseY);
  }
  *///?} else {
  @Override
  //?}
  protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
    GuiUtil.drawBackground(graphics, this, BACKGROUND);

    // fuel
    if (fuel != null) fuel.drawWithBackground(graphics, FUEL_SLOT, FUEL_TANK);

    // fluids
    if (tank != null) tank.draw(graphics);
  }

  //? if <1.20 {
  /*@Override
  protected void renderLabels(com.mojang.blaze3d.vertex.PoseStack poseStack, int mouseX, int mouseY) {
    this.renderLabels(new GuiGraphics(poseStack), mouseX, mouseY);
  }
  *///?} else {
  @Override
  //?}
  //? if >=26.4 {
  /*protected void extractLabels(GuiGraphics graphics) {
    super.extractLabels(graphics);
    int mouseX = graphics.mouseX();
    int mouseY = graphics.mouseY();
  *///?} else {
  protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    /*? if <1.20 {*//*super.renderLabels(graphics.pose(), mouseX, mouseY);*//*?} else {*/super.renderLabels(graphics, mouseX, mouseY);/*?}*/
  //?}
    int checkX = mouseX - this.leftPos;
    int checkY = mouseY - this.topPos;

    // highlight hovered tank
    if (tank != null) tank.highlightHoveredFluid(graphics, checkX, checkY);
    // highlight hovered fuel
    if (fuel != null) fuel.renderHighlight(graphics, checkX, checkY);

    // scala
    SCALA.draw(graphics, 90, 16, 100);

    // heat bars
    if (melting != null) {
      melting.drawHeatBars(graphics);
    }
  }

  //? if <1.20 {
  /*@Override
  protected void renderTooltip(com.mojang.blaze3d.vertex.PoseStack poseStack, int mouseX, int mouseY) {
    this.renderTooltip(new GuiGraphics(poseStack), mouseX, mouseY);
  }
  *///?} elif <26.4 {
  @Override
  //?}
  protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
    //? if <1.20 {
    /*super.renderTooltip(graphics.pose(), mouseX, mouseY);
    *///?} elif <26.4 {
    super.renderTooltip(graphics, mouseX, mouseY);
    //?}

    // tank tooltip
    if (tank != null) tank.renderTooltip(graphics, mouseX, mouseY);

    // heat tooltips
    if (melting != null) melting.drawHeatTooltips(graphics, mouseX, mouseY);

    // fuel tooltip
    if (fuel != null) fuel.addTooltip(graphics, mouseX, mouseY, true);
  }

  //? if >=1.21.9 {
  /*@Override
  public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
    return this.mouseClicked(event.x(), event.y(), MouseButtons.fromGame(event.button())) || super.mouseClicked(event, doubleClick);
  }
  *///?}

  //? if <1.21.9
  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    assert minecraft != null && minecraft.player != null && minecraft.gameMode != null;
    if (!minecraft.player.isSpectator() && (button == 0 || button == 1) && !menu.getCarried().isEmpty()) {
      int checkX = (int)mouseX - leftPos;
      int checkY = (int)mouseY - topPos;
      // left-clicking the fluid puts it in the held item (button 0/2)
      // right-clicking or left clicking the empty spot dumps the item (button 1/3)

      // try tank first
      if (tank != null && tank.tryClick(checkX, checkY, button, 0)) {
        return true;
      }
      // then try fuel
      if (fuel != null && fuel.tryClick(checkX, checkY, button, 2)) {
        return true;
      }
    }
    //? if >=1.21.9 {
    /*return false; // the method with the event goes on
    *///?} else {
    return super.mouseClicked(mouseX, mouseY, button);
    //?}
  }

  @Override
  public FluidLocation getFluidUnderMouse(int mouseX, int mouseY) {
    int checkX = mouseX - leftPos;
    int checkY = mouseY - topPos;

    // try fuel first, its faster
    if (fuel != null) {
      FluidLocation ingredient = fuel.getFluidUnderMouse(checkX, checkY);
      if (ingredient != null) {
        return ingredient;
      }
    }
    // melter tanks are about as fast
    if (tank != null) {
      return tank.getFluidUnderMouse(checkX, checkY);
    }
    return null;
  }
}
