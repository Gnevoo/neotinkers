package slimeknights.tconstruct.mixin;

//? if <1.20.3 {
/*import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.utils.attachment.AttachmentType;
import slimeknights.tconstruct.library.utils.attachment.EntityAttachments;

import javax.annotation.Nullable;
import java.util.Map;

/^* Stores and saves the data of {@link EntityAttachments} ^/
@Mixin(Entity.class)
abstract class EntityAttachmentsMixin implements EntityAttachments.Holder {
  @Unique
  @Nullable
  private Map<AttachmentType<?>,Object> tconstruct$attachments;

  @Nullable
  @Override
  public Map<AttachmentType<?>,Object> tconstruct$getAttachments() {
    return this.tconstruct$attachments;
  }

  @Override
  public void tconstruct$setAttachments(@Nullable Map<AttachmentType<?>,Object> attachments) {
    this.tconstruct$attachments = attachments;
  }

  @Inject(method = "saveWithoutId", at = @At("RETURN"))
  private void tconstruct$saveAttachments(CompoundTag nbt, CallbackInfoReturnable<CompoundTag> info) {
    EntityAttachments.save((Entity) (Object) this, nbt);
  }

  // before the entity reads its own data, which may use this
  @Inject(method = "load", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V"))
  private void tconstruct$loadAttachments(CompoundTag nbt, CallbackInfo info) {
    EntityAttachments.load((Entity) (Object) this, nbt);
  }
}
*///?}
