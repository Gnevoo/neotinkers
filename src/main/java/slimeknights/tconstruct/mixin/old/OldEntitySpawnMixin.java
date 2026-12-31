package slimeknights.tconstruct.mixin.old;

//? if <1.17 {
/*import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.Registry;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.TConstruct;

// The client only knew the entities of the game
@Mixin(ClientPacketListener.class)
public abstract class OldEntitySpawnMixin {
  @Shadow
  private ClientLevel level;

  @Inject(method = "handleAddEntity", cancellable = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
    target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V"))
  private void tconstruct$spawn(ClientboundAddEntityPacket packet, CallbackInfo ci) {
    if (TConstruct.MOD_ID.equals(Registry.ENTITY_TYPE.getKey(packet.getType()).getNamespace())) {
      Entity entity = packet.getType().create(this.level);
      if (entity != null) {
        entity.recreateFromPacket(packet);
        this.level.putNonPlayerEntity(packet.getId(), entity);
      }
      ci.cancel();
    }
  }
}
*///?}
