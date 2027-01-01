package slimeknights.tconstruct.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.utils.TinkerEffectCures;
import slimeknights.tconstruct.tools.TinkerTools;
import slimeknights.tconstruct.tools.data.material.MaterialIds;

import java.util.List;
import java.util.Set;

/** Tests of what happens to the player: damage and effects */
public class PlayerGameTests implements FabricGameTest {
  private static final BlockPos TARGET = new BlockPos(3, 2, 3);

  /** Hits the player, returning the health lost */
  private static float hit(ServerPlayer player, DamageSource source) {
    player.setHealth(player.getMaxHealth());
    slimeknights.tconstruct.library.tools.helper.ToolAttackUtil.setDamageCooldown(player, 0);
    player.hurt(source, 6);
    return player.getMaxHealth() - player.getHealth();
  }

  /** Our shields block the attacks from the front, and only those */
  @GameTest(template = EMPTY_STRUCTURE)
  public void shieldBlocksTheFront(GameTestHelper helper) {
    ItemStack shield = ToolBuildHandler.createSingleMaterial(TinkerTools.plateShield.get(), MaterialVariant.of(MaterialIds.iron, ""));
    ServerPlayer player = TestPlayers.create(helper, TARGET, shield);
    // new players cannot be hurt for some ticks
    for (int i = 0; i < 70; i++) {
      player.tick();
      player.doTick();
    }
    // the cow is to the east of the player
    Cow cow = helper.spawnWithNoFreeWill(EntityType.COW, TARGET.east());
    DamageSource source = cow.damageSources().mobAttack(cow);
    player.setYRot(-90);
    player.setYHeadRot(-90);
    float without = hit(player, source);

    player.gameMode.useItem(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
    boolean using = player.isUsingItem();
    for (int i = 0; i < 10; i++) {
      player.doTick();
    }
    boolean blocking = player.isBlocking();
    int damage = shield.getDamageValue();
    float front = hit(player, source);
    boolean damaged = player.getMainHandItem().getDamageValue() > damage;
    player.setYRot(90);
    player.setYHeadRot(90);
    float back = hit(player, source);
    TestPlayers.remove(player);

    helper.assertTrue(without > 0, "The attack does nothing without the shield");
    helper.assertTrue(using && blocking, "The shield does not block, using it: " + using);
    helper.assertTrue(front < without, "Lost " + front + " health with the shield and " + without + " without it");
    helper.assertTrue(damaged, "The shield took no damage");
    helper.assertTrue(back > front, "The shield blocks attacks from behind");
    helper.succeed();
  }

  /** What disables a shield adds the cooldown to ours, not to the vanilla one */
  @GameTest(template = EMPTY_STRUCTURE)
  public void disabledShieldHasCooldown(GameTestHelper helper) {
    ItemStack shield = ToolBuildHandler.createSingleMaterial(TinkerTools.plateShield.get(), MaterialVariant.of(MaterialIds.iron, ""));
    ServerPlayer player = TestPlayers.create(helper, TARGET, shield);
    player.gameMode.useItem(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
    for (int i = 0; i < 10; i++) {
      player.doTick();
    }
    boolean blocking = player.isBlocking();
    ModifierUtil.disableShield(player);
    ItemStack held = player.getMainHandItem();
    boolean cooldown = player.getCooldowns().isOnCooldown(held.getItem());
    boolean stillBlocking = player.isBlocking();
    TestPlayers.remove(player);

    helper.assertTrue(blocking, "The shield does not block");
    helper.assertTrue(cooldown, "The shield has no cooldown");
    helper.assertTrue(!stillBlocking, "The shield still blocks");
    helper.succeed();
  }

  /** The hook of our fishing rod stays in the world while the rod is held */
  @GameTest(template = EMPTY_STRUCTURE)
  public void fishingRodKeepsItsHook(GameTestHelper helper) {
    ItemStack rod = ToolBuildHandler.buildItemRandomMaterials(TinkerTools.fishingRod.get(), RandomSource.create(1));
    ServerPlayer player = TestPlayers.create(helper, TARGET, rod);
    player.gameMode.useItem(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
    FishingHook hook = player.fishing;
    if (hook != null) {
      hook.tick();
    }
    boolean kept = hook != null && hook == player.fishing && hook.isAlive();
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
    if (hook != null) {
      hook.tick();
    }
    boolean removed = hook != null && !hook.isAlive();
    TestPlayers.remove(player);

    helper.assertTrue(hook != null, "The rod casts nothing");
    helper.assertTrue(kept, "The hook disappears");
    helper.assertTrue(removed, "The hook stays without the rod");
    helper.succeed();
  }

  /** Our tools do on tripwires and bamboo what the game only lets its own shears and swords do */
  @GameTest(template = EMPTY_STRUCTURE)
  public void shearsAndSwordsWorkOnVanillaBlocks(GameTestHelper helper) {
    ItemStack kama = ToolBuildHandler.createSingleMaterial(TinkerTools.kama.get(), MaterialVariant.of(MaterialIds.iron, ""));
    ServerPlayer player = TestPlayers.create(helper, TARGET, kama);
    BlockPos pos = helper.absolutePos(TARGET);
    helper.setBlock(TARGET, Blocks.TRIPWIRE);
    BlockState wire = helper.getLevel().getBlockState(pos);
    Blocks.TRIPWIRE.playerWillDestroy(helper.getLevel(), pos, wire, player);
    wire = helper.getLevel().getBlockState(pos);
    boolean disarmed = wire.is(Blocks.TRIPWIRE) && wire.getValue(TripWireBlock.DISARMED);
    helper.setBlock(TARGET, Blocks.AIR);

    player.setItemInHand(InteractionHand.MAIN_HAND, ToolBuildHandler.createSingleMaterial(TinkerTools.sword.get(), MaterialVariant.of(MaterialIds.iron, "")));
    float bamboo = Blocks.BAMBOO.defaultBlockState().getDestroyProgress(player, helper.getLevel(), pos);
    float sapling = Blocks.BAMBOO_SAPLING.defaultBlockState().getDestroyProgress(player, helper.getLevel(), pos);
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
    float stick = Blocks.BAMBOO.defaultBlockState().getDestroyProgress(player, helper.getLevel(), pos);
    TestPlayers.remove(player);

    helper.assertTrue(disarmed, "The kama sets off the tripwire");
    helper.assertTrue(bamboo >= 1 && sapling >= 1, "The sword does not cut bamboo in one hit: " + bamboo + " and " + sapling);
    helper.assertTrue(stick < 1, "A stick cuts bamboo in one hit");
    helper.succeed();
  }

  /** The items that cure an effect are kept when the player leaves and comes back */
  @GameTest(template = EMPTY_STRUCTURE)
  public void effectCuresAreSaved(GameTestHelper helper) {
    MobEffectInstance custom = new MobEffectInstance(MobEffects.POISON, 1000);
    TinkerEffectCures.setCures(custom, List.of(Items.HONEY_BOTTLE));
    MobEffectInstance loaded = saveAndLoad(helper, custom);
    Set<?> cures = ((TinkerEffectCures.CurableEffectInstance) loaded).tconstruct$getCures();
    helper.assertTrue(Set.of(Items.HONEY_BOTTLE).equals(cures), "The cures were loaded as " + cures);
    MobEffectInstance normal = saveAndLoad(helper, new MobEffectInstance(MobEffects.POISON, 1000));
    helper.assertTrue(((TinkerEffectCures.CurableEffectInstance) normal).tconstruct$getCures() == null, "An effect without cures got some");

    ServerPlayer player = TestPlayers.create(helper, TARGET, ItemStack.EMPTY);
    player.addEffect(loaded);
    TinkerEffectCures.cure(player, Items.MILK_BUCKET);
    boolean afterMilk = player.hasEffect(MobEffects.POISON);
    TinkerEffectCures.cure(player, Items.HONEY_BOTTLE);
    boolean afterHoney = player.hasEffect(MobEffects.POISON);
    TestPlayers.remove(player);
    helper.assertTrue(afterMilk, "Milk cured an effect that only honey cures");
    helper.assertFalse(afterHoney, "Honey did not cure the effect");
    helper.succeed();
  }

  private static MobEffectInstance saveAndLoad(GameTestHelper helper, MobEffectInstance effect) {
    //? if >=1.21.5 {
    /*var ops = helper.getLevel().registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
    return MobEffectInstance.CODEC.parse(ops, MobEffectInstance.CODEC.encodeStart(ops, effect).getOrThrow()).getOrThrow();
    *///?} elif >=1.20.5 {
    return MobEffectInstance.load((CompoundTag) effect.save());
    //?} else {
    /*return MobEffectInstance.load(effect.save(new CompoundTag()));
    *///?}
  }
}
