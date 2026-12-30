package xyz.cliserkad.consortium;

public class GameConfig {

	public int initialMoney = 800;
	public int minimumBid = 10;
	public float startingBidFactor = 0.33f;
	/**
	 * Transient so Gson leaves it out of the config file; Gson cannot read an interface back from JSON
	 */
	public transient Dice dice = new RandomDice();

}
