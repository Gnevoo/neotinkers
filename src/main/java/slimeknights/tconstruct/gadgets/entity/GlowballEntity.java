package slimeknights.tconstruct.gadgets.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import slimeknights.tconstruct.gadgets.TinkerGadgets;
import slimeknights.tconstruct.shared.TinkerCommons;

/** @deprecated use {@link slimeknights.tconstruct.tools.entity.ThrownShuriken} */
@Deprecated
public class GlowballEntity extends ThrowableItemProjectile {
  public GlowballEntity(EntityType<? extends GlowballEntity> p_i50159_1_, Level p_i50159_2_) {
    super(p_i50159_1_, p_i50159_2_);
  }

  public GlowballEntity(Level worldIn, LivingEntity throwerIn) {
    super(TinkerGadgets.glowBallEntity.get(), throwerIn, worldIn/*? if >=1.21.2 {*//*, net.minecraft.world.item.ItemStack.EMPTY*//*?}*/);
    //? if >=1.21.2
    /*setItem(new net.minecraft.world.item.ItemStack(getDefaultItem()));*/
  }

  public GlowballEntity(Level worldIn, double x, double y, double z) {
    super(TinkerGadgets.glowBallEntity.get(), x, y, z, worldIn/*? if >=1.21.2 {*//*, net.minecraft.world.item.ItemStack.EMPTY*//*?}*/);
    //? if >=1.21.2
    /*setItem(new net.minecraft.world.item.ItemStack(getDefaultItem()));*/
  }

  @Override
  protected Item getDefaultItem() {
    return TinkerGadgets.glowBall.get();
  }

  @SuppressWarnings("ConstantConditions")  // getType() enforces the class type
  @Override
  protected void onHit(HitResult result) {
    Level level = /*? if <1.20 {*//*getCommandSenderWorld()*//*?} else {*/level()/*?}*/;
    if (!level.isClientSide) {
      BlockPos position = null;
      Direction direction = Direction.DOWN;

      if (result.getType() == HitResult.Type.ENTITY) {
        position = ((EntityHitResult) result).getEntity().blockPosition();
      }

      if (result.getType() == HitResult.Type.BLOCK) {
        BlockHitResult blockHit = (BlockHitResult) result;
        position = blockHit.getBlockPos().relative(blockHit.getDirection());
        direction = blockHit.getDirection().getOpposite();
      }

      if (position != null) {
        TinkerCommons.glowBlock.get().addGlow(level, position, direction);
      }
    }

    if (!level.isClientSide) {
      level.broadcastEntityEvent(this, (byte) 3);
      this.discard();
    }
  }
}
