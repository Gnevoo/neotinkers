package slimeknights.tconstruct.tools.modifiers.effect;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.common.TinkerEffect;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.utils.TinkerEffectCures;
import slimeknights.tconstruct.tools.TinkerModifiers;


/** Effect for rendering the charge up when you start using a helmet, nothing cures it as it only tracks the charge */
public class HelmetChargingEffect extends TinkerEffect implements TinkerEffectCures.UncurableEffect {
  /** Ticks the effect lasts after the helmet is fully charged */
  public static final int EXTRA_TIME = 20;

  public HelmetChargingEffect() {
    super(MobEffectCategory.NEUTRAL, -1, true);
  }

  @Override
  public boolean isHiddenInInventory() {
    return true;
  }

  /* Helpers */

  /** Starts using the helmet with the charge time rendering */
  public static int startUsingHelmet(IToolStackView tool, LivingEntity living, float speedFactor) {
    int time = GeneralInteractionModifierHook.startDrawing(tool, living, speedFactor);
    living.addEffect(new MobEffectInstance(/*? if >=1.20.5 {*/BuiltInRegistries.MOB_EFFECT.wrapAsHolder(TinkerModifiers.helmetCharging.get())/*?} else {*//*TinkerModifiers.helmetCharging.get()*//*?}*/, time + EXTRA_TIME, 0, true, false, true));
    return time;
  }
}
