package slimeknights.tconstruct.tables.client.inventory.module;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import slimeknights.mantle.client.screen.MultiModuleScreen;
import slimeknights.mantle.inventory.BaseContainerMenu;
import slimeknights.mantle.inventory.EmptyContainer;
import slimeknights.tconstruct.tables.block.entity.inventory.IScalingContainer;

public class ScalingChestScreen<T extends BlockEntity> extends DynamicContainerScreen<MultiModuleScreen<?>,BaseContainerMenu<T>> {
  private final IScalingContainer scaling;
  public ScalingChestScreen(MultiModuleScreen<?> parent, BaseContainerMenu<T> container, Inventory playerInventory, Component title) {
    super(parent, container, playerInventory, title);
    BlockEntity tile = container.getTile();
    Container handler = null;
    if (tile != null) {
      Level level = tile.getLevel();
      if (level != null) {
        handler = HopperBlockEntity.getContainerAt(level, tile.getBlockPos());
      }
    }
    Container inventory = handler != null ? handler : EmptyContainer.INSTANCE;
    if (inventory instanceof IScalingContainer scaleContainer) {
      this.scaling = scaleContainer;
    } else {
      this.scaling = inventory::getContainerSize;
    }
    this.slotCount = this.scaling.getVisualSize();
    this.sliderActive = true;
  }

  @Override
  public void updatePosition(int parentX, int parentY, int parentSizeX, int parentSizeY) {
    this.leftPos = parentX + this.xOffset;
    this.topPos = parentY + this.yOffset;

    // calculate rows and columns from space
    this.columns = (this.imageWidth - this.slider.width) / slot.w;
    this.rows = this.imageHeight / slot.h;

    this.updateSlider();
    this.updateSlots();
  }

  @Override
  protected void updateSlider() {
    this.sliderActive = this.slotCount > this.columns * this.rows;
    super.updateSlider();
    this.slider.setEnabled(this.sliderActive);
    this.slider.show();
  }

  @Override
  public void update(int mouseX, int mouseY) {
    this.slotCount = this.scaling.getVisualSize();
    super.update(mouseX, mouseY);
    this.updateSlider();
    this.updateSlots();
  }

  @Override
  public boolean shouldDrawSlot(Slot slot) {
    if (slot.getContainerSlot() >= this.scaling.getVisualSize()) {
      return false;
    }
    return super.shouldDrawSlot(slot);
  }

  //? if <1.20 {
  /*@Override
  protected void renderLabels(com.mojang.blaze3d.vertex.PoseStack poseStack, int x, int y) {}
  *///?} else {
  @Override
  protected void /*? if >=26.4 {*//*extractLabels(GuiGraphics graphics)*//*?} else {*/renderLabels(GuiGraphics graphics, int x, int y)/*?}*/ {}
  //?}
}
