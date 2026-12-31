package slimeknights.tconstruct.tools.logic;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.events.ToolEquipmentChangeCallback;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.tools.context.EquipmentChangeContext;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.EnumMap;
import java.util.Map;

/**
 * Logic to make it easy for modifiers to respond to equipment changes, primarily used for armor.
 */
public class EquipmentChangeWatcher {
  private EquipmentChangeWatcher() {}

  /** Last known equipment of client players, as only the server knows when equipment changes */
  private static final AttachmentType<PlayerLastEquipment> LAST_EQUIPMENT = AttachmentRegistry.createDefaulted(TConstruct.getResource("equipment_watcher"), PlayerLastEquipment::new);

  /** Registers the event for the server */
  public static void init() {
    //? if >=1.19.3
    ServerEntityEvents.EQUIPMENT_CHANGE.register(EquipmentChangeWatcher::runModifierHooks);
  }

  /** Looks for changes in the equipment of a client player, call each tick */
  public static void updateClient(Player player) {
    player.getAttachedOrCreate(LAST_EQUIPMENT).update(player);
  }


  /* Helpers */

  /** Shared modifier hook logic */
  /*? if <1.19.3 {*//*public*//*?} else {*/private/*?}*/ static void runModifierHooks(LivingEntity entity, EquipmentSlot changedSlot, ItemStack original, ItemStack replacement) {
    EquipmentChangeContext context = new EquipmentChangeContext(entity, changedSlot, original, replacement);

    // first, fire event to notify an item was removed
    IToolStackView tool = context.getOriginalTool();
    if (tool != null && ModifierUtil.validArmorSlot(tool, changedSlot)) {
      for (ModifierEntry entry : tool.getModifierList()) {
        entry.getHook(ModifierHooks.EQUIPMENT_CHANGE).onUnequip(tool, entry, context);
      }
    }

    // next, fire event to notify an item was added
    tool = context.getReplacementTool();
    if (tool != null && ModifierUtil.validArmorSlot(tool, changedSlot)) {
      for (ModifierEntry entry : tool.getModifierList()) {
        entry.getHook(ModifierHooks.EQUIPMENT_CHANGE).onEquip(tool, entry, context);
      }
    }

    // finally, fire events on all other slots to say something changed
    for (EquipmentSlot otherSlot : EquipmentSlot.values()) {
      if (otherSlot != changedSlot) {
        tool = context.getValidTool(otherSlot);
        if (tool != null) {
          for (ModifierEntry entry : tool.getModifierList()) {
            entry.getHook(ModifierHooks.EQUIPMENT_CHANGE).onEquipmentChange(tool, entry, context, otherSlot);
          }
        }
      }
    }
    // fire event for modifiers that want to watch equipment when not equipped
    ToolEquipmentChangeCallback.EVENT.invoker().onEquipmentChange(context);
  }

  /** Equipment that a player had the last time we checked */
  private static class PlayerLastEquipment {
    private final Map<EquipmentSlot,ItemStack> lastItems = new EnumMap<>(EquipmentSlot.class);

    /** Runs the modifier hooks for each slot that changed */
    private void update(Player player) {
      for (EquipmentSlot slot : EquipmentSlot.values()) {
        ItemStack newStack = player.getItemBySlot(slot);
        ItemStack oldStack = lastItems.getOrDefault(slot, ItemStack.EMPTY);
        if (!ItemStack.matches(oldStack, newStack)) {
          lastItems.put(slot, newStack.copy());
          runModifierHooks(player, slot, oldStack, newStack);
        }
      }
    }
  }
}
