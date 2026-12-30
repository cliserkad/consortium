# House rules

Optional variations on the standard rules, set per server in `game-config.json` under `houseRules`. Every field defaults to the official rule, so a server with no house rule set plays by the official rules.

<entrypoint> ::= [HouseRules.java](../src/main/java/xyz/cliserkad/consortium/HouseRules.java), carried as `GameConfig.houseRules`

## Rules

| Field | Default (official) | Changed |
|---|---|---|
| `mortgageWithHousesInGroup` | `false`: a street cannot be mortgaged while any street in its colour group holds houses | `true`: any unimproved street can be mortgaged (spec R in [mortgage](mortgage.md)) |
| `initialMoney` | `1500`: each player starts with $1,500 | each player starts with the given amount |

`GameServer.readConfigFile` writes this sample when `game-config.json` is missing, and prints the config in use at startup:

```json
{
  "houseRules": {
    "mortgageWithHousesInGroup": false,
    "initialMoney": 1500
  },
  "minimumBid": 10,
  "startingBidFactor": 0.33
}
```

- A key left out of `houseRules`, or `houseRules` itself, keeps its official default
- `"houseRules": null` plays by the official rules
- A top-level `initialMoney` is ignored; the field lives in `houseRules`

```mermaid
flowchart LR
    F["game-config.json"] --> G["Gson → GameConfig"]
    G --> K{"houseRules key"}
    K -- missing --> D["field initializer: new HouseRules()"]
    K -- null --> N["OfficialWhenNull: new HouseRules()"]
    K -- object --> O["Gson's reader: listed fields set, others official"]
    D --> S["GameState reads config.houseRules"]
    N --> S
    O --> S
```

## Specifications

"Gson reads" ::= `new Gson().fromJson(<json>, GameConfig.class)`, the parse `GameServer.readConfigFile` applies to `game-config.json`. Specifications for each rule's effect on play live with the rule's feature; `mortgageWithHousesInGroup` is specifications O–R (cases 21–25) in [mortgage](mortgage.md).

Cases live in [HouseRulesTest.java](../src/test/java/xyz/cliserkad/consortium/HouseRulesTest.java), named by method.

A. Official rules by default
  * `new GameConfig()` → `houseRules.mortgageWithHousesInGroup == false`, `houseRules.initialMoney == 1500`
  * 1. `officialRulesByDefault`
B. A config file without `houseRules` plays by the official rules
  * Gson reads `{"minimumBid": 20}` → `houseRules` not null, `houseRules.mortgageWithHousesInGroup == false`, `houseRules.initialMoney == 1500`, `minimumBid == 20`
  * 2. `configWithoutHouseRules`
C. A config file turns one house rule on; the others stay official
  * Gson reads `{"houseRules": {"mortgageWithHousesInGroup": true}}` → `houseRules.mortgageWithHousesInGroup == true`, `houseRules.initialMoney == 1500`
  * 3. `configTurnsHouseRuleOn`
D. A null `houseRules` plays by the official rules
  * Gson reads `{"houseRules": null, "minimumBid": 20}` → `houseRules` not null, `houseRules.mortgageWithHousesInGroup == false`, `houseRules.initialMoney == 1500`, `minimumBid == 20`
  * 4. `nullHouseRules`
E. A config file sets the starting money
  * Gson reads `{"houseRules": {"initialMoney": 800}}` → `houseRules.initialMoney == 800`, `houseRules.mortgageWithHousesInGroup == false`
  * 5. `configSetsInitialMoney`
F. Players start with the house rule's money
  * `houseRules.initialMoney = 800` | `new GameState` with 2 clients → P $800, Q $800
  * 6. `playersStartWithHouseRuleMoney`
G. A top-level `initialMoney` is ignored
  * Gson reads `{"initialMoney": 800}` → `houseRules.initialMoney == 1500`
  * 7. `topLevelInitialMoneyIgnored`

## Adding a rule

1. Research the official rule and use it as the default
2. Add a public field with that default to `HouseRules`, with a Javadoc naming the official rule
3. Read it from `config.houseRules` where the rule applies (`GameState` holds the config)
4. Add a specification and case for the default and the changed value with the rule's feature, played through `GameState.nextTurn()`; add the field to A's assertions

## Design notes

- `HouseRules` is a nested object of `GameConfig` rather than more top-level fields, so the rules a server varies are grouped apart from settings such as `dice`
- `GameConfig.houseRules` carries `@JsonAdapter(value = HouseRules.OfficialWhenNull.class, nullSafe = false)`. Without it, Gson sets an object field to null on an explicit JSON null (a missing key keeps the initializer), and the first rule read throws `NullPointerException`. The factory reads null as `new HouseRules()` and hands every other value, and every write, to Gson's own adapter through `getDelegateAdapter`, so field-by-field reading and the written sample are unchanged
- `OfficialWhenNull` is nested in `HouseRules` because it only builds `HouseRules`; rules added later become fields of the same class
- `initialMoney` moved from the top level of `GameConfig`, where it defaulted to 800. Gson skips unknown keys, so an existing `game-config.json` with a top-level `initialMoney` starts players at $1,500 until the value is moved into `houseRules`; the startup printout shows the value in use
- `java-format.xml` splits annotation arguments onto separate lines, which is why `@JsonAdapter` and `@SuppressWarnings` span several lines

## Related issues

- [Houses can be built unevenly across a colour group](issues/uneven-building.md)
- [Clients cannot see which house rules are active](issues/house-rules-hidden-from-clients.md)
- [Auctions open above the official starting price](issues/auction-start-differs-from-official.md)
