# The default test timeout does not stop a CPU-bound loop

[junit-platform.properties](../../src/test/resources/junit-platform.properties) sets `junit.jupiter.execution.timeout.default = 10 s`, with the comment "a case that loops (an endOfTurnLoop that never ends) fails instead of hanging the build". No thread mode is set, so JUnit uses `SAME_THREAD`: on timeout it only interrupts the test thread. `endOfTurnLoop` driven by `ScriptedClient` never blocks or checks the interrupt flag, so a looping case keeps running.

## Confirmed

In a scratch copy of the repo with these properties, `mvn -o test -Dtest=<case>`:

| Case body | Result |
|---|---|
| `while(true) { RANDOM.nextInt(1, 6); }` | still running at 45 s; killed by the shell |
| `while(!Thread.currentThread().isInterrupted()) { RANDOM.nextInt(1, 6); }` | fails at 10 s: `TimeoutException: … timed out after 10 seconds` |

## Effect

A case that sends `endOfTurnLoop` into an endless loop hangs `mvn package` and the CI workflows, instead of failing.

## To Close

1. Agree with the user where a preemptive timeout belongs: `junit.jupiter.execution.timeout.thread.mode.default = SEPARATE_THREAD` in `junit-platform.properties`, or per case
2. Check once: a scratch case with `while(true)` fails at 10 s instead of hanging
3. Run `mvn verify`; every case passes
4. In [testing](../testing.md), drop the advice to check the interrupt flag from the timeout line; `RandomDiceTest` passes with or without its interrupt check
