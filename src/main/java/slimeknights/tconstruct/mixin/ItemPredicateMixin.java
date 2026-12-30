package slimeknights.tconstruct.mixin;

//? if <1.20.5 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.json.predicate.tool.ToolItemPredicate;
import slimeknights.tconstruct.library.json.predicate.tool.ToolStackItemPredicate;

import javax.annotation.Nullable;

/^* Lets item predicates check our tools, which later versions allow without mixins ^/
@Mixin(ItemPredicate.class)
abstract class ItemPredicateMixin implements ToolItemPredicate {
  @Unique
  @Nullable
  private ToolStackItemPredicate tconstruct$tool;

  @Override
  @Nullable
  public ToolStackItemPredicate tconstruct$getTool() {
    return this.tconstruct$tool;
  }

  @Override
  public void tconstruct$setTool(@Nullable ToolStackItemPredicate predicate) {
    this.tconstruct$tool = predicate;
  }

  //? if >=1.20.2 {
  @ModifyExpressionValue(method = "<clinit>", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder;create(Ljava/util/function/Function;)Lcom/mojang/serialization/Codec;", remap = false))
  private static Codec<ItemPredicate> tconstruct$readTool(Codec<ItemPredicate> original) {
    return ToolItemPredicate.wrap(original);
  }
  //?} else {
  /^@ModifyReturnValue(method = "fromJson", at = @At("RETURN"))
  private static ItemPredicate tconstruct$readTool(ItemPredicate original, @Nullable com.google.gson.JsonElement json) {
    return ToolItemPredicate.read(original, json);
  }

  @ModifyReturnValue(method = "serializeToJson", at = @At("RETURN"))
  private com.google.gson.JsonElement tconstruct$writeTool(com.google.gson.JsonElement original) {
    return ToolItemPredicate.write(this.tconstruct$tool, original);
  }
  ^///?}

  @ModifyReturnValue(method = "matches", at = @At("RETURN"))
  private boolean tconstruct$matchTool(boolean original, ItemStack stack) {
    return original && (this.tconstruct$tool == null || this.tconstruct$tool.matches(stack));
  }
}
*///?}
