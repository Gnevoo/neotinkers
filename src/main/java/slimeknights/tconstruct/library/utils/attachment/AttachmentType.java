package slimeknights.tconstruct.library.utils.attachment;

//? if <1.20.3 {
/*import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/^*
 * Data stored on an entity, for the versions where Fabric API does not have it.
 * @param id           Name in the saved data
 * @param initializer  Default value, if any
 * @param codec        Set if the data is saved with the entity
 * @param copyOnDeath  If true, players keep the data after dying
 ^/
public record AttachmentType<A>(ResourceLocation id, @Nullable Supplier<A> initializer, @Nullable Codec<A> codec, boolean copyOnDeath) {}
*///?}
