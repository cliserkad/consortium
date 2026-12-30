# A street can be mortgaged while its colour group has houses

`GameState.degradeProperty` mortgages any unimproved property the current player owns. It does not check the rest of the colour group, so with Mediterranean Avenue at 0 and Baltic Avenue at 1 house, mortgaging Mediterranean succeeds. Standard rules require selling every house in the group first.

Building already has the reverse check: `improveProperty` refuses a house while `GameState.isGroupMortgaged` is true (spec N in [mortgage](../mortgage.md)).

## Effect

A player keeps houses earning full rent on one street while collecting the mortgage value of another in the same group.

## To Close

1. Agree a specification with the user (for example: P owns Mediterranean at 0 and Baltic at 1, P $500 | mortgage Mediterranean → P $500, Mediterranean at 0) and add it to [mortgage](../mortgage.md)
2. Add the case to `MortgageTest`; it fails before the change
3. In `degradeProperty`, refuse to mortgage a street while any street in its colour group has `improvementAmt > 0`
4. Run `mvn verify`; every case passes
