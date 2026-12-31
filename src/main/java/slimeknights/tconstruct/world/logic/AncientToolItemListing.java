package slimeknights.tconstruct.world.logic;

//? if >=26.1 {
/*import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.config.Config;

/^*
 * Trades are data since 26.1: this function turns the placeholder of ours into a random ancient tool with its cost.
 * There are 16 copies of the trade so that the weight of the config still works, it enables as many of them.
 * An empty stack makes the trader pick another trade.
 * @param index  Number of this copy, from 1
 ^/
public record AncientToolItemListing(int index) implements LootItemFunction {
  public static final MapCodec<AncientToolItemListing> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
    ExtraCodecs.POSITIVE_INT.optionalFieldOf("index", 1).forGetter(AncientToolItemListing::index)
  ).apply(inst, AncientToolItemListing::new));

  /^? if >=26.4 {^/
  /^@Override
  public void validate(net.minecraft.world.level.storage.loot.ValidationContext context) {}
  ^//^?}^/

  @Override
  public MapCodec<AncientToolItemListing> codec() {
    return CODEC;
  }

  @Override
  public ItemStack apply(ItemStack stack, LootContext context) {
    if (index > Config.COMMON.wandererAncientToolWeight.get()) {
      return ItemStack.EMPTY;
    }
    // only one ancient tool per trader
    if (context./^? if >=26.3 {^//^getOptional^//^?} else {^/getOptionalParameter/^?}^/(LootContextParams.THIS_ENTITY) instanceof AbstractVillager villager) {
      for (MerchantOffer offer : villager.getOffers()) {
        if (offer.getResult().is(TinkerTags.Items.TRADER_TOOLS)) {
          return ItemStack.EMPTY;
        }
      }
    }
    AncientToolOffer offer = AncientToolOffer.select(context.getRandom());
    if (offer == null) {
      return ItemStack.EMPTY;
    }
    // the trade itself costs nothing
    offer.tool().set(DataComponents.ADDITIONAL_TRADE_COST, offer.cost());
    return offer.tool();
  }
}
*///?} else {
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if >=1.20.5 {
import net.minecraft.world.item.trading.ItemCost;
//?}
import net.minecraft.world.item.trading.MerchantOffer;

import javax.annotation.Nullable;

/**
 * Listing for wandering traders to randomly sell an ancient tool
 */
public enum AncientToolItemListing implements ItemListing {
  INSTANCE;

  @Nullable
  @Override
  public MerchantOffer getOffer(/*? if >=1.21.11 {*//*net.minecraft.server.level.ServerLevel level, *//*?}*/Entity trader, RandomSource random) {
    AncientToolOffer offer = AncientToolOffer.select(random);
    if (offer == null) {
      return null;
    }
    return new MerchantOffer(/*? if >=1.20.5 {*/new ItemCost(Items.EMERALD, offer.cost())/*?} else {*//*new ItemStack(Items.EMERALD, offer.cost())*//*?}*/, offer.tool(), 1, 15, 1);
  }
}
//?}
