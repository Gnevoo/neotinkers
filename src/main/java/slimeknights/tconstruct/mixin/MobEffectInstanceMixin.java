package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.utils.TinkerEffectCures;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

/** Stores and saves the custom cures of a {@link MobEffectInstance}, see {@link TinkerEffectCures}. */
@Mixin(MobEffectInstance.class)
public abstract class MobEffectInstanceMixin implements TinkerEffectCures.CurableEffectInstance {
  private static final String CURES_KEY = "tconstruct:cures";

  @Unique
  @Nullable
  private Set<Item> tconstruct$cures;

  @Override
  @Nullable
  public Set<Item> tconstruct$getCures() {
    return this.tconstruct$cures;
  }

  @Override
  public void tconstruct$setCures(@Nullable Set<Item> cures) {
    this.tconstruct$cures = cures == null ? null : Set.copyOf(cures);
  }

  /** Copies the cures from the instance whose details are taken, like the copy constructor and the hidden effect takeover */
  @Inject(method = "setDetailsFrom", at = @At("RETURN"))
  private void tconstruct$copyCures(MobEffectInstance other, CallbackInfo ci) {
    this.tconstruct$cures = ((TinkerEffectCures.CurableEffectInstance) other).tconstruct$getCures();
  }

  /** Takes the cures from the other instance when the details are replaced by it */
  @Inject(method = "update", at = @At("RETURN"))
  private void tconstruct$takeCures(MobEffectInstance other, CallbackInfoReturnable<Boolean> cir) {
    if (cir.getReturnValue()) {
      this.tconstruct$cures = ((TinkerEffectCures.CurableEffectInstance) other).tconstruct$getCures();
    }
  }

  //? if >=1.21.5 {
  /*@com.llamalad7.mixinextras.injector.ModifyExpressionValue(method = "<clinit>", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder;create(Ljava/util/function/Function;)Lcom/mojang/serialization/Codec;", remap = false))
  private static com.mojang.serialization.Codec<MobEffectInstance> tconstruct$saveCures(com.mojang.serialization.Codec<MobEffectInstance> original) {
    return TinkerEffectCures.withCures(original, CURES_KEY);
  }
  *///?} else {
  @ModifyReturnValue(method = "save", at = @At("RETURN"))
  private /*? if >=1.20.5 {*/Tag/*?} else {*//*CompoundTag*//*?}*/ tconstruct$saveCures(/*? if >=1.20.5 {*/Tag/*?} else {*//*CompoundTag*//*?}*/ original) {
    if (this.tconstruct$cures != null && (Tag) original instanceof CompoundTag tag) {
      ListTag list = new ListTag();
      for (Item item : this.tconstruct$cures) {
        list.add(StringTag.valueOf(BuiltInRegistries.ITEM.getKey(item).toString()));
      }
      tag.put(CURES_KEY, list);
    }
    return original;
  }

  @ModifyReturnValue(method = "load", at = @At("RETURN"))
  private static MobEffectInstance tconstruct$loadCures(@Nullable MobEffectInstance original, CompoundTag nbt) {
    if (original != null && nbt.contains(CURES_KEY, Tag.TAG_LIST)) {
      ListTag list = nbt.getList(CURES_KEY, Tag.TAG_STRING);
      Set<Item> cures = new HashSet<>();
      for (int i = 0; i < list.size(); i++) {
        ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
        if (id != null && BuiltInRegistries.ITEM.containsKey(id)) {
          cures.add(BuiltInRegistries.ITEM.get(id));
        }
      }
      ((TinkerEffectCures.CurableEffectInstance) original).tconstruct$setCures(cures);
    }
    return original;
  }
  //?}
}
