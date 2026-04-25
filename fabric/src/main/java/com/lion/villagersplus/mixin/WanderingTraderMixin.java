package com.lion.villagersplus.mixin;

// TODO (26.1.2 port): WanderingTrader.fillRecipes(...) no longer exists.
// Wandering-trader trades are now built via WanderingTrader.updateTrades(ServerLevel),
// which calls AbstractVillager.addOffersFromTradeSet(...) for the BUYING / UNCOMMON /
// COMMON TradeSets. The "5" trade-count constant is gone; the count is data-driven
// via TradeSet JSON (`number_of_trades`).
//
// To honour the "trade_offers_wandering_trader" config in 26.1.2 we should either
// ship a TradeSet override datapack or @ModifyVariable on
// AbstractVillager.addOffersFromTradeSet's `numberOfOffers` local while the entity
// is a WanderingTrader.
//
// Mixin disabled for now because its target method no longer exists.
public class WanderingTraderMixin {
}
