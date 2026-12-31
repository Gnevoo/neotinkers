package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;

// Methods that the entities have since 1.17. EntityMixin keeps how frozen they are
public interface OldEntity {
  private Entity self() {
    return (Entity) this;
  }

  default float getYRot() {
    return self().yRot;
  }

  default void setYRot(float rotation) {
    self().yRot = rotation;
  }

  default float getXRot() {
    return self().xRot;
  }

  default void setXRot(float rotation) {
    self().xRot = rotation;
  }

  default boolean isRemoved() {
    return self().removed;
  }

  default void discard() {
    self().remove();
  }

  // OldEntityMixin keeps it
  default int getTicksFrozen() {
    return 0;
  }

  default void setTicksFrozen(int ticks) {}

  default int getTicksRequiredToFreeze() {
    return 140;
  }

  default boolean isFullyFrozen() {
    return getTicksFrozen() >= getTicksRequiredToFreeze();
  }

  default boolean canFreeze() {
    return !(this instanceof net.minecraft.world.entity.animal.SnowGolem || this instanceof net.minecraft.world.entity.animal.PolarBear
      || this instanceof net.minecraft.world.entity.monster.Stray || this instanceof net.minecraft.world.entity.boss.wither.WitherBoss);
  }

  // Item for the creative players that pick the entity, empty for the one of the game
  default ItemStack getPickResult() {
    return ItemStack.EMPTY;
  }

  // Places in the client an entity that the server sent
  default void recreateFromPacket(ClientboundAddEntityPacket packet) {
    Entity self = self();
    self.setPacketCoordinates(packet.getX(), packet.getY(), packet.getZ());
    self.absMoveTo(packet.getX(), packet.getY(), packet.getZ(), packet.getyRot() * 360 / 256f, packet.getxRot() * 360 / 256f);
    self.setId(packet.getId());
    self.setUUID(packet.getUUID());
    if (self instanceof Projectile projectile) {
      Entity owner = self.level.getEntity(packet.getData());
      if (owner != null) {
        projectile.setOwner(owner);
        if (projectile instanceof FishingHook hook && owner instanceof Player player) {
          player.fishing = hook;
        }
      }
    }
  }

  default void gameEvent(GameEvent event) {}

  default void gameEvent(GameEvent event, Entity entity) {}
}
*///?}
