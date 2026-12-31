package slimeknights.tconstruct.library.utils;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Sounds of a block, which are data that needs the level since Minecraft 26.4 */
public final class BlockSounds {
  private BlockSounds() {}

  //? if >=26.4 {
  /*private static final SoundEvent SILENT = SoundEvent.createVariableRangeEvent(net.minecraft.resources.ResourceLocation.withDefaultNamespace("intentionally_empty"));

  private static SoundEvent get(java.util.Optional<net.minecraft.core.Holder<SoundEvent>> sound) {
    return sound.map(net.minecraft.core.Holder::value).orElse(SILENT);
  }

  public static SoundEvent getPlace(Level level, BlockState state) {
    return get(state.getSounds(level).placeSound());
  }

  public static SoundEvent getBreak(Level level, BlockState state) {
    return get(state.getSounds(level).breakSound());
  }

  public static SoundEvent getHit(Level level, BlockState state) {
    return get(state.getSounds(level).hitSound());
  }

  public static SoundEvent getStep(Level level, BlockState state) {
    return get(state.getSounds(level).stepSound());
  }

  public static float getVolume(Level level, BlockState state) {
    return state.getSounds(level).volume();
  }

  public static float getPitch(Level level, BlockState state) {
    return state.getSounds(level).pitch();
  }
  *///?} else {
  public static SoundEvent getPlace(Level level, BlockState state) {
    return state.getSoundType().getPlaceSound();
  }

  public static SoundEvent getBreak(Level level, BlockState state) {
    return state.getSoundType().getBreakSound();
  }

  public static SoundEvent getHit(Level level, BlockState state) {
    return state.getSoundType().getHitSound();
  }

  public static SoundEvent getStep(Level level, BlockState state) {
    return state.getSoundType().getStepSound();
  }

  public static float getVolume(Level level, BlockState state) {
    return state.getSoundType().getVolume();
  }

  public static float getPitch(Level level, BlockState state) {
    return state.getSoundType().getPitch();
  }
  //?}
}
