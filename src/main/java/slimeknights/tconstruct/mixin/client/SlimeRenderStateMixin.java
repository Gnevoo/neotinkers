package slimeknights.tconstruct.mixin.client;

//? if >=1.21.4 {
/*import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import slimeknights.tconstruct.world.client.SlimeArmorLayer;

/^* Keeps the helmet of slimes for {@link SlimeArmorLayer} ^/
@Mixin(SlimeRenderState.class)
abstract class SlimeRenderStateMixin implements SlimeArmorLayer.HelmetHolder {
  @Unique
  private ItemStack tconstruct$helmet = ItemStack.EMPTY;

  @Override
  public ItemStack tconstruct$getHelmet() {
    return tconstruct$helmet;
  }

  @Override
  public void tconstruct$setHelmet(ItemStack helmet) {
    tconstruct$helmet = helmet;
  }
}
*///?}
