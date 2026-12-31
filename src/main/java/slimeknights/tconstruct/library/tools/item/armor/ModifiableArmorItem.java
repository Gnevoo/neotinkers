package slimeknights.tconstruct.library.tools.item.armor;

import slimeknights.tconstruct.library.tools.item.EnderMaskItem;
import slimeknights.tconstruct.library.tools.item.DurableToolItem;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import lombok.Getter;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
//? if >=1.21.5 {
/*import net.minecraft.world.item.equipment.ArmorType;
*///?} else {
import net.minecraft.world.item.ArmorItem;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import slimeknights.mantle.client.SafeClientAccess;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.display.DurabilityDisplayModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.SlotStackModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.build.RarityModule;
import slimeknights.tconstruct.library.tools.capability.inventory.ToolInventoryCapability;
import slimeknights.tconstruct.library.tools.definition.ModifiableArmorMaterial;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.definition.module.display.ToolNameHook;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.helper.TooltipUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.StatsNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.part.MaterialItem;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.utils.LegacyData;
import slimeknights.tconstruct.library.utils.Util;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

public class ModifiableArmorItem extends /*? if >=1.21.2 {*//*Item*//*?} else {*/ArmorItem/*?}*/ implements DurableToolItem, EnderMaskItem {
  /** Volatile modifier tag to make piglins neutal when worn */
  public static final ResourceLocation PIGLIN_NEUTRAL = TConstruct.getResource("piglin_neutral");
  /** Volatile modifier tag to make this item an elytra */
  public static final ResourceLocation ELYTRA = TConstruct.getResource("elyta");
  /** Volatile flag for a boot item to walk on powdered snow. Cold immunity is handled through a tag */
  public static final ResourceLocation SNOW_BOOTS = TConstruct.getResource("snow_boots");
  /** Volatile flag for an item to act as an enderman mask, stopping them from getting angry. */
  public static final ResourceLocation ENDERMASK = TConstruct.getResource("endermask");

  @Getter
  private final ToolDefinition toolDefinition;
  //? if >=1.21.2 {
  /*@Getter
  private final ArmorType type;
  *///?} elif <1.19.4 {
  /*@Getter
  private final ArmorItem.Type type;
  *///?}
  /** Cache of the tool built for rendering */
  private ItemStack toolForRendering = null;
  public ModifiableArmorItem(DummyArmorMaterial materialIn, ArmorItem.Type type, Item.Properties builderIn, ToolDefinition toolDefinition) {
    //? if >=1.21.2 {
    /*// our renderers draw the armor, but without a model the game also shows helmets as an item over the head
    super(slimeknights.mantle.util.RegistryCompat.copy(builderIn).component(
      net.minecraft.core.component.DataComponents.EQUIPPABLE,
      net.minecraft.world.item.equipment.Equippable.builder(type.getSlot()).setEquipSound(net.minecraft.core.Holder.direct(materialIn.getEquipSound()))./^? if >=1.21.4 {^//^setAsset(net.minecraft.resources.ResourceKey.create(net.minecraft.world.item.equipment.EquipmentAssets.ROOT_ID, slimeknights.tconstruct.TConstruct.getResource("modifiable")))^//^?} else {^/setModel(slimeknights.tconstruct.TConstruct.getResource("modifiable"))/^?}^/.build()));
    this.type = type;
    *///?} elif <1.19.4 {
    /*super(materialIn.getArmorMaterial(), type.getSlot(), builderIn);
    this.type = type;
    *///?} else {
    super(materialIn.getArmorMaterial(), type, builderIn);
    //?}
    this.toolDefinition = toolDefinition;
  }

  public ModifiableArmorItem(ModifiableArmorMaterial material, ArmorItem.Type type, Item.Properties properties) {
    this(material, type, properties, Objects.requireNonNull(material.getArmorDefinition(type), "Missing tool definition for " + type.getName()));
  }

  //? if >=1.20.5 {
  /*? if <1.21.9 {*/@Override/*?}*/
  public void verifyComponentsAfterLoad(ItemStack stack) {
    // tools saved by 1.20.1 come out of the world upgrade with their data in custom data
    LegacyData.migrateToolStack(stack);
  }
  //?}

  /* Basic properties */

  //? if >=1.21.2 || <1.19.4 {
  /*/^* Gets the slot to wear this in ^/
  public EquipmentSlot getEquipmentSlot() {
    return type.getSlot();
  }
  *///?}

  /** Checks if the wearer does not sink in powder snow */
  public boolean canWalkOnPowderedSnow(ItemStack stack) {
    return type == ArmorItem.Type.BOOTS && ModifierUtil.checkVolatileFlag(stack, SNOW_BOOTS);
  }

  @Override
  public boolean isEnderMask(ItemStack stack) {
    return type == ArmorItem.Type.HELMET && ModifierUtil.checkVolatileFlag(stack, ENDERMASK);
  }


  /* Enchantments */

  @Override
  public boolean isEnchantable(ItemStack stack) {
    return false;
  }

  @Override
  public int getEnchantmentValue() {
    return 0;
  }

  /* Loading */

  //? if >=1.21.5 {
  /*@Override
  public void onCraftedBy(ItemStack stack, Player playerIn) {
  *///?} else {
  @Override
  public void onCraftedBy(ItemStack stack, Level levelIn, Player playerIn) {
  //?}
    ToolStack.ensureInitialized(stack, getToolDefinition());
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level levelIn, Player playerIn, InteractionHand handIn) {
    if (playerIn.isCrouching()) {
      ItemStack stack = playerIn.getItemInHand(handIn);
      InteractionResult result = ToolInventoryCapability.tryOpenContainer(stack, null, getToolDefinition(), playerIn, Util.getSlotType(handIn));
      if (result.consumesAction()) {
        return new InteractionResultHolder<>(result, stack);
      }
    }
    return super.use(levelIn, playerIn, handIn);
  }


  /* Display */

  @Override
  public boolean isFoil(ItemStack stack) {
    // we use enchantments to handle some modifiers, so don't glow from them
    // however, if a modifier wants to glow let them
    return ModifierUtil.checkVolatileFlag(stack, SHINY);
  }


  /* Item entity */

  @Override
  public void onDestroyed(ItemEntity entity) {
    ToolInventoryCapability.onDestroyed(entity);
  }


  /* Damage/Durability */


  /* Durability display */

  @Override
  public boolean isBarVisible(ItemStack pStack) {
    return DurabilityDisplayModifierHook.showDurabilityBar(pStack);
  }

  @Override
  public int getBarColor(ItemStack pStack) {
    return DurabilityDisplayModifierHook.getDurabilityRGB(pStack);
  }

  @Override
  public int getBarWidth(ItemStack pStack) {
    return DurabilityDisplayModifierHook.getDurabilityWidth(pStack);
  }


  /* Armor properties */

  @Override
  public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
    return false;
  }


  /** Base resource location for the armor stat attribute modifier IDs, suffixed with the slot and stat */
  private static final ResourceLocation ARMOR_MODIFIER = TConstruct.getResource("armor");

  @Override
  public Multimap<Attribute,AttributeModifier> getAttributeModifiers(IToolStackView tool, EquipmentSlot slot) {
    if (slot != getEquipmentSlot()) {
      return ImmutableMultimap.of();
    }

    ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
    if (!tool.isBroken()) {
      // base stats; in 1.21 attribute modifiers are keyed by a stable ResourceLocation (was UUID+name) and use ADD_VALUE
      StatsNBT statsNBT = tool.getStats();
      String slotName = slot.getName();
      float armor = statsNBT.get(ToolStats.ARMOR);
      if (armor > 0) {
        builder.put(Attributes.ARMOR.value(), new AttributeModifier(ARMOR_MODIFIER.withSuffix("." + slotName + ".armor"), armor, AttributeModifier.Operation.ADD_VALUE));
      }
      float toughness = statsNBT.get(ToolStats.ARMOR_TOUGHNESS);
      if (toughness > 0) {
        builder.put(Attributes.ARMOR_TOUGHNESS.value(), new AttributeModifier(ARMOR_MODIFIER.withSuffix("." + slotName + ".toughness"), toughness, AttributeModifier.Operation.ADD_VALUE));
      }
      double knockbackResistance = statsNBT.get(ToolStats.KNOCKBACK_RESISTANCE);
      if (knockbackResistance > 0) {
        builder.put(Attributes.KNOCKBACK_RESISTANCE.value(), new AttributeModifier(ARMOR_MODIFIER.withSuffix("." + slotName + ".knockback_resistance"), knockbackResistance, AttributeModifier.Operation.ADD_VALUE));
      }
      // grab attributes from modifiers
      BiConsumer<Attribute,AttributeModifier> attributeConsumer = builder::put;
      for (ModifierEntry entry : tool.getModifierList()) {
        entry.getHook(ModifierHooks.ATTRIBUTES).addAttributes(tool, entry, slot, attributeConsumer);
      }
    }

    return builder.build();
  }

  @Override
  public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
    return buildAttributeModifiers(stack, getEquipmentSlot());
  }


  /* Elytra */

  /**
   * Checks if the chestplate of the entity keeps it flying
   * @param entity  Entity wearing the chestplate
   * @param tick    If true, the entity is flying so the chestplate needs to be damaged. If false, it may be on the client
   * @return  True if the entity can fly
   */
  public static boolean useElytra(LivingEntity entity, boolean tick) {
    ItemStack stack = entity.getItemBySlot(EquipmentSlot.CHEST);
    if (!(stack.getItem() instanceof ModifiableArmorItem)) {
      return false;
    }
    ToolStack tool = ToolStack.from(stack);
    if (tool.isBroken() || !tool.getVolatileData().getBoolean(ELYTRA)) {
      return false;
    }
    if (tick) {
      // if any modifier says stop flying, stop flying
      int flightTicks = entity.getFallFlyingTicks();
      for (ModifierEntry entry : tool.getModifierList()) {
        if (entry.getHook(ModifierHooks.ELYTRA_FLIGHT).elytraFlightTick(tool, entry, entity, flightTicks)) {
          return false;
        }
      }
      // damage the tool and keep flying
      if (!entity.level().isClientSide && (flightTicks + 1) % 20 == 0) {
        ToolDamageUtil.damageAnimated(tool, 1, entity, EquipmentSlot.CHEST);
      }
    }
    return true;
  }


  /* Ticking */

  //? if >=1.21.5 {
  /*@Override
  public void inventoryTick(ItemStack stack, net.minecraft.server.level.ServerLevel levelIn, Entity entityIn, EquipmentSlot slot) {
    int itemSlot = slot == null ? -1 : slot.getIndex();
    boolean isSelected = slot == EquipmentSlot.MAINHAND;
  *///?} else {
  @Override
  public void inventoryTick(ItemStack stack, Level levelIn, Entity entityIn, int itemSlot, boolean isSelected) {
  //?}
    // don't care about non-living, they skip most tool context
    if (entityIn instanceof LivingEntity living) {
      ToolStack tool = ToolStack.from(stack);
      if (!levelIn.isClientSide) {
        tool.ensureHasData();
      }
      List<ModifierEntry> modifiers = tool.getModifierList();
      if (!modifiers.isEmpty()) {
        boolean isCorrectSlot = living.getItemBySlot(getEquipmentSlot()) == stack;
        // we pass in the stack for most custom context, but for the sake of armor its easier to tell them that this is the correct slot for effects
        for (ModifierEntry entry : modifiers) {
          entry.getHook(ModifierHooks.INVENTORY_TICK).onInventoryTick(tool, entry, levelIn, living, itemSlot, isSelected, isCorrectSlot, stack);
        }
      }
    }
  }

  @Override
  public boolean overrideStackedOnOther(ItemStack held, Slot slot, ClickAction action, Player player) {
    return SlotStackModifierHook.overrideStackedOnOther(held, slot, action, player) || super.overrideStackedOnOther(held, slot, action, player);
  }

  @Override
  public boolean overrideOtherStackedOnMe(ItemStack slotStack, ItemStack held, Slot slot, ClickAction action, Player player, SlotAccess access) {
    return SlotStackModifierHook.overrideOtherStackedOnMe(slotStack, held, slot, action, player, access) || super.overrideOtherStackedOnMe(slotStack, held, slot, action, player, access);
  }


  /* Tooltips */

  @Override
  public Component getName(ItemStack stack) {
    // 1.21 removed Item#getRarity(ItemStack), so style the name with the tool rarity directly
    return MaterialItem.withRarity(ToolNameHook.getName(getToolDefinition(), stack), RarityModule.getRarity(stack));
  }

  //? if >=1.21.5 {
  /*@Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> consumer, TooltipFlag flag) {
    List<Component> list = new java.util.ArrayList<>();
    appendHoverTextList(stack, context, list, flag);
    list.forEach(consumer);
  }
  *///?}
  //? if <1.21.5
  @Override
  public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    TooltipUtil.addInformation(this, stack, context, tooltip, SafeClientAccess.getTooltipKey(), flag);
  }

  @Override
  public List<Component> getStatInformation(IToolStackView tool, @Nullable Player player, List<Component> tooltips, TooltipKey key, TooltipFlag tooltipFlag) {
    tooltips = TooltipUtil.getArmorStats(tool, player, tooltips, key, tooltipFlag);
    TooltipUtil.addAttributes(this, tool, player, tooltips, TooltipUtil.SHOW_ARMOR_ATTRIBUTES, getEquipmentSlot());
    return tooltips;
  }
  // TODO(neoport): getDefaultTooltipHideFlags removed in 1.21; tooltip visibility is now per-component (showInTooltip).
  //  Hiding vanilla modifier/attribute tooltip lines must move to the component layer when the tool is built.

  /* Display items */

  @Override
  public ItemStack getRenderTool() {
    if (toolForRendering == null) {
      toolForRendering = ToolBuildHandler.buildToolForRendering(this, this.getToolDefinition());
    }
    return toolForRendering;
  }
}
