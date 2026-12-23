package slimeknights.tconstruct.tools.modifiers.effect;

import net.minecraft.world.effect.MobEffectCategory;
import slimeknights.tconstruct.common.TinkerEffect;
import slimeknights.tconstruct.library.utils.TinkerEffectCures;

/**
 * Effect that nothing cures, not even milk
 * TODO 1.21: move to {@link slimeknights.tconstruct.shared.effect}
 */
public class NoMilkEffect extends TinkerEffect implements TinkerEffectCures.UncurableEffect {
  public NoMilkEffect(MobEffectCategory typeIn, int color, boolean show) {
    super(typeIn, color, show);
  }
}
