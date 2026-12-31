package slimeknights.tconstruct.tables.menu.slot;

import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Slot for accessing player armor */
public class ArmorSlot extends Slot {
  private static final ResourceLocation[] ARMOR_SLOT_BACKGROUNDS = new ResourceLocation[] {
    InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS,
    InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
    InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
    InventoryMenu.EMPTY_ARMOR_SLOT_HELMET
  };

  private final Player player;
  private final EquipmentSlot slotType;

  public ArmorSlot(Inventory inv, EquipmentSlot slotType, int xPosition, int yPosition) {
    super(inv, 36 + slotType.getIndex(), xPosition, yPosition);
    this.player = inv.player;
    this.slotType = slotType;
  }

  @Override
  public /*? if >=1.21.4 {*//*ResourceLocation*//*?} else {*/Pair<ResourceLocation,ResourceLocation>/*?}*/ getNoItemIcon() {
    return /*? if >=1.21.4 {*//**//*?} else {*/Pair.of(InventoryMenu.BLOCK_ATLAS, /*?}*/ARMOR_SLOT_BACKGROUNDS[slotType.getIndex()]/*? if >=1.21.4 {*//**//*?} else {*/)/*?}*/;
  }

  @Override
  public int getMaxStackSize() {
    return 1;
  }

  @Override
  public boolean mayPlace(ItemStack stack) {
    return /*? if <1.17 {*//*net.minecraft.world.entity.Mob.getEquipmentSlotForItem(stack)*//*?} else {*/player.getEquipmentSlotForItem(stack)/*?}*/ == slotType;
  }

  @Override
  public boolean mayPickup(Player player) {
    ItemStack stack = this.getItem();
    return stack.isEmpty() || player.isCreative() || !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
  }
}
