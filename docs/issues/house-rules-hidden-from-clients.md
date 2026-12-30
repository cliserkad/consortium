# Clients cannot see which house rules are active

`GameState.config` is `transient`, so the `GameState` sent to clients carries no `GameConfig`, and with it no `HouseRules` (see [house rules](../house-rules.md)). `GraphicalGameClient` builds its placeholder state from `new GameConfig()`, and nothing in the GUI lists the rules. Only the server console prints them, through `GameServer.readConfigFile`.

## Effect

A player learns that a house rule is on only when an action is refused or allowed against their expectation.

## To Close

1. Agree with the user how clients receive the rules: a non-transient `HouseRules` copy in `GameState`, or a message at game start
2. Add a case asserting that the `GameState` a client receives reports the server's `HouseRules`
3. Show the active rules in `GraphicalGameClient`
4. Run `mvn verify`; every case passes
