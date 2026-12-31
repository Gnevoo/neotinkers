package slimeknights.tconstruct.mixin.client;

//? if <1.19.3 {
/*import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import slimeknights.tconstruct.compat.OldSprites;

// Gives the atlas the textures that we make
@Mixin(TextureAtlas.class)
abstract class TextureAtlasMixin {
  @ModifyVariable(method = "prepareToStitch", at = @At("HEAD"), argsOnly = true)
  private ResourceManager tconstruct$addSprites(ResourceManager manager) {
    return OldSprites.wrap(manager);
  }
}
*///?}
