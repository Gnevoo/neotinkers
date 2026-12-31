package slimeknights.tconstruct.tools.item;

import slimeknights.mantle.item.TooltipItem;

/** Explosion immune tooltip item, see {@link slimeknights.tconstruct.mixin.ItemStackMixin} */
public class DragonScaleItem extends TooltipItem {
  public DragonScaleItem(Properties properties) {
    super(properties);
  }

  //? if <1.19.4 {
  /*@Override
  public boolean canBeHurtBy(net.minecraft.world.damagesource.DamageSource source) {
    return super.canBeHurtBy(source) && !slimeknights.mantle.compat.damage.DamageTypeManager.is(source, slimeknights.mantle.compat.damage.DamageTypeTags.IS_EXPLOSION);
  }
  *///?} elif <1.20.5 {
  /*@Override
  public boolean canBeHurtBy(net.minecraft.world.damagesource.DamageSource source) {
    return super.canBeHurtBy(source) && !source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION);
  }
  *///?}
}
