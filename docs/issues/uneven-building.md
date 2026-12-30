# Houses can be built unevenly across a colour group

`GameState.improveProperty` builds a house on any street whose colour group the current player owns, unmortgaged, below `MAX_IMPROVEMENT`. It does not compare the street with the rest of its group, so with Mediterranean Avenue at 1 and Baltic Avenue at 0, building on Mediterranean succeeds and leaves it at 2. `degradeProperty` has the same gap when selling. The official rules require building, and selling, evenly: no street may hold more than one house more than any other street in its group.

## Effect

A player concentrates houses on the street with the highest rent in a group instead of spreading them.

## To Close

1. Agree a specification with the user (for example: P owns Mediterranean at 1 and Baltic at 0, P $500 | build Mediterranean → P $500, Mediterranean at 1), including the selling direction, and whether lenient building becomes a field of `HouseRules` (see [house rules](../house-rules.md))
2. Add the cases to `MortgageTest` or a new suite; they fail before the change
3. In `improveProperty` and `degradeProperty`, refuse a change that leaves any two streets in the group more than one house apart
4. Run `mvn verify`; every case passes
