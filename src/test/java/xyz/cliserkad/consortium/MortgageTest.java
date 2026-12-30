package xyz.cliserkad.consortium;

import org.junit.jupiter.api.Test;
import xyz.cliserkad.util.Duo;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static xyz.cliserkad.consortium.BoardPosition.*;
import static xyz.cliserkad.consortium.StandardLogic.MORTGAGE_IMPROVEMENT_AMOUNT;

/**
 * Cases for the specifications in docs/mortgage.md. Each case plays one turn for P (player 0) through
 * {@link GameState#nextTurn()}; Q (player 1) only owns property.
 */
public class MortgageTest {

	public static final int INITIAL_MONEY = 500;
	public static final int MORTGAGED = MORTGAGE_IMPROVEMENT_AMOUNT;
	/**
	 * From GO: passes squares 1 to 9 and finishes on JAIL, which does nothing to a visitor. Not doubles, so P rolls once
	 */
	public static final Duo<Integer, Integer> GO_TO_JAIL = new Duo<>(4, 6);
	/**
	 * Five squares, not doubles: GO to Reading Railroad, JAIL to Pennsylvania Railroad
	 */
	public static final Duo<Integer, Integer> FIVE = new Duo<>(2, 3);

	private GameState state;
	private Player p;
	private Player q;

	/**
	 * Builds a two player game. P rolls once, then sends the actions before ending the turn
	 */
	private void newGame(final Duo<Integer, Integer> roll, final PlayerAction... actions) {
		newGame(new GameConfig(), roll, actions);
	}

	/**
	 * Builds a two player game from the given config, for cases that set house rules
	 */
	private void newGame(final GameConfig config, final Duo<Integer, Integer> roll, final PlayerAction... actions) {
		config.houseRules.initialMoney = INITIAL_MONEY;
		config.dice = new TestDice(roll);
		state = new GameState(List.of(new ScriptedClient(actions), new ScriptedClient()), config);
		p = state.getPlayers()[0];
		q = state.getPlayers()[1];
	}

	private void own(final Player owner, final BoardPosition position, final int improvementAmt) {
		final BoardElement element = state.getBoardElement(position);
		element.setOwner(owner);
		element.improvementAmt = improvementAmt;
	}

	private int improvementAmt(final BoardPosition position) {
		return state.getBoardElement(position).improvementAmt;
	}

	/**
	 * Mortgages, or sells a house
	 */
	private static ImprovePropertyAction mortgage(final BoardPosition position) {
		return new ImprovePropertyAction(position, false);
	}

	private static ImprovePropertyAction lift(final BoardPosition position) {
		return new ImprovePropertyAction(position, true);
	}

	private static ImprovePropertyAction build(final BoardPosition position) {
		return new ImprovePropertyAction(position, true);
	}

	/**
	 * 1. A: mortgage a railroad
	 */
	@Test
	void mortgageRailroad() {
		newGame(GO_TO_JAIL, mortgage(READING_RAILROAD));
		own(p, READING_RAILROAD, 0);
		state.nextTurn();
		assertEquals(600, p.getMoney());
		assertEquals(MORTGAGED, improvementAmt(READING_RAILROAD));
	}

	/**
	 * 2. B: mortgage a utility
	 */
	@Test
	void mortgageUtility() {
		newGame(GO_TO_JAIL, mortgage(ELECTRIC_COMPANY));
		own(p, ELECTRIC_COMPANY, 0);
		state.nextTurn();
		assertEquals(550, p.getMoney());
		assertEquals(MORTGAGED, improvementAmt(ELECTRIC_COMPANY));
	}

	/**
	 * 3. C: lift a railroad mortgage
	 */
	@Test
	void liftRailroad() {
		newGame(GO_TO_JAIL, lift(READING_RAILROAD));
		own(p, READING_RAILROAD, MORTGAGED);
		state.nextTurn();
		assertEquals(390, p.getMoney());
		assertEquals(0, improvementAmt(READING_RAILROAD));
	}

	/**
	 * 4. D: lift a utility mortgage
	 */
	@Test
	void liftUtility() {
		newGame(GO_TO_JAIL, lift(ELECTRIC_COMPANY));
		own(p, ELECTRIC_COMPANY, MORTGAGED);
		state.nextTurn();
		assertEquals(445, p.getMoney());
		assertEquals(0, improvementAmt(ELECTRIC_COMPANY));
	}

	/**
	 * 5. E: lift a street mortgage without owning the colour group
	 */
	@Test
	void liftStreetWithoutGroup() {
		newGame(GO_TO_JAIL, lift(MEDITERRANEAN_AVENUE));
		own(p, MEDITERRANEAN_AVENUE, MORTGAGED);
		own(q, BALTIC_AVENUE, 0);
		state.nextTurn();
		assertEquals(467, p.getMoney());
		assertEquals(0, improvementAmt(MEDITERRANEAN_AVENUE));
	}

	/**
	 * 6. F: interest rounds up
	 */
	@Test
	void interestRoundsUp() {
		newGame(GO_TO_JAIL, lift(PARK_PLACE));
		own(p, PARK_PLACE, MORTGAGED);
		state.nextTurn();
		assertEquals(307, p.getMoney());
		assertEquals(0, improvementAmt(PARK_PLACE));
	}

	/**
	 * 7. G1: lifting without enough money changes nothing
	 */
	@Test
	void liftWithoutFunds() {
		newGame(GO_TO_JAIL, lift(READING_RAILROAD));
		own(p, READING_RAILROAD, MORTGAGED);
		p.addMoney(109 - INITIAL_MONEY);
		state.nextTurn();
		assertEquals(109, p.getMoney());
		assertEquals(MORTGAGED, improvementAmt(READING_RAILROAD));
	}

	/**
	 * 8. G2: lifting with exactly enough money
	 */
	@Test
	void liftWithExactFunds() {
		newGame(GO_TO_JAIL, lift(READING_RAILROAD));
		own(p, READING_RAILROAD, MORTGAGED);
		p.addMoney(110 - INITIAL_MONEY);
		state.nextTurn();
		assertEquals(0, p.getMoney());
		assertEquals(0, improvementAmt(READING_RAILROAD));
	}

	/**
	 * 9. H: a railroad holds no houses
	 */
	@Test
	void railroadHoldsNoHouses() {
		newGame(GO_TO_JAIL, build(READING_RAILROAD));
		own(p, READING_RAILROAD, 0);
		state.nextTurn();
		assertEquals(500, p.getMoney());
		assertEquals(0, improvementAmt(READING_RAILROAD));
	}

	/**
	 * 10. H: a utility holds no houses
	 */
	@Test
	void utilityHoldsNoHouses() {
		newGame(GO_TO_JAIL, build(ELECTRIC_COMPANY));
		own(p, ELECTRIC_COMPANY, 0);
		state.nextTurn();
		assertEquals(500, p.getMoney());
		assertEquals(0, improvementAmt(ELECTRIC_COMPANY));
	}

	/**
	 * 11. I: no double mortgage
	 */
	@Test
	void noDoubleMortgage() {
		newGame(GO_TO_JAIL, mortgage(READING_RAILROAD));
		own(p, READING_RAILROAD, MORTGAGED);
		state.nextTurn();
		assertEquals(500, p.getMoney());
		assertEquals(MORTGAGED, improvementAmt(READING_RAILROAD));
	}

	/**
	 * 12. J: an opponent's railroad cannot be mortgaged
	 */
	@Test
	void opponentRailroadNotMortgaged() {
		newGame(GO_TO_JAIL, mortgage(READING_RAILROAD));
		own(q, READING_RAILROAD, 0);
		state.nextTurn();
		assertEquals(500, p.getMoney());
		assertEquals(500, q.getMoney());
		assertEquals(0, improvementAmt(READING_RAILROAD));
		assertEquals(q, state.getBoardElement(READING_RAILROAD).owner);
	}

	/**
	 * 13. J: an unowned railroad cannot be mortgaged
	 */
	@Test
	void unownedRailroadNotMortgaged() {
		newGame(GO_TO_JAIL, mortgage(READING_RAILROAD));
		state.nextTurn();
		assertEquals(500, p.getMoney());
		assertEquals(0, improvementAmt(READING_RAILROAD));
		assertNull(state.getBoardElement(READING_RAILROAD).owner);
	}

	/**
	 * 14. K: a mortgaged railroad counts toward railroad rent
	 */
	@Test
	void mortgagedRailroadCountsTowardRent() {
		newGame(FIVE);
		own(q, READING_RAILROAD, 0);
		own(q, PENNSYLVANIA_RAILROAD, MORTGAGED);
		state.nextTurn();
		assertEquals(450, p.getMoney());
		assertEquals(550, q.getMoney());
	}

	/**
	 * 15. L: a mortgaged railroad charges no rent
	 */
	@Test
	void mortgagedRailroadChargesNoRent() {
		newGame(FIVE);
		own(q, READING_RAILROAD, 0);
		own(q, PENNSYLVANIA_RAILROAD, MORTGAGED);
		p.setPosition(JAIL, state);
		state.nextTurn();
		assertEquals(500, p.getMoney());
		assertEquals(500, q.getMoney());
	}

	/**
	 * 16. M1: build a house on a full colour group
	 */
	@Test
	void buildOnFullGroup() {
		newGame(GO_TO_JAIL, build(MEDITERRANEAN_AVENUE));
		own(p, MEDITERRANEAN_AVENUE, 0);
		own(p, BALTIC_AVENUE, 0);
		state.nextTurn();
		assertEquals(450, p.getMoney());
		assertEquals(1, improvementAmt(MEDITERRANEAN_AVENUE));
	}

	/**
	 * 17. M2: sell a house
	 */
	@Test
	void sellHouse() {
		newGame(GO_TO_JAIL, mortgage(MEDITERRANEAN_AVENUE));
		own(p, MEDITERRANEAN_AVENUE, 1);
		own(p, BALTIC_AVENUE, 0);
		state.nextTurn();
		assertEquals(525, p.getMoney());
		assertEquals(0, improvementAmt(MEDITERRANEAN_AVENUE));
	}

	/**
	 * 18. M3: mortgage a street
	 */
	@Test
	void mortgageStreet() {
		newGame(GO_TO_JAIL, mortgage(MEDITERRANEAN_AVENUE));
		own(p, MEDITERRANEAN_AVENUE, 0);
		own(p, BALTIC_AVENUE, 0);
		state.nextTurn();
		assertEquals(530, p.getMoney());
		assertEquals(MORTGAGED, improvementAmt(MEDITERRANEAN_AVENUE));
	}

	/**
	 * 19. M4: no house without the full colour group
	 */
	@Test
	void noBuildWithoutGroup() {
		newGame(GO_TO_JAIL, build(MEDITERRANEAN_AVENUE));
		own(p, MEDITERRANEAN_AVENUE, 0);
		own(q, BALTIC_AVENUE, 0);
		state.nextTurn();
		assertEquals(500, p.getMoney());
		assertEquals(0, improvementAmt(MEDITERRANEAN_AVENUE));
	}

	/**
	 * 20. N: no house while the colour group holds a mortgage
	 */
	@Test
	void noBuildWhileGroupMortgaged() {
		newGame(GO_TO_JAIL, build(MEDITERRANEAN_AVENUE));
		own(p, MEDITERRANEAN_AVENUE, 0);
		own(p, BALTIC_AVENUE, MORTGAGED);
		state.nextTurn();
		assertEquals(500, p.getMoney());
		assertEquals(0, improvementAmt(MEDITERRANEAN_AVENUE));
	}

	/**
	 * 21. O1: no mortgage while another street in the colour group holds a house
	 */
	@Test
	void noMortgageWhileGroupHasHouses() {
		newGame(GO_TO_JAIL, mortgage(MEDITERRANEAN_AVENUE));
		own(p, MEDITERRANEAN_AVENUE, 0);
		own(p, BALTIC_AVENUE, 1);
		state.nextTurn();
		assertEquals(500, p.getMoney());
		assertEquals(0, improvementAmt(MEDITERRANEAN_AVENUE));
	}

	/**
	 * 22. O2: no mortgage while any street in a three street colour group holds a house
	 */
	@Test
	void noMortgageWhileThreeStreetGroupHasHouses() {
		newGame(GO_TO_JAIL, mortgage(ORIENTAL_AVENUE));
		own(p, ORIENTAL_AVENUE, 0);
		own(p, VERMONT_AVENUE, 0);
		own(p, CONNECTICUT_AVENUE, 1);
		state.nextTurn();
		assertEquals(500, p.getMoney());
		assertEquals(0, improvementAmt(ORIENTAL_AVENUE));
	}

	/**
	 * 23. P: selling a house is unaffected by houses elsewhere in the colour group
	 */
	@Test
	void sellHouseBesideHouses() {
		newGame(GO_TO_JAIL, mortgage(MEDITERRANEAN_AVENUE));
		own(p, MEDITERRANEAN_AVENUE, 1);
		own(p, BALTIC_AVENUE, 1);
		state.nextTurn();
		assertEquals(525, p.getMoney());
		assertEquals(0, improvementAmt(MEDITERRANEAN_AVENUE));
	}

	/**
	 * 24. Q: mortgage once every house in the colour group is sold
	 */
	@Test
	void mortgageAfterSellingGroupHouses() {
		newGame(GO_TO_JAIL, mortgage(BALTIC_AVENUE), mortgage(MEDITERRANEAN_AVENUE));
		own(p, MEDITERRANEAN_AVENUE, 0);
		own(p, BALTIC_AVENUE, 1);
		state.nextTurn();
		assertEquals(555, p.getMoney());
		assertEquals(0, improvementAmt(BALTIC_AVENUE));
		assertEquals(MORTGAGED, improvementAmt(MEDITERRANEAN_AVENUE));
	}

	/**
	 * 25. R: house rule mortgageWithHousesInGroup allows a mortgage while the colour group holds houses
	 */
	@Test
	void houseRuleAllowsMortgageWithHousesInGroup() {
		final GameConfig config = new GameConfig();
		config.houseRules.mortgageWithHousesInGroup = true;
		newGame(config, GO_TO_JAIL, mortgage(MEDITERRANEAN_AVENUE));
		own(p, MEDITERRANEAN_AVENUE, 0);
		own(p, BALTIC_AVENUE, 1);
		state.nextTurn();
		assertEquals(530, p.getMoney());
		assertEquals(MORTGAGED, improvementAmt(MEDITERRANEAN_AVENUE));
	}

}
