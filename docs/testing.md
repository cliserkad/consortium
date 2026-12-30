# Testing

JUnit Jupiter 6.1.3 cases under `src/test/java`, run by `maven-surefire-plugin` 3.7.0. `mvn package` runs them, so the CI workflows "Test with Maven" (every branch) and "Build and Release" (main) do too; a failing case fails the build and blocks the release.

```sh
mvn test             # cases only
mvn verify           # cases + spotless:check
```

## Prerequisites

- Java 21 and Maven
- `xyz.cliserkad:smp` 0.0.22 from GitHub Packages, which needs a token in `~/.m2/settings.xml` under server id `github-smp`; without one, build smp from source (github.com/cliserkad/smp, commit `fbe21fd`) with `mvn install`

## Harness

Game rule cases drive the real turn flow through the public `GameState.nextTurn()`; no private method is opened for tests. `RandomDiceTest` calls `RandomDice` directly, because those cases replace it with `TestDice`. `HouseRulesTest` reads `GameConfig` with Gson as the server reads `game-config.json`, and plays no turn.

```mermaid
flowchart LR
    T["case"] -->|"GameConfig.dice = TestDice"| G["GameState.nextTurn()"]
    G --> R["rollDice() → config.dice.roll()"]
    G --> M["movePlayer → onPass / onLand"]
    G --> L["endOfTurnLoop"]
    L -->|"poll(EndTurnAction)"| S["ScriptedClient: queued actions, then EndTurnAction"]
```

- [Dice](../src/main/java/xyz/cliserkad/consortium/Dice.java): source of rolls. `GameConfig.dice` defaults to `RandomDice`; it is `transient` because `GameConfig` is also the server's JSON config file, and Gson cannot read an interface back from JSON
- [TestDice](../src/test/java/xyz/cliserkad/consortium/TestDice.java): returns the given rolls in order, and throws when asked for one more (for example after unexpected doubles)
- [ScriptedClient](../src/test/java/xyz/cliserkad/consortium/ScriptedClient.java): answers the end-of-turn prompt with its queued actions, then `EndTurnAction`; declares bankruptcy when in debt, so a case that leaves money below zero finishes instead of looping; declines every other prompt
- `GameState` gives each `Player` its index in the client list, so any number of games can be built in one JVM
- `src/test/resources/junit-platform.properties`: 10 s default timeout per case, in `SAME_THREAD` mode: it only interrupts the case, so a loop must check `Thread.currentThread().isInterrupted()` to end at 10 s instead of hanging (see [the timeout issue](issues/test-timeout-does-not-stop-loops.md))

## Writing a case

1. Build a `GameConfig`, set `houseRules.initialMoney` and `dice = new TestDice(rolls…)`; set any other [house rule](house-rules.md) the case is about
2. Build `new GameState(List.of(new ScriptedClient(actions…), new ScriptedClient()), config)`; player 0 moves first
3. Set board state directly: `BoardElement.setOwner`, `BoardElement.improvementAmt`, `Player.addMoney`, `Player.setPosition`
4. Pick rolls that finish on a square with no effect unless the case is about that square; (4,6) from GO finishes on JAIL (just visiting) and passes only squares without `onPass` effects
5. Call `state.nextTurn()` and assert money and board state
6. Label the case with a Javadoc comment holding its number and specification letter, e.g. `1. A: mortgage a railroad`; `java-format.xml` splits annotation arguments onto separate lines, so `@DisplayName` is not used

## Suites

- [Mortgage](mortgage.md): `MortgageTest`, 25 cases
- [House rules](house-rules.md): `HouseRulesTest`, 7 cases
- [Dice](dice.md): `RandomDiceTest`, 1 case

## Related issues

- [smp leaks JUnit](issues/smp-leaks-junit.md): `pom.xml` excludes `junit-jupiter-api` from `smp` until it is fixed
- [The default test timeout does not stop a CPU-bound loop](issues/test-timeout-does-not-stop-loops.md)
