package slimeknights.tconstruct.tools.client;

import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.tools.logic.InteractionHandler;
import slimeknights.tconstruct.tools.network.InteractWithAirPacket;

/**
 * Client side interaction hooks, called by a mixin of the client as clicking on air is not sent to the server
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ClientInteractionHandler {
  /**
   * Implements the client side of chestplate {@link slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook#onToolUse(IToolStackView, ModifierEntry, Player, InteractionHand, InteractionSource)}
   * @param player  Local player, who used an empty hand on air
   * @param hand    Empty hand
   * @return  True if a modifier handled the interaction, so the other hand must not be used
   */
  public static boolean chestplateToolUse(Player player, InteractionHand hand) {
    // figure out if we have a chestplate making us care
    ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
    if (player.isSpectator() || !chestplate.is(TinkerTags.Items.INTERACTABLE_ARMOR)) {
      return false;
    }
    // found an interaction, time to notify the server and run logic for the client
    TinkerNetwork.getInstance().sendToServer(InteractWithAirPacket.fromChestplate(hand));
    return finishInteraction(player, hand, InteractionHandler.onChestplateUse(player, chestplate, hand));
  }

  /** Implements the client side of left click interaction for {@link slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook#onToolUse(IToolStackView, ModifierEntry, Player, InteractionHand, InteractionSource)} */
  public static void leftClickAir(Player player) {
    ItemStack tool = player.getMainHandItem();
    if (!player.isSpectator() && tool.is(TinkerTags.Items.INTERACTABLE_LEFT)) {
      // found an interaction, time to notify the server and run logic for the client
      TinkerNetwork.getInstance().sendToServer(InteractWithAirPacket.LEFT_CLICK);
      finishInteraction(player, InteractionHand.MAIN_HAND, InteractionHandler.onLeftClickInteraction(player, tool, InteractionHand.MAIN_HAND));
    }
  }

  /** Animates the hand if the interaction did something. Returns true if so */
  private static boolean finishInteraction(Player player, InteractionHand hand, InteractionResult result) {
    if (!result.consumesAction()) {
      return false;
    }
    if (/*? if >=1.21.2 {*//*result instanceof InteractionResult.Success success && success.swingSource() != InteractionResult.SwingSource.NONE*//*?} else {*/result.shouldSwing()/*?}*/) {
      player.swing(hand);
    }
    Minecraft.getInstance().gameRenderer.itemInHandRenderer.itemUsed(hand);
    return true;
  }
}
