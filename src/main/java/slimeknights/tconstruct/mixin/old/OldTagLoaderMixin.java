package slimeknights.tconstruct.mixin.old;

//? if <1.17 {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.Tag;
import net.minecraft.tags.TagCollection;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.compat.old.OldBlockTags;
import java.util.Map;

// Adds the tags of the tools
@Mixin(net.minecraft.tags.TagLoader.class)
public abstract class OldTagLoaderMixin {
  @Shadow
  @Final
  private String directory;

  @Inject(method = "load", at = @At("HEAD"))
  private void tconstruct$addTools(Map<ResourceLocation,Tag.Builder> tags, CallbackInfoReturnable<TagCollection<?>> cir) {
    if ("tags/blocks".equals(this.directory)) {
      OldBlockTags.collect((tag, block) -> tags.computeIfAbsent(tag, name -> Tag.Builder.tag()).addElement(block, "tconstruct"));
    }
  }
}
*///?}
