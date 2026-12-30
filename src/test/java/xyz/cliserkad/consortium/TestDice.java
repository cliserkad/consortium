package xyz.cliserkad.consortium;

import xyz.cliserkad.util.Duo;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

/**
 * Returns a fixed sequence of rolls, and fails when asked for more
 */
public class TestDice implements Dice {

	private final Queue<Duo<Integer, Integer>> rolls;

	@SafeVarargs
	public TestDice(final Duo<Integer, Integer>... rolls) {
		this.rolls = new ArrayDeque<>(List.of(rolls));
	}

	@Override
	public Duo<Integer, Integer> roll() {
		if(rolls.isEmpty())
			throw new IllegalStateException("TestDice has no rolls left");
		return rolls.remove();
	}

}
