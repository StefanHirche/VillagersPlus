package com.lion.villagersplus.mixin;

// TODO (26.1.2 port): Villager.fillRecipes(...) no longer exists.
// In modern MC, villager trades are populated via Villager.updateTrades(ServerLevel),
// which delegates to AbstractVillager.addOffersFromTradeSet(...). The number of trades
// per level is now controlled by data-driven TradeSet JSON
// (`tradeSet.calculateNumberOfTrades(lootContext)`), not by an inline `2` constant.
//
// To re-enable the "trade_offers_per_level" config knob in 26.1.2 we either:
//   (a) ship per-profession TradeSet datapack overrides under
//       data/minecraft/trade_set/villager/<profession>.json with adjusted
//       number_of_trades, or
//   (b) inject into AbstractVillager.addOffersFromTradeSet to override
//       numberOfOffers using @ModifyVariable.
//
// For the initial port the original @ModifyConstant mixin is removed because
// its target method no longer exists in the obfuscated class.
public abstract class VillagerEntityMixin {
}
