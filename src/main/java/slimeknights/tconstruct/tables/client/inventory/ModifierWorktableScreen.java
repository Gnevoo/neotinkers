package slimeknights.tconstruct.tables.client.inventory;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.client.modifiers.ModifierIconManager;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.ModifierManager;
import slimeknights.tconstruct.library.recipe.partbuilder.Pattern;
import slimeknights.tconstruct.library.recipe.worktable.IModifierWorktableRecipe;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tables.block.entity.table.ModifierWorktableBlockEntity;
import slimeknights.tconstruct.tables.client.inventory.widget.ButtonGridWidget;
import slimeknights.tconstruct.tables.menu.ModifierWorktableContainerMenu;
import slimeknights.tconstruct.tools.item.ModifierCrystalItem;

import java.util.Collections;
import java.util.List;

public class ModifierWorktableScreen extends ToolTableScreen<ModifierWorktableBlockEntity,ModifierWorktableContainerMenu> {
  protected static final Component TITLE = TConstruct.makeTranslation("gui", "modifier_worktable.title");
  protected static final Component TABLE_INFO = TConstruct.makeTranslation("gui", "modifier_worktable.info");
  private static final Component MODIFIERS = TConstruct.makeTranslation("gui", "tinker_station.modifiers");
  private static final ResourceLocation BACKGROUND = TConstruct.getResource("textures/gui/worktable.png");
  private static final Pattern[] INPUT_PATTERNS = {
    new Pattern(TConstruct.MOD_ID, "pickaxe"),
    new Pattern(TConstruct.MOD_ID, "ingot"),
    new Pattern(TConstruct.MOD_ID, "quartz")
  };

  /** Buttons to choose a modifier */
  private final ButtonGridWidget buttons = new ButtonGridWidget(BACKGROUND, 28, 15, this::getModifierCount);

  public ModifierWorktableScreen(ModifierWorktableContainerMenu container, Inventory playerInventory, Component title) {
    super(container, playerInventory, title);

    this.imageHeight = 184;

    this.tinkerInfo.yOffset = 0;
    this.modifierInfo.yOffset = this.tinkerInfo.imageHeight + 4;

    if (addChestSideInventory(playerInventory)) {
      enableArmorStandPreview = false;
    }
  }

  @Override
  protected void init() {
    super.init();
    if (tile != null) {
      LazyToolStack lazyResult = tile.getResult();
      if (lazyResult != null) {
        updateArmorStandPreview(lazyResult.getStack());
      } else {
        updateArmorStandPreview(menu.getSlot(ModifierWorktableBlockEntity.TINKER_SLOT).getItem());
      }
    }

    this.setupArmorStandPreview(-55, 134, 50);
  }

  @Override
  protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
    this.drawBackground(graphics, BACKGROUND);

    this.buttons.drawBackground(graphics, this.cornerX, this.cornerY, mouseX - this.cornerX, mouseY - this.cornerY, tile == null ? -1 : tile.getSelectedIndex());

    // draw slot icons
    List<Slot> slots = this.getMenu().getInputSlots();
    int max = Math.min(slots.size(), INPUT_PATTERNS.length);
    //? if <1.21.5
    RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
    for (int i = 0; i < max; i++) {
      this.drawIconEmpty(graphics, slots.get(i), INPUT_PATTERNS[i]);
    }
    if (tile != null) {
      List<ModifierEntry> modifiers = tile.getCurrentButtons();
      this.buttons.drawButtons(this.cornerX, this.cornerY, (index, x, y) -> ModifierIconManager.renderIcon(graphics, modifiers.get(index).getModifier(), x, y, 100, 16));
    }

    super.renderBg(graphics, partialTicks, mouseX, mouseY);

    renderArmorStand(graphics);
  }

  @Override
  protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
    super.renderTooltip(graphics, mouseX, mouseY);

    // determine which button we are hovering
    int index = this.buttons.getButtonAt(mouseX - this.cornerX, mouseY - this.cornerY);
    if (tile != null && index >= 0) {
      //? if >=1.21.6 {
      /*slimeknights.mantle.client.GuiCompat.renderTooltip(graphics, this.font, tile.getCurrentButtons().get(index).getDisplayName(), mouseX, mouseY);
      *///?} else {
      graphics.renderTooltip(this.font, tile.getCurrentButtons().get(index).getDisplayName(), mouseX, mouseY);
      //?}
    }
  }

  @Override
  public void updateDisplay() {
    this.buttons.updateButtons();

    if (tile != null) {
      LazyToolStack lazyResult = tile.getResult();
      // set armor stand preview to input or result
      if (lazyResult == null) {
        updateArmorStandPreview(menu.getSlot(ModifierWorktableBlockEntity.TINKER_SLOT).getItem());
      } else {
        updateArmorStandPreview(lazyResult.getStack());
      }


      // if we have a message, just stop now
      Component message = tile.getCurrentMessage();
      if (!message.getString().isEmpty()) {
        message(message);
        return;
      }

      if (lazyResult == null) {
        updateArmorStandPreview(menu.getSlot(ModifierWorktableBlockEntity.TINKER_SLOT).getItem());
        message(TABLE_INFO);
        return;
      }

      // reuse logic from tinker station for final result
      updateToolPanel(lazyResult);

      this.modifierInfo.setCaption(Component.empty());
      this.modifierInfo.setText(Component.empty());
      ToolStack result = lazyResult.getTool();
      if (result.hasTag(TinkerTags.Items.MODIFIABLE)) {
        updateModifierPanel(result);
      } else {
        // modifier crystals can show their modifier, along with anything else with a modifier there
        ModifierId modifierId = ModifierCrystalItem.getModifier(lazyResult.getStack());
        if (modifierId != null) {
          Modifier modifier = ModifierManager.getValue(modifierId);
          modifierInfo.setCaption(MODIFIERS);
          modifierInfo.setText(Collections.singletonList(modifier.getDisplayName()), Collections.singletonList(modifier.getDescription()));
        }
      }
    }
  }

  /* Scrollbar logic */

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
    this.buttons.stopDragging();

    if (this.tinkerInfo.handleMouseClicked(mouseX, mouseY, mouseButton)
        || this.modifierInfo.handleMouseClicked(mouseX, mouseY, mouseButton)) {
      return false;
    }

    if (this.buttons.mouseClicked(this.getMenu(), (int)mouseX - this.cornerX, (int)mouseY - this.cornerY)) {
      return true;
    }

    return super.mouseClicked(mouseX, mouseY, mouseButton);
  }

  @Override
  public boolean mouseDragged(double mouseX, double mouseY, int clickedMouseButton, double timeSinceLastClick, double unknown) {
    if (this.tinkerInfo.handleMouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick)
        || this.modifierInfo.handleMouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick)) {
      return false;
    }

    if (this.buttons.mouseDragged(mouseY - this.cornerY)) {
      return true;
    }

    return super.mouseDragged(mouseX, mouseY, clickedMouseButton, timeSinceLastClick, unknown);
  }

  @Override
  public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
    if (this.tinkerInfo.handleMouseScrolled(mouseX, mouseY, scrollY)
        || this.modifierInfo.handleMouseScrolled(mouseX, mouseY, scrollY)) {
      return false;
    }
    if (super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
      return true;
    }

    return this.buttons.mouseScrolled(scrollY);
  }

  @Override
  public boolean mouseReleased(double mouseX, double mouseY, int state) {
    if (this.tinkerInfo.handleMouseReleased(mouseX, mouseY, state)
        || this.modifierInfo.handleMouseReleased(mouseX, mouseY, state)) {
      return false;
    }
    return super.mouseReleased(mouseX, mouseY, state);
  }


  /* Messages */

  private Component getInfoTitle() {
    if (tile != null) {
      IModifierWorktableRecipe recipe = tile.getCurrentRecipe();
      if (recipe != null) {
        return recipe.getTitle();
      }
    }
    return TITLE;
  }

  /** Displays a message with the default title */
  public void message(Component message) {
    showMessage(getInfoTitle(), message);
  }

  //? if >=1.21.9 {
  /*@Override
  public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
    return this.keyPressed(event.key(), event.scancode(), event.modifiers());
  }
  *///?}

  //? if <1.21.9
  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    if (TinkerStationScreen.needsDisplayUpdate(keyCode)) {
      updateDisplay();
    }
    //? if >=1.21.9 {
    /*return super.keyPressed(new net.minecraft.client.input.KeyEvent(keyCode, scanCode, modifiers));
    *///?} else {
    return super.keyPressed(keyCode, scanCode, modifiers);
    //?}
  }

  //? if >=1.21.9 {
  /*@Override
  public boolean keyReleased(net.minecraft.client.input.KeyEvent event) {
    return this.keyReleased(event.key(), event.scancode(), event.modifiers());
  }
  *///?}

  //? if <1.21.9
  @Override
  public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
    if (TinkerStationScreen.needsDisplayUpdate(keyCode)) {
      updateDisplay();
    }
    //? if >=1.21.9 {
    /*return super.keyReleased(new net.minecraft.client.input.KeyEvent(keyCode, scanCode, modifiers));
    *///?} else {
    return super.keyReleased(keyCode, scanCode, modifiers);
    //?}
  }


  /* Helpers */

  /** Gets the number of modifiers */
  private int getModifierCount() {
    return tile == null ? 0 : tile.getCurrentButtons().size();
  }
}
