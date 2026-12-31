package slimeknights.tconstruct.tools.logic;

import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.EntityInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability.ComputableDataKey;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.item.EntityAttackItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.utils.Util;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * This class handles interaction based event hooks
 */
public class InteractionHandler {
  public static final EquipmentSlot[] HAND_SLOTS = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};

  /** Phase for the chestplate, which takes over the interaction so it has to run after all other listeners */
  private static final ResourceLocation CHESTPLATE_PHASE = TConstruct.getResource("chestplate");

  /** Registers the listeners of events */
  public static void init() {
    UseEntityCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, CHESTPLATE_PHASE);
    UseEntityCallback.EVENT.register(InteractionHandler::beforeEntityInteract);
    UseEntityCallback.EVENT.register(CHESTPLATE_PHASE, InteractionHandler::afterEntityInteract);
    UseBlockCallback.EVENT.register(InteractionHandler::toolInteractBeforeBlock);
    UseBlockCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, CHESTPLATE_PHASE);
    UseBlockCallback.EVENT.register(CHESTPLATE_PHASE, InteractionHandler::chestplateInteractWithBlock);
    AttackBlockCallback.EVENT.register(InteractionHandler::leftClickBlock);
  }

  /** Implements {@link EntityInteractionModifierHook#beforeEntityUse(IToolStackView, ModifierEntry, Player, Entity, InteractionHand, InteractionSource)} */
  private static InteractionResult beforeEntityInteract(Player player, Level level, InteractionHand hand, Entity target, @Nullable EntityHitResult hit) {
    // the event runs twice, first with the position of the hit for entities that care about it
    if (hit != null || player.isSpectator()) {
      return InteractionResult.PASS;
    }
    ItemStack stack = player.getItemInHand(hand);
    InteractionSource source = InteractionSource.RIGHT_CLICK;
    if (!stack.is(TinkerTags.Items.INTERACTABLE_RIGHT)) {
      // if the hand is empty, allow performing chestplate interaction (assuming a modifiable chestplate)
      if (stack.isEmpty()) {
        stack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (stack.is(TinkerTags.Items.INTERACTABLE_ARMOR)) {
          source = InteractionSource.ARMOR;
        } else {
          return InteractionResult.PASS;
        }
      } else {
        return InteractionResult.PASS;
      }
    }
    if (!player.getCooldowns().isOnCooldown(stack.getItem())) {
      // actual interaction hook
      ToolStack tool = ToolStack.from(stack);
      for (ModifierEntry entry : tool.getModifierList()) {
        // exit on first successful result
        InteractionResult result = entry.getHook(ModifierHooks.ENTITY_INTERACT).beforeEntityUse(tool, entry, player, target, hand, source);
        if (result.consumesAction()) {
          return result;
        }
      }
    }
    return InteractionResult.PASS;
  }

  /** Implements {@link EntityInteractionModifierHook#afterEntityUse(IToolStackView, ModifierEntry, Player, LivingEntity, InteractionHand, InteractionSource)} for chestplates */
  private static InteractionResult afterEntityInteract(Player player, Level level, InteractionHand hand, Entity target, @Nullable EntityHitResult hit) {
    if (hit != null || !canUseChestplate(player, hand)) {
      return InteractionResult.PASS;
    }
    // from this point on, we are taking over interaction logic, to ensure chestplate hooks run in the right order
    // if nothing consumes the action, vanilla repeats the interaction with the entity, which has nothing to do
    ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
    ToolStack tool = ToolStack.from(chestplate);

    // initial entity interaction
    InteractionResult result = target.interact(player, hand/*? if >=26.1 {*//*, hit != null ? hit.getLocation().subtract(target.position()) : net.minecraft.world.phys.Vec3.ZERO*//*?}*/);
    if (result.consumesAction()) {
      return result;
    }

    // after entity use for chestplates
    if (target instanceof LivingEntity livingTarget) {
      for (ModifierEntry entry : tool.getModifierList()) {
        // exit on first successful result
        result = entry.getHook(ModifierHooks.ENTITY_INTERACT).afterEntityUse(tool, entry, player, livingTarget, hand, InteractionSource.ARMOR);
        if (result.consumesAction()) {
          return result;
        }
      }
    }

    // did not interact with an entity? try direct interaction
    // needs to be run here as the interact empty hook does not fire when targeting entities
    return onChestplateUse(player, chestplate, hand);
  }

  /** Checks if the hand is empty and the player has a chestplate that may be used with it */
  private static boolean canUseChestplate(Player player, InteractionHand hand) {
    if (player.isSpectator() || !player.getItemInHand(hand).isEmpty()) {
      return false;
    }
    // TODO: add a modifier tag so we only take over the interaction if a modifier needs it
    ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
    return chestplate.is(TinkerTags.Items.INTERACTABLE_ARMOR) && !player.getCooldowns().isOnCooldown(chestplate.getItem());
  }

  /** Runs one of the two blockUse hooks for a chestplate */
  private static InteractionResult onBlockUse(UseOnContext context, IToolStackView tool, ItemStack stack, Function<ModifierEntry, InteractionResult> callback) {
    Player player = context.getPlayer();
    Level world = context.getLevel();
    BlockInWorld info = new BlockInWorld(world, context.getClickedPos(), false);
    if (player != null && !player.getAbilities().mayBuild && !stack.canPlaceOnBlockInAdventureMode(info)) {
      return InteractionResult.PASS;
    }

    // run modifier hook
    for (ModifierEntry entry : tool.getModifierList()) {
      InteractionResult result = callback.apply(entry);
      if (result.consumesAction()) {
        if (player != null) {
          player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        }
        return result;
      }
    }
    return InteractionResult.PASS;
  }

  /** Runs the modifier hooks of held tools that go before the interaction of the block, the hooks after it run from {@link ModifiableItem#useOn(UseOnContext)} */
  private static InteractionResult toolInteractBeforeBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
    ItemStack stack = player.getItemInHand(hand);
    if (player.isSpectator() || stack.getCount() != 1 || !(stack.getItem() instanceof ModifiableItem) || player.getCooldowns().isOnCooldown(stack.getItem())) {
      return InteractionResult.PASS;
    }
    ToolStack tool = ToolStack.from(stack);
    if (!ModifiableItem.shouldInteract(player, tool, hand)) {
      return InteractionResult.PASS;
    }
    UseOnContext context = new UseOnContext(player, hand, hit);
    InteractionResult result = onBlockUse(context, tool, stack, entry -> entry.getHook(ModifierHooks.BLOCK_INTERACT).beforeBlockUse(tool, entry, context, InteractionSource.RIGHT_CLICK));
    // the client only tells the server about the interaction on success
    return result.consumesAction() ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
  }

  /** Implements modifier hooks for a chestplate right clicking a block with an empty hand */
  private static InteractionResult chestplateInteractWithBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
    if (!canUseChestplate(player, hand)) {
      return InteractionResult.PASS;
    }
    // from this point we are fully in charge of interaction logic (since we need to ensure order of the hooks)
    // if nothing consumes the action, vanilla repeats the interaction with the block, which has nothing to do
    ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
    ToolStack tool = ToolStack.from(chestplate);
    UseOnContext context = new UseOnContext(player, hand, hit);

    // first, before block use
    InteractionResult result = onBlockUse(context, tool, chestplate, entry -> entry.getHook(ModifierHooks.BLOCK_INTERACT).beforeBlockUse(tool, entry, context, InteractionSource.ARMOR));
    if (result.consumesAction()) {
      return result;
    }

    // next, block interaction. Sneaking skips it if there is an item in the other hand
    BlockPos pos = hit.getBlockPos();
    if (!player.isSecondaryUseActive() || player.getItemInHand(Util.getOpposite(hand)).isEmpty()) {
      // vanilla asks the block with the item first even if empty, as some blocks only handle that one
      BlockState state = level.getBlockState(pos);
      //? if <1.20.5 {
      /*result = state.use(level, player, hand, hit);
      *///?} else {
      ItemInteractionResult itemResult = state.useItemOn(player.getItemInHand(hand), level, player, hand, hit);
      if (itemResult == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
        result = state.useWithoutItem(level, player, hit);
      } else {
        result = /*? if >=1.21.2 {*//*itemResult*//*?} else {*/itemResult.result()/*?}*/;
      }
      //?}
      if (result.consumesAction()) {
        triggerItemUsed(player, pos);
        return result;
      }
    }

    // finally, after block use
    result = onBlockUse(context, tool, chestplate, entry -> entry.getHook(ModifierHooks.BLOCK_INTERACT).afterBlockUse(tool, entry, context, InteractionSource.ARMOR));
    if (result.consumesAction()) {
      triggerItemUsed(player, pos);
      return result;
    }

    // did not interact with the block? try direct interaction
    // needs to be run here as the interact empty hook does not fire when targeting blocks
    return onChestplateUse(player, chestplate, hand);
  }

  /** Triggers the advancement criteria for using an empty hand on a block */
  private static void triggerItemUsed(Player player, BlockPos pos) {
    if (player instanceof ServerPlayer serverPlayer) {
      CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, ItemStack.EMPTY);
    }
  }

  /** Implements {@link GeneralInteractionModifierHook#onToolUse(IToolStackView, ModifierEntry, Player, InteractionHand, InteractionSource)}, called differently on client and server */
  public static InteractionResult onChestplateUse(Player player, ItemStack chestplate, InteractionHand hand) {
    if (player.getCooldowns().isOnCooldown(chestplate.getItem())) {
      return InteractionResult.PASS;
    }

    // first, run the modifier hook
    ToolStack tool = ToolStack.from(chestplate);
    for (ModifierEntry entry : tool.getModifierList()) {
      InteractionResult result = entry.getHook(ModifierHooks.GENERAL_INTERACT).onToolUse(tool, entry, player, hand, InteractionSource.ARMOR);
      if (result.consumesAction()) {
        return result;
      }
    }
    return InteractionResult.PASS;
  }

  /**
   * Handles attacking with an item that has its own logic, or with the chestplate if the hand is empty
   * @return  True to skip the vanilla attack
   */
  public static boolean attackEntity(Player attacker, Entity target) {
    ItemStack held = attacker.getMainHandItem();
    if (!held.isEmpty()) {
      return held.getItem() instanceof EntityAttackItem item && item.onLeftClickEntity(held, attacker, target);
    }
    ItemStack chestplate = attacker.getItemBySlot(EquipmentSlot.CHEST);
    if (chestplate.is(TinkerTags.Items.UNARMED)) {
      ToolStack tool = ToolStack.from(chestplate);
      if (!tool.isBroken() && ToolAttackUtil.isAttackable(attacker, target)) {
        ToolAttackUtil.performAttack(tool, ToolAttackContext.attacker(attacker).target(target).slot(EquipmentSlot.CHEST, InteractionHand.MAIN_HAND).defaultCooldown().toolAttributes(tool).build());
        return true;
      }
    }
    return false;
  }

  /** Armor interaction data class */
  private record ArmorInteractData(ModifierId modifier, int startTime) {}
  /** Key for storing data related to armor interaction */
  private static final ComputableDataKey<Map<EquipmentSlot,ArmorInteractData>> INTERACT_KEY = TConstruct.createKey("armor_interact_data", () -> new EnumMap<>(EquipmentSlot.class));

  /**
   * Handles interaction from a helmet
   * @param player  Player instance
   * @return true if the player has a modifiable helmet
   */
  public static boolean startArmorInteract(Player player, EquipmentSlot slotType, TooltipKey modifierKey) {
    if (!player.isSpectator()) {
      ItemStack helmet = player.getItemBySlot(slotType);
      if (helmet.is(TinkerTags.Items.ARMOR)) {
        ToolStack tool = ToolStack.from(helmet);
        for (ModifierEntry entry : tool.getModifierList()) {
          if (entry.getHook(ModifierHooks.ARMOR_INTERACT).startInteract(tool, entry, player, slotType, modifierKey)) {
            // store data so we know when interaction started
            TinkerDataCapability.Holder data = TinkerDataCapability.getData(player);
            if (data != null) {
              data.computeIfAbsent(INTERACT_KEY).put(slotType, new ArmorInteractData(entry.getId(), player.tickCount));
            }
            break;
          }
        }
        return true;
      }
    }
    return false;
  }

  /**
   * Notifies modifiers the helmet keybind was released
   * @param player  Player instance
   * @return true if the player has a modifiable helmet
   */
  public static boolean stopArmorInteract(Player player, EquipmentSlot slotType) {
    if (!player.isSpectator()) {
      ItemStack helmet = player.getItemBySlot(slotType);
      if (helmet.is(TinkerTags.Items.ARMOR)) {
        ToolStack tool = ToolStack.from(helmet);
        // fetch interaction data if present
        int chargeTime = 0;
        ModifierEntry activeModifier = ModifierEntry.EMPTY;
        TinkerDataCapability.Holder data = TinkerDataCapability.getData(player);
        if (data != null) {
          Map<EquipmentSlot,ArmorInteractData> interactMap = data.get(INTERACT_KEY);
          if (interactMap != null) {
            ArmorInteractData interactData = interactMap.remove(slotType);
            if (interactData != null) {
              activeModifier = tool.getModifier(interactData.modifier);
              chargeTime = player.tickCount - interactData.startTime;
            }
          }
        }
        // run modifier hook for stop interact
        // TODO 1.21: consider only running hook on the active modifier
        for (ModifierEntry entry : tool.getModifierList()) {
          entry.getHook(ModifierHooks.ARMOR_INTERACT).stopInteract(tool, entry, player, slotType, chargeTime, activeModifier);
        }
        // cleanup drawtime on the tool
        GeneralInteractionModifierHook.finishUsing(tool);
        return true;
      }
    }
    return false;
  }

  /** Runs the left click interaction for left click */
  private static InteractionResult onLeftClickInteraction(IToolStackView tool, Player player, InteractionHand hand) {
    for (ModifierEntry entry : tool.getModifierList()) {
      InteractionResult result = entry.getHook(ModifierHooks.GENERAL_INTERACT).onToolUse(tool, entry, player, hand, InteractionSource.LEFT_CLICK);
      if (result.consumesAction()) {
        return result;
      }
    }
    return InteractionResult.PASS;
  }

  /** Runs the left click interaction for left click */
  public static InteractionResult onLeftClickInteraction(Player player, ItemStack held, InteractionHand hand) {
    if (player.getCooldowns().isOnCooldown(held.getItem())) {
      return InteractionResult.PASS;
    }
    return onLeftClickInteraction(ToolStack.from(held), player, hand);
  }

  /** Simple class to track the last tick */
  private static class LastTick {
    private long lastTick = 0;

    /**
     * Attempts to update the given player
     * @return  True if we are ready to interact again
     */
    private boolean update(Player player) {
      if (player.tickCount >= lastTick + 4) {
        lastTick = player.tickCount;
        return true;
      }
      return false;
    }
  }
  /** Key for the tick tracker instance */
  private static final ComputableDataKey<LastTick> LAST_TICK = TConstruct.createKey("last_tick", LastTick::new);

  /** Implements {@link slimeknights.tconstruct.library.modifiers.hook.interaction.BlockInteractionModifierHook} for weapons with left click */
  private static InteractionResult leftClickBlock(Player player, Level level, InteractionHand hand, BlockPos pos, Direction direction) {
    // must support interaction
    ItemStack stack = player.getItemInHand(hand);
    if (player.isSpectator() || !stack.is(TinkerTags.Items.INTERACTABLE_LEFT) || player.getCooldowns().isOnCooldown(stack.getItem())) {
      return InteractionResult.PASS;
    }
    // ensure we have not fired this tick
    TinkerDataCapability.Holder data = TinkerDataCapability.getData(player);
    if (data == null || !data.computeIfAbsent(LAST_TICK).update(player)) {
      return InteractionResult.PASS;
    }

    // build usage context
    UseOnContext context = new UseOnContext(player, hand, new BlockHitResult(Util.toHitVec(pos, direction), direction, pos, false));

    // run modifier hooks
    ToolStack tool = ToolStack.from(stack);
    List<ModifierEntry> modifiers = tool.getModifierList();
    for (ModifierEntry entry : modifiers) {
      InteractionResult result = entry.getHook(ModifierHooks.BLOCK_INTERACT).beforeBlockUse(tool, entry, context, InteractionSource.LEFT_CLICK);
      if (result.consumesAction()) {
        // always skip breaking the block, prevents breaking glows/fires
        return result;
      }
    }
    // TODO: don't think there is an equivalence to block interactions
    for (ModifierEntry entry : modifiers) {
      InteractionResult result = entry.getHook(ModifierHooks.BLOCK_INTERACT).afterBlockUse(tool, entry, context, InteractionSource.LEFT_CLICK);
      if (result.consumesAction()) {
        // always skip breaking the block, prevents breaking glows/fires
        return result;
      }
    }

    // fallback to default interaction
    InteractionResult result = onLeftClickInteraction(tool, player, hand);
    // don't skip breaking in survival as it does not actually prevent breaking the block, just causes really weird desyncs
    // this way we can still do blocky stuff but if you hold click it digs
    if (result.consumesAction() && !player.getAbilities().instabuild) {
      if (result == InteractionResult.SUCCESS) {
        player.swing(hand);
      }
      return InteractionResult.PASS;
    }
    return result.consumesAction() ? result : InteractionResult.PASS;
  }

  /** Checks if the shield block angle allows blocking this attack */
  public static boolean canBlock(LivingEntity holder, @Nullable Vec3 sourcePosition, IToolStackView tool) {
    // source position should never be null (checked by livingentity) but safety as its marked nullable
    if (sourcePosition == null) {
      return false;
    }
    // divide by 2 as the stat is 0 to 180 (more intutive) but logic is 0 to 90 (simplier to work with)
    // we could potentially do a quick exit here, but that would mean this method is not applicable for modifiers like reflection
    // that skip the vanilla check first
    float blockAngle = ConditionalStatModifierHook.getModifiedStat(tool, holder, ToolStats.BLOCK_ANGLE) / 2;

    // want the angle between the view vector and the
    Vec3 viewVector = holder.getViewVector(1.0f);
    Vec3 entityPosition = holder.position();
    Vec3 direction = new Vec3(entityPosition.x - sourcePosition.x, 0, entityPosition.z - sourcePosition.z);
    double length = viewVector.length() * direction.length();
    // prevent zero vector from messing with us
    if (length < 1.0E-4D) {
      return false;
    }
    // acos will return between 90 and 270, we want an absolute angle from 0 to 180
    // an attack exactly from the front may give a bit less than -1, which has no angle
    double angle = Math.abs(180 - Math.acos(Mth.clamp(direction.dot(viewVector) / length, -1, 1)) * Mth.RAD_TO_DEG);
    return blockAngle >= angle;
  }

  //? if >=1.21.5 {
  /*/^* Checks if a shield can block the attack, like the vanilla ones before they were a component ^/
  public static boolean canShieldBlockSource(LivingEntity entity, DamageSource source) {
    if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD) || source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow && arrow.getPierceLevel() > 0) {
      return false;
    }
    net.minecraft.world.phys.Vec3 position = source.getSourcePosition();
    if (position == null) {
      return false;
    }
    net.minecraft.world.phys.Vec3 view = entity.calculateViewVector(0, entity.getYHeadRot());
    net.minecraft.world.phys.Vec3 direction = position.vectorTo(entity.position());
    return new net.minecraft.world.phys.Vec3(direction.x, 0, direction.z).normalize().dot(view) < 0;
  }

  /^* Gets the sounds and cooldown of the shield in use, those of the vanilla shield for our tools ^/
  @Nullable
  public static net.minecraft.world.item.component.BlocksAttacks getBlocksAttacks(ItemStack stack) {
    return (stack.is(TinkerTags.Items.MODIFIABLE) ? net.minecraft.world.item.Items.SHIELD.getDefaultInstance() : stack).get(net.minecraft.core.component.DataComponents.BLOCKS_ATTACKS);
  }
  *///?}

  /** Checks if the item the entity is blocking with covers the angle of the attack. Always true for other shields, vanilla checked these. */
  public static boolean canShieldBlock(LivingEntity entity, DamageSource source) {
    ItemStack shield = entity.getUseItem();
    if (!shield.is(TinkerTags.Items.MODIFIABLE)) {
      return true;
    }
    ToolStack tool = ToolStack.from(shield);
    return !tool.isBroken() && canBlock(entity, source.getSourcePosition(), tool);
  }

  /**
   * Blocks an attack with the shield in use, damaging it
   * @param entity  Entity blocking
   * @param damage  Damage of the attack
   * @return  Damage blocked, may be just a part. Negative if the entity is not using one of our shields.
   */
  public static float blockWithShield(LivingEntity entity, float damage) {
    ItemStack shield = entity.getUseItem();
    if (!shield.is(TinkerTags.Items.MODIFIABLE)) {
      return -1;
    }
    // TODO: hook for conditioning block amount based on on damage type
    ToolStack tool = ToolStack.from(shield);
    float blocked = Math.min(damage, tool.getStats().get(ToolStats.BLOCK_AMOUNT));
    // vanilla only damages the shields of players
    if (entity instanceof Player player) {
      player.awardStat(Stats.ITEM_USED.get(tool.getItem()));
      if (blocked >= 3 && ToolDamageUtil.damageAnimated(tool, 1 + Mth.floor(blocked), entity, entity.getUsedItemHand())) {
        entity.stopUsingItem();
        entity.playSound(SoundEvents.SHIELD_BREAK/*? if >=1.21.5 {*//*.value()*//*?}*/, 0.8F, 0.8F + entity.level().random.nextFloat() * 0.4F);
      }
    }
    return blocked;
  }
}
