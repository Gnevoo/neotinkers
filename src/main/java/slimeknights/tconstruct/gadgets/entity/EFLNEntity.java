package slimeknights.tconstruct.gadgets.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import slimeknights.tconstruct.gadgets.TinkerGadgets;

/** @deprecated use {@link slimeknights.tconstruct.tools.entity.ThrownShuriken} */
@Deprecated
public class EFLNEntity extends ThrowableItemProjectile {
  public EFLNEntity(EntityType<? extends EFLNEntity> type, Level level) {
    super(type, level);
  }

  public EFLNEntity(Level level, LivingEntity thrower) {
    super(TinkerGadgets.eflnEntity.get(), thrower, level/*? if >=1.21.2 {*//*, net.minecraft.world.item.ItemStack.EMPTY*//*?}*/);
    //? if >=1.21.2
    /*setItem(new net.minecraft.world.item.ItemStack(getDefaultItem()));*/
  }

  public EFLNEntity(Level worldIn, double x, double y, double z) {
    super(TinkerGadgets.eflnEntity.get(), x, y, z, worldIn/*? if >=1.21.2 {*//*, net.minecraft.world.item.ItemStack.EMPTY*//*?}*/);
    //? if >=1.21.2
    /*setItem(new net.minecraft.world.item.ItemStack(getDefaultItem()));*/
  }

  @Override
  protected Item getDefaultItem() {
    return TinkerGadgets.efln.get();
  }

  @Override
  protected void onHit(HitResult result) {
    Level level = /*? if <1.20 {*//*getCommandSenderWorld()*//*?} else {*/level()/*?}*/;
    if (!level.isClientSide) {
      new EFLNExplosion(level, position(), 4f, this, 8f, null, 1, false, BlockInteraction.DESTROY).handleServer();
      this.discard();
    }
  }
}
