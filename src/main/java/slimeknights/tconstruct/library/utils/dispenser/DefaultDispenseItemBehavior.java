//? if >=26.4 {
/*package slimeknights.tconstruct.library.utils.dispenser;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import slimeknights.tconstruct.TConstruct;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/^*
 * Behavior of an item in the dispenser, with the methods from before Minecraft 26.4.
 * The game now reads behaviors from data packs, so all of our items use the same one, {@code tconstruct:item}, which runs the behavior registered here for the item.
 ^/
public abstract class DefaultDispenseItemBehavior {
  private static final Map<Item,DefaultDispenseItemBehavior> BEHAVIORS = new IdentityHashMap<>();
  private static final ResourceKey<List<DispenseBehavior>> KEY = ResourceKey.create(Registries.DISPENSE_BEHAVIOR, TConstruct.getResource("item"));

  /^* Registers the behavior used from data packs, called during mod setup ^/
  public static void init() {
    Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, TConstruct.getResource("item"), RegisteredBehavior.CODEC);
  }

  /^* Sets the behavior of the item ^/
  public static void register(ItemLike item, DefaultDispenseItemBehavior behavior) {
    BEHAVIORS.put(item.asItem(), behavior);
    setBehavior(item, KEY);
  }

  /^* Makes the item use a behavior from a data pack ^/
  public static void setBehavior(ItemLike item, ResourceKey<List<DispenseBehavior>> key) {
    DefaultItemComponentEvents.MODIFY.register(context -> context.modify(item.asItem(), (builder, registries, modified) ->
      builder.set(DataComponents.DISPENSE_BEHAVIOR, registries.getOrThrow(key))));
  }

  /^* Dispenses the item, returns what is left of the stack ^/
  protected abstract ItemStack execute(BlockSource source, ItemStack stack);

  /^* If the last item was dispensed ^/
  protected boolean isSuccess() {
    return true;
  }

  /^* Plays the sound of dispensing the item ^/
  protected void playSound(BlockSource source) {
    source.level().playSound(null, source.pos(), net.minecraft.sounds.SoundEvents.DISPENSER_DISPENSE, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
  }

  /^* Plays the sound of launching a projectile ^/
  protected static void playLaunchSound(BlockSource source) {
    source.level().playSound(null, source.pos(), net.minecraft.sounds.SoundEvents.DISPENSER_LAUNCH, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.2F);
  }

  /^* Runs the behavior registered for the item ^/
  private static class RegisteredBehavior implements DispenseBehavior {
    private static final RegisteredBehavior INSTANCE = new RegisteredBehavior();
    private static final MapCodec<RegisteredBehavior> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public DispenseResult execute(BlockSource source, ItemStack stack) {
      DefaultDispenseItemBehavior behavior = BEHAVIORS.get(stack.getItem());
      if (behavior == null) {
        return DispenseResult.failure();
      }
      ItemStack result = behavior.execute(source, stack);
      if (!behavior.isSuccess()) {
        return DispenseResult.failure();
      }
      behavior.playSound(source);
      return DispenseResult.success(result);
    }

    @Override
    public void playSuccessSound(BlockSource source) {
      // played by the behavior of the item
    }

    @Override
    public MapCodec<RegisteredBehavior> codec() {
      return CODEC;
    }
  }
}
*///?}
