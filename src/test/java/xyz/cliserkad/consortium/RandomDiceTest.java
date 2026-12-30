package xyz.cliserkad.consortium;

import org.junit.jupiter.api.Test;
import xyz.cliserkad.util.Duo;

import java.util.Collections;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Cases for the specifications in docs/dice.md. Each case rolls {@link RandomDice} against the shared {@link Main#RANDOM}
 * until every face has appeared on each die, with no fixed roll count.
 */
public class RandomDiceTest {

	/**
	 * Sorted, so a failure lists the faces in order
	 */
	public static final SortedSet<Integer> FACES = Collections.unmodifiableSortedSet(new TreeSet<>(Set.of(1, 2, 3, 4, 5, 6)));

	/**
	 * 1. A, B: every face appears on each die, and no value falls outside 1 to 6
	 */
	@Test
	void everyFaceOnEachDie() {
		final RandomDice dice = new RandomDice();
		final Set<Integer> seenA = new TreeSet<>();
		final Set<Integer> seenB = new TreeSet<>();
		// also stops when the 10 s default timeout interrupts this thread; see docs/issues/test-timeout-does-not-stop-loops.md
		while(!(seenA.equals(FACES) && seenB.equals(FACES)) && !Thread.currentThread().isInterrupted()) {
			final Duo<Integer, Integer> roll = dice.roll();
			assertTrue(FACES.contains(roll.a), "die a rolled " + roll.a);
			assertTrue(FACES.contains(roll.b), "die b rolled " + roll.b);
			seenA.add(roll.a);
			seenB.add(roll.b);
		}
		assertEquals(FACES, seenA);
		assertEquals(FACES, seenB);
	}

}
