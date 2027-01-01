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
import slimeknights.tconstruct.smeltery.block.entity.controller.AlloyerBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.FuelModule;
import slimeknights.tconstruct.smeltery.block.entity.module.alloying.MixerAlloyTank;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiFuelModule;
import slimeknights.tconstruct.smeltery.client.screen.module.GuiTankModule;
import slimeknights.tconstruct.smeltery.menu.AlloyerContainerMenu;

public class AlloyerScreen extends AbstractContainerScreen<AlloyerContainerMenu> implements IScreenWithFluidTank/*? if >=1.17 <1.18 {*//*, slimeknights.tconstruct.compat.TickingScreen*//*?}*/ {
  private static final int[] INPUT_TANK_START_X = {54, 22, 38, 70, 6};
  private static final ResourceLocation BACKGROUND = TConstruct.getResource("textures/gui/alloyer.png");
  private static final ElementScreen SCALA = new ElementScreen(BACKGROUND, 176, 0, 34, 52, 256, 256);
  private static final ElementScreen FUEL_SLOT = new ElementScreen(BACKGROUND, 176, 52, 18, 36, 256, 256);
  private static final ElementScreen FUEL_TANK = new ElementScreen(BACKGROUND, 194, 52, 14, 38, 256, 256);
  private static final ElementScreen INPUT_TANK = new ElementScreen(BACKGROUND, 208, 52, 16, 54, 256, 256);

  private final GuiFuelModule fuel;
  private final GuiTankModule outputTank;
  private GuiTankModule[] inputTanks = new GuiTankModule[0];
  public AlloyerScreen(AlloyerContainerMenu container, Inventory inv, Component name) {
    super(container, inv, name);
    AlloyerBlockEntity te = container.getTile();
    if (te != null) {
      FuelModule fuelModule = te.getFuelModule();
      fuel = new GuiFuelModule(this, fuelModule, 153, 32, 12, 36, 152, 15, container.isHasFuelSlot(), BACKGROUND);
      outputTank = new GuiTankModule(this, te.getTank(), 114, 16, 34, 52, AlloyerContainerMenu.TOOLTIP_FORMAT);
      updateTanks();
    } else {
      fuel = null;
      outputTank = null;
    }
  }

  /** Updates the tanks from the tile entity */
  private void updateTanks() {
    AlloyerBlockEntity te = menu.getTile();
    if (te != null) {
      MixerAlloyTank alloyTank = te.getAlloyTank();
      int numTanks = alloyTank.getTanks();
      GuiTankModule[] tanks = new GuiTankModule[numTanks];
      int max = Math.min(numTanks, 5); // only support 5 tanks, any more is impossible
      for (int i = 0; i < max; i++) {
        tanks[i] = new GuiTankModule(this, alloyTank.getFluidHandler(i), INPUT_TANK_START_X[i], 16, 14, 52, AlloyerContainerMenu.TOOLTIP_FORMAT);
      }
      this.inputTanks = tanks;
    }
  }

  @Override
  //? if >=1.17 <1.18 {
  /*public void onTick() {
  *///?} else {
  protected void containerTick() {
    super.containerTick();
  //?}
    // if the input count changes, update
    AlloyerBlockEntity te = menu.getTile();
    if (te != null && te.getAlloyTank().getTanks() != inputTanks.length) {
      this.updateTanks();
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

    // fluids
    if (outputTank != null) outputTank.draw(graphics);

    // draw tank backgrounds first, then draw tank contents, less binding
    for (GuiTankModule tankModule : inputTanks) {
      INPUT_TANK.draw(graphics, tankModule.getX() - 1 + this.leftPos, tankModule.getY() - 1 + this.topPos);
    }

    // fuel
    if (fuel != null) fuel.drawWithBackground(graphics, FUEL_SLOT, FUEL_TANK);

    // draw tank contents last, reduces bind calls
    for (GuiTankModule tankModule : inputTanks) {
      tankModule.draw(graphics);
    }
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
    if (outputTank != null) outputTank.highlightHoveredFluid(graphics, checkX, checkY);
    for (GuiTankModule tankModule : inputTanks) {
      tankModule.highlightHoveredFluid(graphics, checkX, checkY);
    }

    // highlight hovered fuel
    if (fuel != null) fuel.renderHighlight(graphics, checkX, checkY);

    // scala
    SCALA.draw(graphics, 114, 16, 100);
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
    if (outputTank != null) outputTank.renderTooltip(graphics, mouseX, mouseY);

    for (GuiTankModule tankModule : inputTanks) {
      tankModule.renderTooltip(graphics, mouseX, mouseY);
    }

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

      // try tank first, offset 0
      if (outputTank != null && outputTank.tryClick(checkX, checkY, button, 0)) {
        return true;
      }
      // then try fuel, offset 2
      if (fuel != null && fuel.tryClick(checkX, checkY, button, 2)) {
        return true;
      }
      // finally, try all input tanks, offset 4+
      for (int i = 0; i < inputTanks.length; i++) {
        if (inputTanks[i].tryClick(checkX, checkY, button, 4 + i*2)) {
          return true;
        }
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

    // next output tank
    if (outputTank != null) {
      FluidLocation ingredient = outputTank.getFluidUnderMouse(checkX, checkY);
      if (ingredient != null) {
        return ingredient;
      }
    }

    // finally input tanks
    for (GuiTankModule tankModule : inputTanks) {
      FluidLocation ingredient = tankModule.getFluidUnderMouse(checkX, checkY);
      if (ingredient != null) {
        return ingredient;
      }
    }

    return null;
  }
}
