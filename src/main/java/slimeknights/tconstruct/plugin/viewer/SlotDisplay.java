package slimeknights.tconstruct.plugin.viewer;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.TooltipFlag;
import slimeknights.mantle.client.model.NBTKeyModel;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.SlotType.SlotCount;
import slimeknights.tconstruct.tools.TinkerModifiers;

import javax.annotation.Nullable;
import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Icons and tooltips for modifier slots in recipe viewers */
public final class SlotDisplay {
  private SlotDisplay() {}

  private static final String KEY_SLOT = TConstruct.makeTranslationKey("jei", "modifiers.slot");
  private static final String KEY_SLOTS = TConstruct.makeTranslationKey("jei", "modifiers.slots");
  /** Tooltip for recipes that need no slots */
  public static final List<Component> TEXT_FREE = List.of(TConstruct.makeTranslation("jei", "modifiers.free"));
  private static final String KEY_INGREDIENT = TConstruct.makeTranslationKey("jei", "modifier_slot.ingredient");
  private static final String KEY_ID = TConstruct.makeTranslationKey("jei", "modifier_slot.id");

  /** Cache of sprite for each slot type */
  private static final Map<SlotType, TextureAtlasSprite> SLOT_SPRITES = new HashMap<>();
  /** Lookup for sprite for a slot type */
  private static final Function<SlotType, TextureAtlasSprite> SLOT_LOOKUP = slotType -> {
    Minecraft minecraft = Minecraft.getInstance();
    ModelManager modelManager = minecraft.getModelManager();
    BakedModel model = /*? if >=1.21.4 {*//*slimeknights.mantle.client.model.item.OverridesItemModel.getDefaultModel(new net.minecraft.world.item.ItemStack(TinkerModifiers.creativeSlotItem.get()))*//*?} elif >=1.21.2 {*//*minecraft.getModelManager().getModel(net.minecraft.client.resources.model.ModelResourceLocation.inventory(TinkerModifiers.creativeSlotItem.getId()))*//*?} else {*/minecraft.getItemRenderer().getItemModelShaper().getItemModel(TinkerModifiers.creativeSlotItem.get())/*?}*/;
    if (model != null && model.getOverrides() instanceof NBTKeyModel.Overrides overrides) {
      Material material = overrides.getTexture(slotType == null ? "slotless" : slotType.getName());
      return /*? if >=1.21.9 {*//*slimeknights.mantle.client.AtlasCompat.sprite(material)*//*?} else {*/modelManager.getAtlas(material.atlasLocation()).getSprite(material.texture())/*?}*/;
    }
    return /*? if >=1.21.9 {*//*slimeknights.mantle.client.AtlasCompat.blockAtlasSprite(MissingTextureAtlasSprite.getLocation())*//*?} else {*/modelManager.getAtlas(InventoryMenu.BLOCK_ATLAS).getSprite(MissingTextureAtlasSprite.getLocation())/*?}*/;
  };

  /** Renders the number of slots and their icon in a 24x16 area */
  public static void renderCount(GuiGraphics graphics, @Nullable SlotCount slots, int x, int y) {
    if (slots != null && slots.count() > 0) {
      String text = Integer.toString(slots.count());
      Font font = Minecraft.getInstance().font;
      graphics.drawString(font, text, x + 9 - font.width(text), y + 5, Color.GRAY.getRGB(), false);
    }
    renderIcon(graphics, SlotCount.type(slots), x + 8, y);
  }

  /** Renders just the slot type icon in a 16x16 area, null for the slotless icon */
  public static void renderIcon(GuiGraphics graphics, @Nullable SlotType type, int x, int y) {
    graphics.blit(x, y, 0, 16, 16, SLOT_SPRITES.computeIfAbsent(type, SLOT_LOOKUP));
  }

  /** Tooltip naming the slots required by a recipe */
  public static List<Component> getInputTooltip(@Nullable SlotCount slots, TooltipFlag flag) {
    if (slots == null || slots.count() <= 0) {
      return TEXT_FREE;
    }
    int count = slots.count();
    SlotType type = slots.type();
    return appendId(type, count == 1
      ? Component.translatable(KEY_SLOT, type.getDisplayName())
      : Component.translatable(KEY_SLOTS, count, type.getDisplayName()), flag);
  }

  /** Tooltip naming the slots granted by a recipe */
  public static List<Component> getOutputTooltip(SlotCount slots, TooltipFlag flag) {
    SlotType type = slots.type();
    return appendId(type, type.format(slots.count()), flag);
  }

  /** Tooltip for a slot type in the ingredient list */
  public static List<Component> getIngredientTooltip(SlotType type, TooltipFlag flag) {
    return appendId(type, Component.translatable(KEY_INGREDIENT, type.getDisplayName()), flag);
  }

  /** Appends the ID in advanced tooltips */
  private static List<Component> appendId(SlotType type, Component text, TooltipFlag flag) {
    if (flag.isAdvanced()) {
      return List.of(text, Component.translatable(KEY_ID, type.getName()).withStyle(ChatFormatting.DARK_GRAY));
    }
    return List.of(text);
  }

  /** Clears the sprite cache, called when the recipe viewer reloads */
  public static void clearCache() {
    SLOT_SPRITES.clear();
  }
}
