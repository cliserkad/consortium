# Auctions open above the official starting price

`Auction` sets `bid = (int) (cost × GameConfig.startingBidFactor) − GameConfig.minimumBid`, and `GameState.holdAuction` asks for at least `bid + minimumBid`, so the opening bid is `(int) (cost × 0.33)`: $19 for Mediterranean Avenue ($60), $132 for Boardwalk ($400). Every later bid must beat the last by `minimumBid` ($10). The official rules set no floor: "Bidding may start at any price." Both values are top-level `GameConfig` fields, not part of `HouseRules` (see [house rules](../house-rules.md)).

## Effect

A player cannot open an auction low, and a player holding less than the opening bid is dropped from the auction before it starts, which the official rules allow to bid.

## To Close

1. Agree a specification with the user: the official opening bid and increment (for example $1 each), whether `minimumBid` and `startingBidFactor` move into `HouseRules` with those defaults, and what an existing top-level value in `game-config.json` does
2. Add cases driving an auction through `GameState.nextTurn()`; they fail before the change
3. Move the fields and set their defaults; `Auction` and `holdAuction` read them from `config.houseRules`
4. Run `mvn verify`; every case passes
