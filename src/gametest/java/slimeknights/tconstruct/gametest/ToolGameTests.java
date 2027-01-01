package slimeknights.tconstruct.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import slimeknights.tconstruct.common.TinkerEffect;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.tools.definition.ModifiableArmorMaterial;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.shared.TinkerCommons;
import slimeknights.tconstruct.shared.TinkerEffects;
import slimeknights.tconstruct.tools.TinkerTools;
import slimeknights.tconstruct.tools.data.ModifierIds;
import slimeknights.tconstruct.tools.data.material.MaterialIds;

import java.util.List;

/** Tests using tools the way a player does */
public class ToolGameTests implements FabricGameTest {
  private static final BlockPos TARGET = new BlockPos(3, 2, 3);

  private static ItemStack makeTool(IModifiable tool) {
    return ToolBuildHandler.createSingleMaterial(tool, MaterialVariant.of(MaterialIds.iron, ""));
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void pickaxeMinesStone(GameTestHelper helper) {
    ItemStack pickaxe = makeTool(TinkerTools.pickaxe.get());
    helper.assertTrue(pickaxe.isDamageableItem() && pickaxe.getMaxDamage() > 100, "The pickaxe has a durability of " + pickaxe.getMaxDamage());
    helper.assertTrue(pickaxe.getDestroySpeed(Blocks.STONE.defaultBlockState()) > 3, "The pickaxe mines at speed " + pickaxe.getDestroySpeed(Blocks.STONE.defaultBlockState()));
    helper.assertTrue(pickaxe.isCorrectToolForDrops(Blocks.IRON_ORE.defaultBlockState()), "The pickaxe cannot harvest iron");

    ServerPlayer player = TestPlayers.create(helper, TARGET, pickaxe);
    helper.setBlock(TARGET, Blocks.STONE);
    helper.assertTrue(player.gameMode.destroyBlock(helper.absolutePos(TARGET)), "The block was not destroyed");
    helper.assertBlockNotPresent(Blocks.STONE, TARGET);
    helper.assertItemEntityPresent(Items.COBBLESTONE, TARGET, 2);
    helper.assertTrue(player.getMainHandItem().getDamageValue() == 1, "The pickaxe has " + player.getMainHandItem().getDamageValue() + " damage");
    TestPlayers.remove(player);
    helper.succeed();
  }

  /** Loot tables only look at the enchantments stored in the item, while those of modifiers are never stored */
  @GameTest(template = EMPTY_STRUCTURE)
  public void silkyDropsTheBlock(GameTestHelper helper) {
    ItemStack pickaxe = makeTool(TinkerTools.pickaxe.get());
    ToolStack tool = ToolStack.from(pickaxe);
    tool.addModifier(ModifierIds.silky, 1);
    tool.updateStack(pickaxe);

    ServerPlayer player = TestPlayers.create(helper, TARGET, pickaxe);
    helper.setBlock(TARGET, Blocks.STONE);
    helper.assertTrue(player.gameMode.destroyBlock(helper.absolutePos(TARGET)), "The block was not destroyed");
    helper.assertItemEntityPresent(Items.STONE, TARGET, 2);
    TestPlayers.remove(player);
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void clearGlassCountsAsGlass(GameTestHelper helper) {
    TagKey<Item> glass = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "glass_blocks/colorless"));
    helper.assertTrue(new ItemStack(TinkerCommons.clearGlass).is(glass), "Clear glass does not work in recipes that need glass");
    helper.assertTrue(new ItemStack(Items.GLASS).is(glass), "Vanilla glass lost its tag");
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void brokenToolsStayAndRepair(GameTestHelper helper) {
    ItemStack pickaxe = makeTool(TinkerTools.pickaxe.get());
    ServerPlayer player = TestPlayers.create(helper, TARGET, pickaxe);
    // same call as vanilla uses to damage items, breaks normal items
    pickaxe.hurtAndBreak(100000, player, EquipmentSlot.MAINHAND);
    helper.assertTrue(player.getMainHandItem() == pickaxe && !pickaxe.isEmpty(), "The broken pickaxe is gone");
    helper.assertTrue(ToolDamageUtil.isBroken(pickaxe), "The pickaxe is not broken");
    helper.assertTrue(pickaxe.getDestroySpeed(Blocks.STONE.defaultBlockState()) <= 1, "The broken pickaxe still mines");

    ToolDamageUtil.repair(ToolStack.from(pickaxe), 50);
    helper.assertFalse(ToolDamageUtil.isBroken(pickaxe), "The pickaxe is still broken after the repair");
    helper.assertTrue(pickaxe.getDestroySpeed(Blocks.STONE.defaultBlockState()) > 3, "The repaired pickaxe does not mine");
    TestPlayers.remove(player);
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void swordDoesMoreDamage(GameTestHelper helper) {
    ItemStack sword = makeTool(TinkerTools.sword.get());
    ServerPlayer player = TestPlayers.create(helper, TARGET, sword);
    // applies the attributes of the held item and recovers the attack strength
    for (int i = 0; i < 40; i++) {
      player.doTick();
    }
    Cow cow = helper.spawnWithNoFreeWill(EntityType.COW, TARGET);
    player.attack(cow);
    float damage = cow.getMaxHealth() - cow.getHealth();
    helper.assertTrue(damage > 3, "The sword only did " + damage + " damage");
    helper.assertTrue(sword.getDamageValue() > 0, "The sword took no damage");
    TestPlayers.remove(player);
    helper.succeed();
  }

  /** Armor goes on by using it and by clicking the slot of the inventory, and comes off again */
  @GameTest(template = EMPTY_STRUCTURE)
  public void armorCanBeWorn(GameTestHelper helper) {
    ServerPlayer player = TestPlayers.create(helper, TARGET, ItemStack.EMPTY);
    for (ArmorItem.Type type : ModifiableArmorMaterial.ARMOR_TYPES) {
      EquipmentSlot slot = type.getSlot();
      for (IModifiable armor : List.of(TinkerTools.travelersGear.get(type), TinkerTools.plateArmor.get(type), TinkerTools.slimesuit.get(type))) {
        ItemStack stack = ToolBuildHandler.buildItemRandomMaterials(armor, RandomSource.create());
        helper.assertTrue(stack.isDamageableItem(), "No durability in " + stack);

        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.gameMode.useItem(player, helper.getLevel(), stack, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getItemBySlot(slot).getItem() == armor && player.getMainHandItem().isEmpty(), "Using " + stack + " did not put it on");

        // slots 5 to 8 are the armor from the head to the feet
        int index = 8 - slot.getIndex();
        player.inventoryMenu.clicked(index, 0, ClickType.PICKUP, player);
        helper.assertTrue(player.getItemBySlot(slot).isEmpty() && player.inventoryMenu.getCarried().getItem() == armor, "Cannot take off " + armor);
        player.inventoryMenu.clicked(index, 0, ClickType.PICKUP, player);
        helper.assertTrue(player.getItemBySlot(slot).getItem() == armor && player.inventoryMenu.getCarried().isEmpty(), "The slot does not take " + armor);
        player.setItemSlot(slot, ItemStack.EMPTY);
      }
    }
    TestPlayers.remove(player);
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void axeStripsAndScrapes(GameTestHelper helper) {
    ServerPlayer player = TestPlayers.create(helper, TARGET, makeTool(TinkerTools.handAxe.get()));
    helper.setBlock(TARGET, Blocks.OAK_LOG);
    helper.assertTrue(TestPlayers.useOn(helper, player, TARGET).consumesAction(), "The axe did nothing to the log");
    helper.assertBlockPresent(Blocks.STRIPPED_OAK_LOG, TARGET);
    helper.assertTrue(player.getMainHandItem().getDamageValue() > 0, "The axe took no damage");

    //? if >=1.17 {
    Block copper = Blocks.COPPER_BLOCK, exposed = Blocks.EXPOSED_COPPER, waxed = Blocks.WAXED_COPPER_BLOCK;
    //?} else {
    /*// only our platforms are of copper there
    var unaffected = slimeknights.tconstruct.compat.old.WeatheringCopper.WeatherState.UNAFFECTED;
    Block copper = slimeknights.tconstruct.shared.TinkerCommons.copperPlatform.get(unaffected);
    Block exposed = slimeknights.tconstruct.shared.TinkerCommons.copperPlatform.get(slimeknights.tconstruct.compat.old.WeatheringCopper.WeatherState.EXPOSED);
    Block waxed = slimeknights.tconstruct.shared.TinkerCommons.waxedCopperPlatform.get(unaffected);
    *///?}
    helper.setBlock(TARGET, exposed);
    TestPlayers.useOn(helper, player, TARGET);
    helper.assertBlockPresent(copper, TARGET);
    helper.setBlock(TARGET, waxed);
    TestPlayers.useOn(helper, player, TARGET);
    helper.assertBlockPresent(copper, TARGET);
    TestPlayers.remove(player);
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void mattockTillsDirt(GameTestHelper helper) {
    ServerPlayer player = TestPlayers.create(helper, TARGET, makeTool(TinkerTools.mattock.get()));
    helper.setBlock(TARGET, Blocks.DIRT);
    TestPlayers.useOn(helper, player, TARGET);
    helper.assertBlockPresent(Blocks.FARMLAND, TARGET);
    TestPlayers.remove(player);
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void eatingAppliesModifierEffect(GameTestHelper helper) {
    ItemStack tool = makeTool(TinkerTools.pickaxe.get());
    ServerPlayer player = TestPlayers.create(helper, TARGET, tool);
    ModifierEntry venom = new ModifierEntry(ModifierIds.venom, 1);
    venom.getHook(ModifierHooks.EDIBLE_EFFECT).onToolEaten(ToolStack.from(tool), venom, player, EquipmentSlot.MAINHAND, 1, 1, List.of());
    helper.assertTrue(TinkerEffect.getLevel(player, TinkerEffects.venom) == 1, "Eating a venom tool did not apply venom");
    TestPlayers.remove(player);
    helper.succeed();
  }

  //? if <1.20.5 {
  /*/^* Attributes that Minecraft does not have in this version, so our mixins apply them ^/
  @GameTest(template = EMPTY_STRUCTURE)
  public void rangesStepAndGravityApply(GameTestHelper helper) {
    BlockPos target = new BlockPos(1, 2, 1);
    ServerPlayer player = TestPlayers.create(helper, target, ItemStack.EMPTY);
    player.moveTo(helper.absoluteVec(net.minecraft.world.phys.Vec3.atCenterOf(target)).add(6.8, -player.getEyeHeight(), 0));
    float step = slimeknights.tconstruct.shared.TinkerAttributes.stepHeight(player);
    double reach = slimeknights.tconstruct.tools.client.RayTracer.getBlockReachDistance(player);

    // too far without the attribute
    helper.setBlock(target, net.minecraft.world.level.block.Blocks.SLIME_BLOCK);
    mine(helper, player, target);
    helper.assertTrue(helper.getBlockState(target).is(net.minecraft.world.level.block.Blocks.SLIME_BLOCK), "Mined without range");

    addBonus(player, slimeknights.tconstruct.shared.TinkerAttributes.STEP_HEIGHT, 1);
    addBonus(player, slimeknights.tconstruct.shared.TinkerAttributes.BLOCK_INTERACTION_RANGE, 2);
    helper.assertTrue(Math.abs(slimeknights.tconstruct.shared.TinkerAttributes.stepHeight(player) - step - 1) < 0.001, "Step height is " + slimeknights.tconstruct.shared.TinkerAttributes.stepHeight(player));
    helper.assertTrue(Math.abs(slimeknights.tconstruct.tools.client.RayTracer.getBlockReachDistance(player) - reach - 2) < 0.001, "Wrong reach");
    mine(helper, player, target);
    helper.assertTrue(helper.getBlockState(target).isAir(), "Could not mine within the range");

    // without gravity nothing pulls the player down
    addBonus(player, slimeknights.tconstruct.shared.TinkerAttributes.GRAVITY, -0.08);
    player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
    player.travel(net.minecraft.world.phys.Vec3.ZERO);
    double fall = player.getDeltaMovement().y;
    TestPlayers.remove(player);
    helper.assertTrue(Math.abs(fall) < 0.001, "Fell without gravity: " + fall);
    helper.succeed();
  }

  private static void mine(GameTestHelper helper, ServerPlayer player, BlockPos target) {
    player.gameMode.handleBlockBreakAction(helper.absolutePos(target), net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, net.minecraft.core.Direction.EAST, helper.getLevel().getMaxBuildHeight()/^? if >=1.19 {^/, 0/^?}^/);
  }

  private static void addBonus(ServerPlayer player, slimeknights.mantle.registration.RegistryEntry<net.minecraft.world.entity.ai.attributes.Attribute, net.minecraft.world.entity.ai.attributes.Attribute> attribute, double amount) {
    player.getAttribute(attribute.get()).addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier("test", amount, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
  }
  *///?}
}
