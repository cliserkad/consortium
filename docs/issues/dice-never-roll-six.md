# Dice never roll six

[RandomDice.java](../../src/main/java/xyz/cliserkad/consortium/RandomDice.java) rolls each die with `RANDOM.nextInt(DICE_MIN, DICE_MAX)`, where `Main.DICE_MIN = 1` and `Main.DICE_MAX = 6`. `Random.nextInt(origin, bound)` excludes `bound`, so each die yields 1 to 5.

| Call | Rolls | Result |
|---|---|---|
| `new Random().nextInt(1, 6)` | 1,000,000 | `{1=200145, 2=200418, 3=200332, 4=199297, 5=199808}` |

## Effect

- Totals range 2 to 10 instead of 2 to 12; squares 11 and 12 ahead of a player are never reached in one roll
- Doubles come up 1 in 5 instead of 1 in 6, so extra rolls, leaving jail and jail for three doubles all happen more often

## To Close

1. In `RandomDice.roll()`, pass `DICE_MAX + 1` as the exclusive bound (or rename the constant to state that it is exclusive)
2. Add a case to `src/test` that rolls `RandomDice` many times and asserts every value 1 to 6 appears and nothing outside it
