package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.item.action.ToolActions;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.tools.item.DurableToolItem;

import java.util.Optional;

/** Lets loot tables see what our tools can do: act as shears, such as for vanilla leaves, and have enchantments from modifiers, such as silk touch */
@Mixin(MatchTool.class)
abstract class MatchToolMixin {
  //? if >=1.20.2 {
  @Shadow @Final private Optional<ItemPredicate> predicate;
  //?} else {
  /*@Shadow @Final ItemPredicate predicate;
  *///?}

  @ModifyReturnValue(method = "test(Lnet/minecraft/world/level/storage/loot/LootContext;)Z", at = @At("RETURN"))
  private boolean tconstruct$matchModifiers(boolean original, LootContext context) {
    if (original/*? if >=1.20.2 {*/ || predicate.isEmpty()/*?}*/) {
      return original;
    }
    ItemStack tool = /*? if >=26.1 {*//*slimeknights.tconstruct.library.utils.ItemCompat.getTool(context)*//*?} else {*/context.getParamOrNull(LootContextParams.TOOL)/*?}*/;
    if (tool == null || !tool.is(TinkerTags.Items.MODIFIABLE)) {
      return false;
    }
    if (ToolActions.SHEARS_DIG.canPerform(tool) && tconstruct$matches(new ItemStack(Items.SHEARS))) {
      return true;
    }
    if (tool.getItem() instanceof DurableToolItem item) {
      ItemEnchantments enchantments = item.getAllEnchantments(tool);
      if (!enchantments.isEmpty() && !enchantments.equals(tool.getEnchantments())) {
        ItemStack enchanted = tool.copy();
        enchanted.set(DataComponents.ENCHANTMENTS, enchantments);
        return tconstruct$matches(enchanted);
      }
    }
    return false;
  }

  @Unique
  private boolean tconstruct$matches(ItemStack stack) {
    return predicate/*? if >=1.20.2 {*/.get()/*?}*/./*? if >=1.20.5 {*/test/*?} else {*//*matches*//*?}*/(stack);
  }
}
