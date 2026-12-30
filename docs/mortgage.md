# Mortgage

Owners of any purchasable property (street, railroad, utility) mortgage it for cash and later lift the mortgage for its mortgage value plus 10% interest. Both directions arrive as an `ImprovePropertyAction`: `isPositive=false` mortgages or sells a house, `isPositive=true` lifts a mortgage or builds a house.

<entrypoint> ::= [GameState.java](../src/main/java/xyz/cliserkad/consortium/GameState.java) `endOfTurnLoop`, `ImprovePropertyAction` branch → `improveProperty` / `degradeProperty`

## Rules

- Railroads, utilities and streets can all be mortgaged by their owner
- Mortgage value ::= `Purchasable.mortgageValue()` ::= `cost / IMPROVEMENT_REFUND_DIVISOR` (2)
- Lifting a mortgage costs `Purchasable.liftMortgageCost()` ::= mortgage value + ceil(mortgage value / `MORTGAGE_INTEREST_DIVISOR` (10))
    - No colour group ownership needed; the player needs at least the full cost in cash
- A mortgaged property charges no rent; a mortgaged railroad still counts toward its owner's railroad rent
- Railroads and utilities never hold houses
- A street cannot be built on while any property in its colour group is mortgaged (`GameState.isGroupMortgaged`)
- A street cannot be mortgaged while any street in its colour group holds houses (`GameState.isGroupImproved`), unless the house rule `mortgageWithHousesInGroup` is on (see [house rules](house-rules.md)); its own houses are sold first, one per action
- State lives in `BoardElement.improvementAmt`: −1 ::= mortgaged, 0 ::= unimproved, 1–5 ::= houses

| Property | Mortgage value | Lift cost |
|---|---|---|
| Railroad | $100 | $110 |
| Utility | $50 | $55 |
| Mediterranean / Baltic Avenue | $30 | $33 |
| Park Place | $175 | $193 |

```mermaid
flowchart TD
    A["ImprovePropertyAction"] --> B{"Purchasable?"}
    B -- no --> X1["message: can never be improved"]
    B -- yes --> C{"owned by current player?"}
    C -- no --> X2["message: You do not own"]
    C -- yes --> D{"isPositive?"}
    D -- "true: improveProperty" --> E{"mortgaged?"}
    E -- yes --> F{"money ≥ liftMortgageCost?"}
    F -- yes --> F1["pay liftMortgageCost, set to 0"]
    F -- no --> X3["message: cannot lift the mortgage"]
    E -- no --> G{"street, group owned, no mortgage in group, below 5 houses, money ≥ costPerHouse?"}
    G -- yes --> G1["pay costPerHouse, +1 house"]
    G -- no --> X4["message: cannot improve"]
    D -- "false: degradeProperty" --> H{"street with houses?"}
    H -- yes --> H1["refund costPerHouse / 2, −1 house"]
    H -- no --> I{"unimproved?"}
    I -- yes --> J{"group holds houses, mortgageWithHousesInGroup off?"}
    J -- yes --> X6["message: sell every house in the colour group"]
    J -- no --> I1["receive mortgageValue, set to −1"]
    I -- no --> X5["message: cannot degrade"]
```

## Specifications

Players: P (current player, acts), Q (opponent). "mortgage" ::= `ImprovePropertyAction(position, false)`; "lift" / "build" ::= `ImprovePropertyAction(position, true)`. State: `improvementAmt`.

Each case plays one turn for P through `GameState.nextTurn()` with fixed dice (see [testing](testing.md)): (4,6) from GO to JAIL (just visiting) for the property actions, (2,3) for the rent cases K and L. Cases live in [MortgageTest.java](../src/test/java/xyz/cliserkad/consortium/MortgageTest.java), named by method.

A. Mortgage a railroad
  * P owns Reading Railroad at 0, P $500 | mortgage → P $600, Reading at −1
  * 1. `mortgageRailroad`
B. Mortgage a utility
  * P owns Electric Company at 0, P $500 | mortgage → P $550, Electric Company at −1
  * 2. `mortgageUtility`
C. Lift a railroad mortgage
  * P owns Reading Railroad at −1, P $500 | lift → P $390, Reading at 0
  * 3. `liftRailroad`
D. Lift a utility mortgage
  * P owns Electric Company at −1, P $500 | lift → P $445, Electric Company at 0
  * 4. `liftUtility`
E. Lift a street mortgage without owning the colour group
  * P owns Mediterranean Avenue at −1, Q owns Baltic Avenue, P $500 | lift → P $467, Mediterranean at 0
  * 5. `liftStreetWithoutGroup`
F. Interest rounds up
  * P owns Park Place at −1, P $500 | lift → P $307, Park Place at 0
  * 6. `interestRoundsUp`
G. Lifting requires funds
  * G1. P owns Reading Railroad at −1, P $109 | lift → P $109, Reading at −1
  * G2. P owns Reading Railroad at −1, P $110 | lift → P $0, Reading at 0
  * 7. `liftWithoutFunds` (G1)
  * 8. `liftWithExactFunds` (G2)
H. Railroads and utilities hold no houses
  * P owns Reading Railroad at 0, P $500 | build → P $500, Reading at 0
  * P owns Electric Company at 0, P $500 | build → P $500, Electric Company at 0
  * 9. `railroadHoldsNoHouses`
  * 10. `utilityHoldsNoHouses`
I. No double mortgage
  * P owns Reading Railroad at −1, P $500 | mortgage → P $500, Reading at −1
  * 11. `noDoubleMortgage`
J. Only the owner mortgages
  * Q owns Reading Railroad at 0, P $500, Q $500 | P mortgages Reading → P $500, Q $500, Reading at 0
  * Reading Railroad unowned at 0, P $500 | P mortgages Reading → P $500, Reading at 0, unowned
  * 12. `opponentRailroadNotMortgaged`
  * 13. `unownedRailroadNotMortgaged`
K. A mortgaged railroad counts toward railroad rent
  * Q owns Reading Railroad at 0 and Pennsylvania Railroad at −1, P $500, Q $500 | P ends a move on Reading → P $450, Q $550
  * 14. `mortgagedRailroadCountsTowardRent`
L. A mortgaged railroad charges no rent
  * Q owns Reading Railroad at 0 and Pennsylvania Railroad at −1, P $500, Q $500 | P ends a move on Pennsylvania → P $500, Q $500
  * 15. `mortgagedRailroadChargesNoRent`
M. Building and selling houses on streets
  * M1. P owns Mediterranean and Baltic at 0, P $500 | build Mediterranean → P $450, Mediterranean at 1
  * M2. P owns Mediterranean at 1 and Baltic at 0, P $500 | mortgage Mediterranean → P $525, Mediterranean at 0
  * M3. P owns Mediterranean and Baltic at 0, P $500 | mortgage Mediterranean → P $530, Mediterranean at −1
  * M4. P owns Mediterranean at 0, Q owns Baltic, P $500 | build Mediterranean → P $500, Mediterranean at 0
  * 16. `buildOnFullGroup` (M1)
  * 17. `sellHouse` (M2)
  * 18. `mortgageStreet` (M3)
  * 19. `noBuildWithoutGroup` (M4)
N. No building while the colour group holds a mortgage
  * P owns Mediterranean at 0 and Baltic at −1, P $500 | build Mediterranean → P $500, Mediterranean at 0
  * 20. `noBuildWhileGroupMortgaged`
O. No mortgage while the colour group holds houses
  * O1. P owns Mediterranean at 0 and Baltic at 1, P $500 | mortgage Mediterranean → P $500, Mediterranean at 0
  * O2. P owns Oriental at 0, Vermont at 0 and Connecticut at 1, P $500 | mortgage Oriental → P $500, Oriental at 0
  * 21. `noMortgageWhileGroupHasHouses` (O1)
  * 22. `noMortgageWhileThreeStreetGroupHasHouses` (O2)
P. Selling a house is unaffected by houses elsewhere in the group
  * P owns Mediterranean at 1 and Baltic at 1, P $500 | mortgage Mediterranean → P $525, Mediterranean at 0
  * 23. `sellHouseBesideHouses`
Q. Mortgage once every house in the group is sold
  * P owns Mediterranean at 0 and Baltic at 1, P $500 | mortgage Baltic, then mortgage Mediterranean → P $555, Baltic at 0, Mediterranean at −1
  * 24. `mortgageAfterSellingGroupHouses`
R. House rule `mortgageWithHousesInGroup` allows a mortgage while the group holds houses (see [house rules](house-rules.md))
  * `houseRules.mortgageWithHousesInGroup = true`, P owns Mediterranean at 0 and Baltic at 1, P $500 | mortgage Mediterranean → P $530, Mediterranean at −1
  * 25. `houseRuleAllowsMortgageWithHousesInGroup`

## Design notes

- Mortgage value and lift cost are default methods on `Purchasable`, so streets, railroads and utilities share one formula and a client can show the cost before acting
- The `Purchasable` guard replaced an `instanceof StandardLogic` guard, which rejected railroads and utilities with "can never be improved". House building still requires `StandardLogic`, which is what keeps railroads and utilities at 0 or −1
- The GUI needed no change: the improve dialog already lists every owned position, and `BoardElementVisual` shows 🔐 for any mortgaged purchasable
