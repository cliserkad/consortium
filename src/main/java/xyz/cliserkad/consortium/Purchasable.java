package xyz.cliserkad.consortium;

import static xyz.cliserkad.consortium.Main.IMPROVEMENT_REFUND_DIVISOR;
import static xyz.cliserkad.consortium.Main.MORTGAGE_INTEREST_DIVISOR;

public interface Purchasable extends PositionLogic {

	int cost();

	/**
	 * @return the money paid to the owner for mortgaging this property
	 */
	default int mortgageValue() {
		return cost() / IMPROVEMENT_REFUND_DIVISOR;
	}

	/**
	 * @return the money the owner pays to lift the mortgage: the mortgage value plus interest, rounded up
	 */
	default int liftMortgageCost() {
		return mortgageValue() + Math.ceilDiv(mortgageValue(), MORTGAGE_INTEREST_DIVISOR);
	}

}
