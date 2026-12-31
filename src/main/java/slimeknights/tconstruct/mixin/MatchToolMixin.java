package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.item.action.ToolActions;
import slimeknights.tconstruct.common.TinkerTags;

import java.util.Optional;

/** Lets our tools that act as shears get the drops of the loot tables that ask for shears, such as those of vanilla leaves */
@Mixin(MatchTool.class)
abstract class MatchToolMixin {
  //? if >=1.20.2 {
  @Shadow @Final private Optional<ItemPredicate> predicate;
  //?} else {
  /*@Shadow @Final ItemPredicate predicate;
  *///?}

  @ModifyReturnValue(method = "test(Lnet/minecraft/world/level/storage/loot/LootContext;)Z", at = @At("RETURN"))
  private boolean tconstruct$matchShears(boolean original, LootContext context) {
    if (original/*? if >=1.20.2 {*/ || predicate.isEmpty()/*?}*/) {
      return original;
    }
    ItemStack tool = /*? if >=26.1 {*//*slimeknights.tconstruct.library.utils.ItemCompat.getTool(context)*//*?} else {*/context.getParamOrNull(LootContextParams.TOOL)/*?}*/;
    return tool != null && tool.is(TinkerTags.Items.MODIFIABLE)
      && ToolActions.SHEARS_DIG.canPerform(tool)
      && predicate/*? if >=1.20.2 {*/.get()/*?}*/./*? if >=1.20.5 {*/test/*?} else {*//*matches*//*?}*/(new ItemStack(Items.SHEARS));
  }
}
