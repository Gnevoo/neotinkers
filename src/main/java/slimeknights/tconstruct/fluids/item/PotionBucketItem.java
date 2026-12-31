package slimeknights.tconstruct.fluids.item;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import slimeknights.tconstruct.library.utils.Util;

import java.util.Optional;
import java.util.function.Supplier;

/** Implements filling a bucket with an NBT fluid */
public class PotionBucketItem extends PotionItem {
  private final Supplier<? extends Fluid> supplier;
  public PotionBucketItem(Supplier<? extends Fluid> supplier, Properties builder) {
    super(builder);
    this.supplier = supplier;
  }

  public Fluid getFluid() {
    return supplier.get();
  }

  //? if >=1.20.5 {
  /*? if <1.21.9 {*/@Override/*?}*/
  public void verifyComponentsAfterLoad(ItemStack stack) {
    // potion buckets saved by 1.20.1 kept the potion in the item tag, which the world upgrade only converts for vanilla potions
    CustomData data = stack.get(DataComponents.CUSTOM_DATA);
    if (data != null && data/*? if >=1.21.9 {*//*.copyTag()*//*?}*/.contains("Potion") && !stack.has(DataComponents.POTION_CONTENTS)) {
      CompoundTag tag = data.copyTag();
      ResourceLocation id = ResourceLocation.tryParse(tag.getString("Potion"));
      tag.remove("Potion");
      if (id != null) {
        BuiltInRegistries.POTION.getHolder(id).ifPresent(potion -> stack.set(DataComponents.POTION_CONTENTS, new PotionContents(potion)));
      }
      if (tag.isEmpty()) {
        stack.remove(DataComponents.CUSTOM_DATA);
      } else {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      }
    }
  }
  //?}

  /** Gets the potion contents stored on the stack */
  private static PotionContents getContents(ItemStack stack) {
    PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
    return contents != null ? contents : PotionContents.EMPTY;
  }

  //? if <1.21.2 {
  @Override
  public String getDescriptionId(ItemStack stack) {
    //? if >=1.20.5 {
    String bucketKey = Potion.getName(getContents(stack).potion(), getDescriptionId() + ".effect.");
    //?} else {
    /*String bucketKey = getContents(stack).potion().map(Holder::value).orElse(Potions.EMPTY).getName(getDescriptionId() + ".effect.");
    *///?}
    if (Util.canTranslate(bucketKey)) {
      return bucketKey;
    }
    return super.getDescriptionId();
  }
  //?}

  @Override
  public Component getName(ItemStack stack) {
    Optional<Holder<Potion>> potion = getContents(stack).potion();
    //? if >=1.20.5 {
    String bucketKey = Potion.getName(potion, getDescriptionId() + ".effect.");
    //?} else {
    /*String bucketKey = potion.map(Holder::value).orElse(Potions.EMPTY).getName(getDescriptionId() + ".effect.");
    *///?}
    if (Util.canTranslate(bucketKey)) {
      return Component.translatable(bucketKey);
    }
    // default to filling with the contents
    //? if >=1.20.5 {
    return Component.translatable(getDescriptionId() + ".contents", Component.translatable(Potion.getName(potion, "item.minecraft.potion.effect.")));
    //?} else {
    /*return Component.translatable(getDescriptionId() + ".contents", Component.translatable(potion.map(Holder::value).orElse(Potions.EMPTY).getName("item.minecraft.potion.effect.")));
    *///?}
  }

  @Override
  public ItemStack getDefaultInstance() {
    return PotionContents.createItemStack(this, Potions.AWKWARD);
  }

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
    Player player = living instanceof Player p ? p : null;
    if (player instanceof ServerPlayer serverPlayer) {
      CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
    }

    // effects are 2x duration
    if (!level.isClientSide) {
      for (MobEffectInstance effect : getContents(stack).getAllEffects()) {
        MobEffect mobEffect = effect.getEffect().value();
        if (mobEffect.isInstantenous()) {
          mobEffect.applyInstantenousEffect(/*? if >=1.21.2 {*//*(net.minecraft.server.level.ServerLevel) living.level(), *//*?}*/player, player, living, effect.getAmplifier(), 2.5D);
        } else {
          MobEffectInstance newEffect = new MobEffectInstance(effect);
          newEffect.duration = newEffect.duration * 5 / 2;
          living.addEffect(newEffect);
        }
      }
    }

    if (player != null) {
      player.awardStat(Stats.ITEM_USED.get(this));
      if (!player.getAbilities().instabuild) {
        stack.shrink(1);
      }
    }

    if (player == null || !player.getAbilities().instabuild) {
      if (stack.isEmpty()) {
        return new ItemStack(Items.BUCKET);
      }
      if (player != null) {
        player.getInventory().add(new ItemStack(Items.BUCKET));
      }
    }
    living.gameEvent(GameEvent./*? if <1.19 {*//*DRINKING_FINISH*//*?} else {*/DRINK/*?}*/);
    return stack;
  }

  @Override
  public int getUseDuration(ItemStack pStack, LivingEntity living) {
    return 96; // 3x duration of potion bottles
  }
}
