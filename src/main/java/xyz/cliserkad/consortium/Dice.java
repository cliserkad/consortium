package xyz.cliserkad.consortium;

import xyz.cliserkad.util.Duo;

/**
 * Source of dice rolls for a game
 */
public interface Dice {

	/**
	 * @return the values of both dice
	 */
	Duo<Integer, Integer> roll();

}
