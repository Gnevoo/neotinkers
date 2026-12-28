package slimeknights.tconstruct.tables.client.inventory.widget;

import lombok.RequiredArgsConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.util.function.IntSupplier;

/**
 * Grid of 4 by 4 buttons with a scrollbar on the right, used to choose a recipe. The menu receives the index of the button clicked.
 * All mouse positions are relative to the corner of the screen.
 */
@RequiredArgsConstructor
public class ButtonGridWidget {
  /** Buttons in each row, also the number of rows visible */
  private static final int COLUMNS = 4;
  /** Number of buttons visible at once */
  private static final int VISIBLE_BUTTONS = COLUMNS * COLUMNS;
  /** Width and height of a button */
  private static final int BUTTON_SIZE = 18;
  /** U coordinate of the button texture */
  private static final int BUTTON_U = 176;
  /** V coordinate of the first button texture, followed by the selected and hovered textures */
  private static final int BUTTON_V = 15;

  /** Texture U for the scrollbar handle */
  private static final int HANDLE_U = 176;
  /** Texture U for the scrollbar handle when there is nothing to scroll */
  private static final int HANDLE_U_DISABLED = 188;
  /** Width of the scrollbar */
  private static final int SLIDER_WIDTH = 12;
  /** Height of the scrollbar handle */
  private static final int HANDLE_HEIGHT = 15;
  /** Height of the full scrollbar */
  private static final int BAR_HEIGHT = COLUMNS * BUTTON_SIZE;
  /** Distance the handle can move */
  private static final int SCROLLABLE_AREA = BAR_HEIGHT + 2 - HANDLE_HEIGHT;
  /** Offset of the scrollbar from the left of the grid */
  private static final int SLIDER_OFFSET = COLUMNS * BUTTON_SIZE + 3;

  /** Texture containing the buttons and the scrollbar handle */
  private final ResourceLocation texture;
  /** Position of the grid in the screen */
  private final int left, top;
  /** Gets the current number of buttons */
  private final IntSupplier buttonCount;

  /** Current scrollbar position, between 0 and 1 */
  private float sliderProgress = 0;
  /** If true, the player is dragging the scrollbar */
  private boolean draggingSlider = false;
  /** Index of the first button to display, always the start of a row */
  private int firstButton = 0;


  /* Drawing */

  /** Callback to draw the contents of a button */
  @FunctionalInterface
  public interface ButtonRenderer {
    /**
     * Draws the button contents in a 16x16 area
     * @param index  Button index
     * @param x      Absolute X position
     * @param y      Absolute Y position
     */
    void draw(int index, int x, int y);
  }

  /**
   * Draws the scrollbar and the background of each button
   * @param graphics  Graphics instance
   * @param cornerX   Screen corner X
   * @param cornerY   Screen corner Y
   * @param mouseX    Mouse X relative to the corner
   * @param mouseY    Mouse Y relative to the corner
   * @param selected  Index of the selected button
   */
  public void drawBackground(GuiGraphics graphics, int cornerX, int cornerY, int mouseX, int mouseY, int selected) {
    graphics.blit(texture, cornerX + left + SLIDER_OFFSET, cornerY + top + (int)(SCROLLABLE_AREA * sliderProgress), canScroll() ? HANDLE_U : HANDLE_U_DISABLED, 0, SLIDER_WIDTH, HANDLE_HEIGHT);

    int hovered = getButtonAt(mouseX, mouseY);
    int last = getLastButton();
    for (int i = firstButton; i < last; i++) {
      int v = BUTTON_V;
      if (i == selected) {
        v += BUTTON_SIZE;
      } else if (i == hovered) {
        v += 2 * BUTTON_SIZE;
      }
      graphics.blit(texture, cornerX + getButtonX(i), cornerY + getButtonY(i), BUTTON_U, v, BUTTON_SIZE, BUTTON_SIZE);
    }
  }

  /** Draws the contents of all visible buttons */
  public void drawButtons(int cornerX, int cornerY, ButtonRenderer renderer) {
    int last = getLastButton();
    for (int i = firstButton; i < last; i++) {
      renderer.draw(i, cornerX + getButtonX(i) + 1, cornerY + getButtonY(i) + 1);
    }
  }


  /* Input */

  /** Gets the index of the button at the given position, or -1 if none */
  public int getButtonAt(int mouseX, int mouseY) {
    int x = mouseX - left;
    int y = mouseY - top;
    if (x >= 0 && y >= 0 && x < COLUMNS * BUTTON_SIZE && y < COLUMNS * BUTTON_SIZE) {
      int index = firstButton + y / BUTTON_SIZE * COLUMNS + x / BUTTON_SIZE;
      if (index < buttonCount.getAsInt()) {
        return index;
      }
    }
    return -1;
  }

  /**
   * Handles a mouse click
   * @return  True if a button was clicked
   */
  public boolean mouseClicked(AbstractContainerMenu menu, int mouseX, int mouseY) {
    int index = getButtonAt(mouseX, mouseY);
    if (index >= 0) {
      Minecraft minecraft = Minecraft.getInstance();
      assert minecraft.player != null && minecraft.gameMode != null;
      if (menu.clickMenuButton(minecraft.player, index)) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
        return true;
      }
    }
    // clicking the scrollbar does not consume the event, dragging it does
    int sliderX = mouseX - left - SLIDER_OFFSET;
    int sliderY = mouseY - top;
    draggingSlider = sliderX >= 0 && sliderX < SLIDER_WIDTH && sliderY >= 0 && sliderY < BAR_HEIGHT;
    return false;
  }

  /** Stops dragging the scrollbar */
  public void stopDragging() {
    draggingSlider = false;
  }

  /**
   * Handles dragging the mouse
   * @return  True if the scrollbar moved
   */
  public boolean mouseDragged(double mouseY) {
    if (draggingSlider && canScroll()) {
      setProgress((float)(mouseY - top - HANDLE_HEIGHT / 2f) / (BAR_HEIGHT - HANDLE_HEIGHT));
      return true;
    }
    return false;
  }

  /**
   * Handles the mouse wheel
   * @return  True if the scrollbar moved
   */
  public boolean mouseScrolled(double amount) {
    if (canScroll()) {
      setProgress((float)(sliderProgress - amount / getHiddenRows()));
      return true;
    }
    return false;
  }

  /** Keeps the scrollbar in a valid position, call when the number of buttons may have changed */
  public void updateButtons() {
    if (canScroll()) {
      firstButton = Math.min(firstButton, getHiddenRows() * COLUMNS);
      sliderProgress = firstButton / (float)COLUMNS / getHiddenRows();
    } else {
      firstButton = 0;
      sliderProgress = 0;
    }
  }


  /* Helpers */

  /** Gets the X position of a visible button */
  private int getButtonX(int index) {
    return left + (index - firstButton) % COLUMNS * BUTTON_SIZE;
  }

  /** Gets the Y position of a visible button */
  private int getButtonY(int index) {
    return top + (index - firstButton) / COLUMNS * BUTTON_SIZE;
  }

  /** Gets the index after the last visible button */
  private int getLastButton() {
    return Math.min(firstButton + VISIBLE_BUTTONS, buttonCount.getAsInt());
  }

  /** If true, there are more buttons than we can show */
  private boolean canScroll() {
    return buttonCount.getAsInt() > VISIBLE_BUTTONS;
  }

  /** Gets the number of rows that do not fit */
  private int getHiddenRows() {
    return Mth.positiveCeilDiv(buttonCount.getAsInt(), COLUMNS) - COLUMNS;
  }

  /** Updates the scrollbar and the first visible row */
  private void setProgress(float progress) {
    sliderProgress = Mth.clamp(progress, 0, 1);
    firstButton = Math.round(sliderProgress * getHiddenRows()) * COLUMNS;
  }
}
