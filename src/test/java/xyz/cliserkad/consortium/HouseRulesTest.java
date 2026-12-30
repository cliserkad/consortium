package xyz.cliserkad.consortium;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Cases for the specifications in docs/house-rules.md. Each case builds a {@link GameConfig} directly, or reads one with
 * Gson as {@link GameServer} reads game-config.json; case 6 also builds a {@link GameState} from it. No turn is played.
 * Each rule's effect on play is tested with its feature, e.g. mortgageWithHousesInGroup in {@link MortgageTest}.
 */
public class HouseRulesTest {

	public static final int OFFICIAL_INITIAL_MONEY = 1500;
	public static final int HOUSE_INITIAL_MONEY = 800;
	public static final int MINIMUM_BID = 20;

	/**
	 * Parses json the way {@link GameServer#readConfigFile} parses game-config.json
	 */
	private static GameConfig read(final String json) {
		return new Gson().fromJson(json, GameConfig.class);
	}

	/**
	 * 1. A: official rules by default
	 */
	@Test
	void officialRulesByDefault() {
		final GameConfig config = new GameConfig();
		assertFalse(config.houseRules.mortgageWithHousesInGroup);
		assertEquals(OFFICIAL_INITIAL_MONEY, config.houseRules.initialMoney);
	}

	/**
	 * 2. B: a config file without houseRules plays by the official rules
	 */
	@Test
	void configWithoutHouseRules() {
		final GameConfig config = read("{\"minimumBid\": " + MINIMUM_BID + "}");
		assertNotNull(config.houseRules);
		assertFalse(config.houseRules.mortgageWithHousesInGroup);
		assertEquals(OFFICIAL_INITIAL_MONEY, config.houseRules.initialMoney);
		assertEquals(MINIMUM_BID, config.minimumBid);
	}

	/**
	 * 3. C: a config file turns one house rule on; the others stay official
	 */
	@Test
	void configTurnsHouseRuleOn() {
		final GameConfig config = read("{\"houseRules\": {\"mortgageWithHousesInGroup\": true}}");
		assertTrue(config.houseRules.mortgageWithHousesInGroup);
		assertEquals(OFFICIAL_INITIAL_MONEY, config.houseRules.initialMoney);
	}

	/**
	 * 4. D: a null houseRules plays by the official rules
	 */
	@Test
	void nullHouseRules() {
		final GameConfig config = read("{\"houseRules\": null, \"minimumBid\": " + MINIMUM_BID + "}");
		assertNotNull(config.houseRules);
		assertFalse(config.houseRules.mortgageWithHousesInGroup);
		assertEquals(OFFICIAL_INITIAL_MONEY, config.houseRules.initialMoney);
		assertEquals(MINIMUM_BID, config.minimumBid);
	}

	/**
	 * 5. E: a config file sets the starting money
	 */
	@Test
	void configSetsInitialMoney() {
		final GameConfig config = read("{\"houseRules\": {\"initialMoney\": " + HOUSE_INITIAL_MONEY + "}}");
		assertEquals(HOUSE_INITIAL_MONEY, config.houseRules.initialMoney);
		assertFalse(config.houseRules.mortgageWithHousesInGroup);
	}

	/**
	 * 6. F: players start with the house rule's money
	 */
	@Test
	void playersStartWithHouseRuleMoney() {
		final GameConfig config = new GameConfig();
		config.houseRules.initialMoney = HOUSE_INITIAL_MONEY;
		final GameState state = new GameState(List.of(new ScriptedClient(), new ScriptedClient()), config);
		assertEquals(HOUSE_INITIAL_MONEY, state.getPlayers()[0].getMoney());
		assertEquals(HOUSE_INITIAL_MONEY, state.getPlayers()[1].getMoney());
	}

	/**
	 * 7. G: a top-level initialMoney is ignored
	 */
	@Test
	void topLevelInitialMoneyIgnored() {
		final GameConfig config = read("{\"initialMoney\": " + HOUSE_INITIAL_MONEY + "}");
		assertEquals(OFFICIAL_INITIAL_MONEY, config.houseRules.initialMoney);
	}

}
