package xyz.cliserkad.consortium;

import xyz.cliserkad.util.Duo;

import static xyz.cliserkad.consortium.Main.*;

/**
 * Rolls both dice with {@link Main#RANDOM}
 */
public class RandomDice implements Dice {

	@Override
	public Duo<Integer, Integer> roll() {
		return new Duo<>(RANDOM.nextInt(DICE_MIN, DICE_MAX + 1), RANDOM.nextInt(DICE_MIN, DICE_MAX + 1));
	}

}
