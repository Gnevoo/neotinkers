package slimeknights.tconstruct.world;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.SkullBlock;
import slimeknights.tconstruct.common.config.Config;
import slimeknights.tconstruct.world.logic.AncientToolItemListing;

//? if >=1.21.5 {
/*import java.util.ArrayList;
*///?}
import java.util.Collections;

public class WorldEvents {
  /* Heads */

  /** Gets the multiplier for how visible an entity is when it wears the head of the mob looking at it */
  public static double getVisibilityMultiplier(LivingEntity living, @Nullable Entity lookingEntity) {
    if (lookingEntity != null && living.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof BlockItem item && TinkerWorld.headItems.contains(item)
        && item.getBlock() instanceof SkullBlock skull && skull.getType() instanceof TinkerHeadType type && type.getType() == lookingEntity.getType()) {
      return 0.5;
    }
    return 1;
  }

  /** Drops the head of an entity killed by a charged creeper */
  public static void dropHead(LivingEntity dying, DamageSource source) {
    if (source.getEntity() instanceof Creeper creeper && /*? if >=1.21.9 {*//*creeper.isPowered() && !creeper.droppedSkulls*//*?} else {*/creeper.canDropMobsSkull()/*?}*/) {
      TinkerHeadType headType = TinkerHeadType.fromEntityType(dying.getType());
      if (headType != null && Config.COMMON.headDrops.get(headType).get()) {
        /*? if >=1.21.9 {*//*creeper.droppedSkulls = true;*//*?} else {*/creeper.increaseDroppedSkulls();/*?}*/
        dying.spawnAtLocation(TinkerWorld.heads.get(headType));
      }
    }
  }


  /* Trades, they are data since 26.1 */
  //? if <26.1 {

  /** Level of the rare trades of the wandering trader */
  private static final int RARE_TRADES = 2;

  /** Registers all listeners */
//? if >=1.21.5 {
/*public static void init() {
  // the builder replaces the old int level argument; level 2 was the vanilla special sells pool
  TradeOfferHelper.registerWanderingTraderOffers(builder -> {
    List<VillagerTrades.ItemListing> trades = new ArrayList<>();
    addWanderingTrades(trades);
    builder.addOffersToPool(TradeOfferHelper.WanderingTraderOffersBuilder.SELL_SPECIAL_ITEMS_POOL, trades);
  });
}
*///?} else {
  public static void init() {
    TradeOfferHelper.registerWanderingTraderOffers(RARE_TRADES, WorldEvents::addWanderingTrades);
  }
  //?}

  private static void addWanderingTrades(List<VillagerTrades.ItemListing> trades) {
    // add ancient tools to the wandering trader table
    int weight = Config.COMMON.wandererAncientToolWeight.get();
    if (weight > 0) {
      trades.addAll(Collections.nCopies(weight, AncientToolItemListing.INSTANCE));
    }
  }
  //?}
}
