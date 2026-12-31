package slimeknights.tconstruct.tools.item;

import slimeknights.mantle.item.TooltipItem;

/** Explosion immune tooltip item, see {@link slimeknights.tconstruct.mixin.ItemStackMixin} */
public class DragonScaleItem extends TooltipItem {
  public DragonScaleItem(Properties properties) {
    super(properties);
  }

  //? if <1.20.5 {
  /*@Override
  public boolean canBeHurtBy(net.minecraft.world.damagesource.DamageSource source) {
    return super.canBeHurtBy(source) && !source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION);
  }
  *///?}
}
