# Dice

Each roll in a turn (moving, the doubles re-roll, leaving jail) takes two dice from `GameConfig.dice` through `GameState.rollDice()`. Production uses `RandomDice`, which rolls each die from `Main.DICE_MIN` (1) to `Main.DICE_MAX` (6), both inclusive, with the shared `Main.RANDOM`. Cases that play turns replace it with `TestDice` (see [testing](testing.md)).

<entrypoint> ::= [RandomDice.java](../src/main/java/xyz/cliserkad/consortium/RandomDice.java) `roll`

```mermaid
flowchart LR
    G["GameState.rollDice()"] --> C["config.dice.roll()"]
    C -->|"production"| R["RandomDice: RANDOM.nextInt(DICE_MIN, DICE_MAX + 1) per die"]
    C -->|"src/test"| T["TestDice: queued rolls"]
```

## Specifications

"Rolling" ::= calling `new RandomDice().roll()` repeatedly, each call giving the pair (a, b), until both a and b have each shown 1, 2, 3, 4, 5 and 6 at least once. No roll count is fixed. Cases live in [RandomDiceTest.java](../src/test/java/xyz/cliserkad/consortium/RandomDiceTest.java), named by method.

A. Every face appears on each die
  * rolling → ends within 10 s, with the faces seen on a == {1..6} and the faces seen on b == {1..6}
  * 1. `everyFaceOnEachDie`
B. No value outside 1 to 6
  * every roll made while rolling → 1 ≤ a ≤ 6 and 1 ≤ b ≤ 6; the first value outside fails the case
  * 1. `everyFaceOnEachDie`

## Design notes

- `RandomDice` passes `DICE_MAX + 1` because `RandomGenerator.nextInt(origin, bound)` excludes `bound`; `DICE_MIN` and `DICE_MAX` name the lowest and highest face
- The case rolls the real `RandomDice` against the unseeded `Main.RANDOM`, with no seedable constructor or stub generator, so production code has no test-only API. The defect lived in `RandomDice` itself, which cases built on `nextTurn()` replace with `TestDice`, so they could not reach it
- The case rolls until every face has appeared instead of a fixed number of times. After the fix it ends after about 18 rolls on average (simulated: median 17, 99.9th percentile 52)
- The loop also stops when its thread is interrupted. The 10 s default timeout runs in `SAME_THREAD` mode, which only interrupts the case, so a loop that ignores the flag never ends and hangs the build instead of failing (see [the timeout issue](issues/test-timeout-does-not-stop-loops.md)). With the flag checked, a missing face fails the case at 10 s with `TimeoutException`, and the set comparison (`expected: <[1, 2, 3, 4, 5, 6]> but was: <[1, 2, 3, 4, 5]>`) is attached as suppressed
- One case covers A and B: a separate B case would end on the same condition as A, so a missing face would time it out too. Rolling `nextInt(0, 7)` instead fails case 1 at once with `die a rolled 0`

## Related issues

- [The default test timeout does not stop a CPU-bound loop](issues/test-timeout-does-not-stop-loops.md)
