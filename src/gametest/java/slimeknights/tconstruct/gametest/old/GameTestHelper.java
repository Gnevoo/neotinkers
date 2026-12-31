package slimeknights.tconstruct.gametest.old;

//? if <1.17 {
/*import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class GameTestHelper {
  private final ServerLevel level;
  private final BlockPos origin;
  private boolean succeeded;
  private Runnable succeedCondition;
  private Throwable lastFailure;

  public GameTestHelper(ServerLevel level, BlockPos origin) {
    this.level = level;
    this.origin = origin;
  }

  public ServerLevel getLevel() {
    return this.level;
  }

  public BlockPos absolutePos(BlockPos pos) {
    return this.origin.offset(pos);
  }

  public void setBlock(BlockPos pos, Block block) {
    this.setBlock(pos, block.defaultBlockState());
  }

  public void setBlock(BlockPos pos, BlockState state) {
    this.level.setBlock(this.absolutePos(pos), state, 3);
  }

  public BlockState getBlockState(BlockPos pos) {
    return this.level.getBlockState(this.absolutePos(pos));
  }

  public BlockEntity getBlockEntity(BlockPos pos) {
    return this.level.getBlockEntity(this.absolutePos(pos));
  }

  public <E extends Entity> E spawn(EntityType<E> type, BlockPos pos) {
    E entity = type.create(this.level);
    if (entity == null) {
      throw new IllegalStateException("Could not create entity of type " + type);
    }
    BlockPos abs = this.absolutePos(pos);
    entity.moveTo(abs.getX() + 0.5, abs.getY() + 0.5, abs.getZ() + 0.5, 0.0F, 0.0F);
    this.level.addFreshEntity(entity);
    return entity;
  }

  public <E extends Mob> E spawnWithNoFreeWill(EntityType<E> type, int x, int y, int z) {
    E mob = this.spawn(type, new BlockPos(x, y, z));
    mob.setSilent(true);
    return mob;
  }

  public <E extends Mob> E spawnWithNoFreeWill(EntityType<E> type, BlockPos pos) {
    return this.spawnWithNoFreeWill(type, pos.getX(), pos.getY(), pos.getZ());
  }

  public ItemEntity spawnItem(Item item, float x, float y, float z) {
    ItemEntity entity = new ItemEntity(
      this.level,
      this.origin.getX() + x,
      this.origin.getY() + y,
      this.origin.getZ() + z,
      new ItemStack(item)
    );
    entity.setDeltaMovement(Vec3.ZERO);
    this.level.addFreshEntity(entity);
    return entity;
  }

  public Vec3 absoluteVec(Vec3 pos) {
    return pos.add(this.origin.getX(), this.origin.getY(), this.origin.getZ());
  }

  public void useBlock(BlockPos pos) {
    BlockPos target = this.absolutePos(pos);
    BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(target), Direction.NORTH, target, true);
    // the way the tests of the game do it, with somebody that is not in the world
    Player player = new Player(this.level, target, 0, new GameProfile(UUID.randomUUID(), "test-mock-player")) {
      @Override
      public boolean isSpectator() {
        return false;
      }

      @Override
      public boolean isCreative() {
        return true;
      }
    };
    this.level.getBlockState(target).use(this.level, player, InteractionHand.MAIN_HAND, hit);
  }

  public void assertBlockPresent(Block block, BlockPos pos) {
    BlockState state = this.getBlockState(pos);
    if (!state.is(block)) {
      this.fail("Expected " + block + " but there is " + state);
    }
  }

  public void assertBlockNotPresent(Block block, BlockPos pos) {
    if (this.getBlockState(pos).is(block)) {
      this.fail("There is still " + block);
    }
  }

  public <T extends Comparable<T>> void assertBlockProperty(BlockPos pos, Property<T> property, T value) {
    BlockState state = this.getBlockState(pos);
    if (!state.hasProperty(property) || !state.getValue(property).equals(value)) {
      this.fail("Expected " + property.getName() + " to be " + value + " in " + state);
    }
  }

  public void assertItemEntityPresent(Item item, BlockPos pos, double range) {
    for (ItemEntity entity : this.level.getEntitiesOfClass(ItemEntity.class, new AABB(this.absolutePos(pos)).inflate(range))) {
      if (entity.getItem().getItem() == item) {
        return;
      }
    }
    this.fail("There is no " + item);
  }

  public void fail(String message) {
    throw new AssertionError(message);
  }

  public void succeed() {
    this.succeeded = true;
    this.succeedCondition = null;
  }

  public void succeedWhen(Runnable condition) {
    this.succeedCondition = condition;
  }

  boolean isSucceeded() {
    return this.succeeded;
  }

  boolean hasSucceedCondition() {
    return this.succeedCondition != null;
  }

  void tickCondition() {
    if (this.succeedCondition == null) {
      return;
    }
    try {
      this.succeedCondition.run();
      this.succeeded = true;
      this.succeedCondition = null;
      this.lastFailure = null;
    } catch (Throwable t) {
      this.lastFailure = t;
    }
  }

  Throwable getLastFailure() {
    return this.lastFailure;
  }
}
*///?}
