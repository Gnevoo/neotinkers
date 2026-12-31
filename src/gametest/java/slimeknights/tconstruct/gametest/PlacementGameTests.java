package slimeknights.tconstruct.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.network.InventorySlotSyncPacket;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.gadgets.TinkerGadgets;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.block.FaucetBlock;
import slimeknights.tconstruct.smeltery.block.component.SearedTankBlock;
import slimeknights.tconstruct.tables.TinkerTables;

import java.util.ArrayList;
import java.util.List;

/** Places blocks by hand, as a survival player does */
public class PlacementGameTests implements FabricGameTest {
  private static final BlockPos GROUND = new BlockPos(3, 1, 3);

  /** Places every block we have on top of grass, and checks that the item is used and block entities are created */
  @GameTest(template = EMPTY_STRUCTURE)
  public void allBlocksCanBePlaced(GameTestHelper helper) {
    ServerPlayer player = TestPlayers.create(helper, GROUND, ItemStack.EMPTY);
    BlockPos pos = helper.absolutePos(GROUND.above());
    List<String> errors = new ArrayList<>();
    int placed = 0;
    for (Item item : BuiltInRegistries.ITEM) {
      if (!(item instanceof BlockItem) || !BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(TConstruct.MOD_ID)) {
        continue;
      }
      // clear both halves of tall blocks before the next one
      helper.setBlock(GROUND.above(2), Blocks.AIR);
      helper.setBlock(GROUND.above(), Blocks.AIR);
      helper.setBlock(GROUND, Blocks.GRASS_BLOCK);
      ItemStack stack = new ItemStack(item, 2);
      player.setItemInHand(InteractionHand.MAIN_HAND, stack);
      if (!TestPlayers.useOn(helper, player, GROUND).consumesAction()) {
        // plants and hanging blocks need another support, but the item must not be lost
        if (stack.getCount() != 2) {
          errors.add(item + " was used without being placed");
        }
        continue;
      }
      placed++;
      BlockState state = helper.getLevel().getBlockState(pos);
      Block block = state.getBlock();
      if (!BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(TConstruct.MOD_ID)) {
        errors.add(item + " placed " + state);
      } else if (stack.getCount() != 1) {
        errors.add(item + " left " + stack.getCount() + " items");
      } else if (block instanceof EntityBlock entityBlock && entityBlock.newBlockEntity(pos, state) != null && helper.getLevel().getBlockEntity(pos) == null) {
        errors.add(item + " has no block entity");
      }
    }
    TestPlayers.remove(player);
    errors.forEach(error -> TConstruct.LOG.error("Placement test: {}", error));
    TConstruct.LOG.info("Placement test: placed {} blocks", placed);
    helper.assertTrue(placed > 250, "Only " + placed + " blocks could be placed");
    helper.assertTrue(errors.isEmpty(), "" + errors.size() + " errors, first: " + (errors.isEmpty() ? "" : errors.get(0)));
    helper.succeed();
  }

  /** Breaking a block must drop the items it stores */
  @GameTest(template = EMPTY_STRUCTURE)
  public void brokenBlocksDropTheirItems(GameTestHelper helper) {
    BlockPos pos = helper.absolutePos(GROUND);
    for (Block block : List.of(TinkerSmeltery.searedFluidCannon.get(), TinkerSmeltery.scorchedFluidCannon.get(), TinkerSmeltery.scorchedProxyTank.get(), TinkerSmeltery.searedTable.get(), TinkerSmeltery.searedBasin.get(), TinkerTables.craftingStation.get(), TinkerTables.partBuilder.get())) {
      helper.setBlock(GROUND, block);
      BlockEntity be = helper.getLevel().getBlockEntity(pos);
      Container items = be instanceof InventorySlotSyncPacket.Target target ? target.getSyncedContainer() : (Container)be;
      items.setItem(0, new ItemStack(Items.DIAMOND));
      helper.assertFalse(items.getItem(0).isEmpty(), "The item was not stored in " + block);
      helper.getLevel().destroyBlock(pos, false);
      // the level of 1.16.5 also returns the entities removed in this tick
      List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3), entity -> entity.isAlive() && entity.getItem().is(Items.DIAMOND));
      helper.assertTrue(drops.size() == 1, "Dropped " + drops.size() + " items from " + block);
      drops.forEach(ItemEntity::discard);
    }
    helper.succeed();
  }

  /** Dispensers empty our buckets, place our tanks and throw our projectiles, instead of dropping the item */
  @GameTest(template = EMPTY_STRUCTURE)
  public void dispensersUseOurItems(GameTestHelper helper) {
    BlockPos bucket = GROUND.north(2);
    BlockPos tank = GROUND;
    BlockPos ball = GROUND.south(2);
    dispense(helper, bucket, new ItemStack(TinkerFluids.moltenIron.asItem()));
    dispense(helper, tank, new ItemStack(TinkerSmeltery.searedTank.get(SearedTankBlock.TankType.FUEL_TANK)));
    dispense(helper, ball, new ItemStack(TinkerGadgets.glowBall));
    helper.succeedWhen(() -> {
      helper.assertTrue(getDispensed(helper, ball).isEmpty(), "The projectile is still in the dispenser");
      helper.assertTrue(getDispensed(helper, tank).isEmpty(), "The tank is still in the dispenser");
      helper.assertTrue(getDispensed(helper, bucket).is(Items.BUCKET), "The dispenser has " + getDispensed(helper, bucket) + " instead of an empty bucket");
      BlockState fluid = helper.getLevel().getBlockState(helper.absolutePos(bucket.above()));
      helper.assertTrue(fluid.getFluidState().getType() == TinkerFluids.moltenIron.get(), "The bucket placed " + fluid);
      BlockState placed = helper.getLevel().getBlockState(helper.absolutePos(tank.above()));
      helper.assertTrue(placed.getBlock() instanceof SearedTankBlock, "The tank placed " + placed);
      List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(GROUND)).inflate(4));
      helper.assertTrue(drops.isEmpty(), "Dropped " + drops);
    });
  }

  /** Puts a dispenser looking up with the item, and power below */
  private static void dispense(GameTestHelper helper, BlockPos pos, ItemStack stack) {
    helper.setBlock(pos, Blocks.DISPENSER.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
    ((Container) helper.getLevel().getBlockEntity(helper.absolutePos(pos))).setItem(0, stack);
    helper.setBlock(pos.below(), Blocks.REDSTONE_BLOCK);
  }

  private static ItemStack getDispensed(GameTestHelper helper, BlockPos pos) {
    return ((Container) helper.getLevel().getBlockEntity(helper.absolutePos(pos))).getItem(0);
  }

  /** Controllers look at the player, and faucets away from the block they are placed on */
  @GameTest(template = EMPTY_STRUCTURE)
  public void blocksFaceThePlayer(GameTestHelper helper) {
    ServerPlayer player = TestPlayers.create(helper, GROUND, new ItemStack(TinkerSmeltery.smelteryController));
    helper.setBlock(GROUND, Blocks.STONE);
    // looking to the south
    player.setYRot(0);
    TestPlayers.useOn(helper, player, GROUND);
    helper.assertBlockProperty(GROUND.above(), BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);

    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(TinkerSmeltery.searedFaucet));
    TestPlayers.useOn(helper, player, GROUND, Direction.EAST);
    helper.assertBlockProperty(GROUND.east(), FaucetBlock.FACING, Direction.EAST);
    TestPlayers.remove(player);
    helper.succeed();
  }
}
