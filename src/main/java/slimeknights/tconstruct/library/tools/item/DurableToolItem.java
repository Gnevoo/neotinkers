package slimeknights.tconstruct.library.tools.item;

import slimeknights.mantle.item.action.ToolActionItem;
import slimeknights.mantle.item.action.ToolAction;
//? if >=1.20.3 {
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
//?}
//? if >=1.17
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import slimeknights.tconstruct.tools.TinkerToolActions;
import slimeknights.tconstruct.library.modifiers.hook.behavior.EnchantmentModifierHook;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import javax.annotation.Nullable;

/**
 * Modifiable item with durability. Vanilla reads properties such as the durability or the enchantments from the components of the stack,
 * for these items they come from the tool data instead. The mixins of {@link ItemStack} and of the places using it call the methods here.
 */
public interface DurableToolItem extends IModifiableDisplay, ToolActionItem/*? if >=1.17 {*/, FabricItem/*?}*/ /*? if <1.18.2 {*//*, slimeknights.tconstruct.compat.OldFabricItem *//*?}*/{
  /** Gets the size limit for the stack */
  default int getMaxStackSize(ItemStack stack) {
    return 1;
  }

  /** Checks if the tool changed in a way the player notices. The data of a tool also changes on its own, such as when repairing itself */
  /*? if >=1.17 {*/private/*?} else {*//*default*//*?}*/ boolean isVisiblyChanged(ItemStack oldStack, ItemStack newStack) {
    ToolStack oldTool = ToolStack.from(oldStack);
    ToolStack newTool = ToolStack.from(newStack);
    return !oldTool.getMaterials().equals(newTool.getMaterials())
      || !oldTool.getModifierList().equals(newTool.getModifierList())
      || !getDefaultAttributeModifiers(oldStack).equals(getDefaultAttributeModifiers(newStack));
  }

  //? if >=1.17
  @Override
  //? if >=1.20.5 {
  default boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
  //?} else {
  /*default boolean allowNbtUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
  *///?}
    return isVisiblyChanged(oldStack, newStack);
  }

  @Override
  default boolean canPerformAction(ItemStack stack, ToolAction action) {
    return stack.getCount() == 1 && ModifierUtil.canPerformAction(ToolStack.from(stack), action);
  }


  /* Durability */

  /** Gets the maximum damage of the tool */
  default int getMaxDamage(ItemStack stack) {
    return ToolDamageUtil.getFakeMaxDamage(stack);
  }

  /** Gets the current damage of the tool */
  default int getDamage(ItemStack stack) {
    return ToolStack.from(stack).getDamage();
  }

  /** Sets the damage of the tool */
  default void setDamage(ItemStack stack, int damage) {
    ToolStack.from(stack).setDamage(damage);
  }

  /**
   * Damages the tool running the hooks of its modifiers. Unlike vanilla items it is not consumed when broken
   * @param stack   Tool stack
   * @param amount  Damage to deal
   * @param entity  Entity using the tool, may be null
   * @return  True if the tool broke
   */
  default boolean damageTool(ItemStack stack, int amount, @Nullable LivingEntity entity) {
    return stack.isDamageableItem() && ToolDamageUtil.damage(ToolStack.from(stack), amount, entity, stack);
  }


  /* Attributes */

  /** Gets the attributes for the stack in all relevant slots */
  ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack);

  //? if <1.20.5 {
  /*@Override
  default com.google.common.collect.Multimap<net.minecraft.world.entity.ai.attributes.Attribute, net.minecraft.world.entity.ai.attributes.AttributeModifier> getAttributeModifiers(ItemStack stack, net.minecraft.world.entity.EquipmentSlot slot) {
    return getAttributeModifiers(ToolStack.from(stack), slot);
  }
  *///?}

  /** Checks if attacking with the tool disables shields */
  default boolean canDisableShield(ItemStack stack) {
    return canPerformAction(stack, TinkerToolActions.SHIELD_DISABLE);
  }


  /* Enchantments, the ones from modifiers are reported to gameplay logic but never stored in the stack */

  /** Gets the level of an enchantment granted by modifiers */
  default int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
    return EnchantmentModifierHook.getEnchantmentLevel(stack, enchantment);
  }

  /** Gets all enchantments granted by modifiers */
  default ItemEnchantments getAllEnchantments(ItemStack stack) {
    return EnchantmentModifierHook.getEnchantmentComponent(stack);
  }

  //? if >=1.21 {
  @Override
  default boolean canBeEnchantedWith(ItemStack stack, Holder<Enchantment> enchantment, EnchantingContext context) {
    return false;
  }
  //?} elif >=1.20.3 {
  /*@Override
  default boolean canBeEnchantedWith(ItemStack stack, Enchantment enchantment, EnchantingContext context) {
    return false;
  }
  *///?}


  /* Using */

  /**
   * Called when the stack stops being used for any reason, including changing the selected slot
   * @param stack     Stack in use
   * @param entity    Entity using it
   * @param timeLeft  Ticks left of the use duration
   */
  default void onStopUsing(ItemStack stack, LivingEntity entity, int timeLeft) {}

  /** Called when the stack in use is replaced by another of the same item, which is used from then on */
  default void onReplacedWhileUsing(ItemStack oldStack) {}


  /* Animations */

  //? if >=1.17
  @Override
  default boolean allowContinuingBlockBreaking(Player player, ItemStack oldStack, ItemStack newStack) {
    return !isVisiblyChanged(oldStack, newStack);
  }
}
