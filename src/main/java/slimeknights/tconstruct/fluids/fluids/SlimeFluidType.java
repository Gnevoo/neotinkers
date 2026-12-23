package slimeknights.tconstruct.fluids.fluids;

import net.minecraft.world.entity.LivingEntity;
import slimeknights.mantle.fluid.FluidAttributes;
import slimeknights.tconstruct.common.TinkerTags;

/** Fluid that slimes can breathe in */
public class SlimeFluidType extends FluidAttributes {
  public SlimeFluidType(Properties properties) {
    super(properties);
  }

  @Override
  public boolean canDrownIn(LivingEntity entity) {
    return super.canDrownIn(entity) && !entity.getType().is(TinkerTags.EntityTypes.SLIMES);
  }
}
