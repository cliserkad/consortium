package xyz.cliserkad.consortium;

import com.google.gson.annotations.JsonAdapter;

public class GameConfig {

	@JsonAdapter(
		value = HouseRules.OfficialWhenNull.class,
		nullSafe = false
	)
	public HouseRules houseRules = new HouseRules();
	public int minimumBid = 10;
	public float startingBidFactor = 0.33f;
	/**
	 * Transient so Gson leaves it out of the config file; Gson cannot read an interface back from JSON
	 */
	public transient Dice dice = new RandomDice();

}
