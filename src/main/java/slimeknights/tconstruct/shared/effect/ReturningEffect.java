package slimeknights.tconstruct.shared.effect;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
//? if >=1.21.5 {
/*import net.minecraft.core.BlockPos;
*///?}
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerEffect;
import slimeknights.tconstruct.library.events.teleport.ReturningTeleportEvent;
import slimeknights.tconstruct.library.tools.capability.PersistentDataCapability;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.utils.TeleportHelper;

public class ReturningEffect extends TinkerEffect {
  private static final ResourceLocation KEY = TConstruct.getResource("returning");
  public ReturningEffect() {
    super(MobEffectCategory.NEUTRAL, 0xa92dff, true);
  }

  //? if >=1.20.5 {
  @Override
  //?}
  public void onEffectAdded(LivingEntity entity, int amplifier) {
    // called only if the entity did not have the effect, so renewing it keeps the position
    if (!entity.level().isClientSide()) {
      CompoundTag pos = new CompoundTag();
      //? if >=1.21.5 {
      /*// int array of 3, same as the old NbtUtils.writeBlockPos
      pos.store("pos", BlockPos.CODEC, entity.blockPosition());*///?} else {
      pos.put("pos", NbtUtils.writeBlockPos(entity.blockPosition()));
      //?}
      pos.putString("dimension", entity.level().dimension().location().toString());
      PersistentDataCapability.getData(entity).put(KEY, pos);
    }
  }

  @Override
  public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
    return duration == 1;
  }

  //? if >=1.20.5 {
  @Override
  public boolean applyEffectTick(LivingEntity living, int amplifier) {
  //?} else {
  /*@Override
  public void applyEffectTick(LivingEntity living, int amplifier) {
  *///?}
    ModDataNBT data = PersistentDataCapability.getData(living);
    if (data.contains(KEY, Tag.TAG_COMPOUND)) {
      CompoundTag tag = data.getCompound(KEY);
      ResourceLocation dimension = ResourceLocation.tryParse(tag.getString("dimension"));
      // no teleporting if you switched dimensions
      // TODO: look into cross dimensional teleport, its doable with entity#teleportTo
      if (dimension != null && dimension.equals(living.level().dimension().location())) {
        //? if >=1.21.5 {
        /*tag.read("pos", BlockPos.CODEC).ifPresent(pos ->
          TeleportHelper.tryTeleport(new ReturningTeleportEvent(living, pos.getX(), pos.getY(), pos.getZ())));
        *///?} elif >=1.20.5 {
        NbtUtils.readBlockPos(tag, "pos").ifPresent(pos ->
          TeleportHelper.tryTeleport(new ReturningTeleportEvent(living, pos.getX(), pos.getY(), pos.getZ())));
        //?} else {
        /*if (tag.contains("pos", Tag.TAG_COMPOUND)) {
          net.minecraft.core.BlockPos pos = NbtUtils.readBlockPos(tag.getCompound("pos"));
          TeleportHelper.tryTeleport(new ReturningTeleportEvent(living, pos.getX(), pos.getY(), pos.getZ()));
        }
        *///?}
      }
    }
    //? if >=1.20.5 {
    return true;
    //?}
  }
}
