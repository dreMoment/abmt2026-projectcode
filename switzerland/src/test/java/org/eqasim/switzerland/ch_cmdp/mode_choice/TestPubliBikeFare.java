package org.eqasim.switzerland.ch_cmdp.mode_choice;

import static org.junit.Assert.assertEquals;

import org.eqasim.switzerland.ch_cmdp.mode_choice.parameters.SwissCostParameters;
import org.eqasim.switzerland.ch_cmdp.mode_choice.utilities.estimators.SwissPubliBikeUtilityEstimator;
import org.junit.Test;

public class TestPubliBikeFare {
	static private final SwissCostParameters PARAMETERS = SwissCostParameters.buildDefault();
	static private final double BUSINESS = 76.0 / 91.5;

	static private double business(double rideTime_min) {
		return SwissPubliBikeUtilityEstimator.calculateBusinessBikeFare_CHF(PARAMETERS, rideTime_min);
	}

	static private double bfit(double rideTime_min) {
		return SwissPubliBikeUtilityEstimator.calculateBFitFare_CHF(PARAMETERS, rideTime_min);
	}

	static private double fare(double rideTime_min) {
		return SwissPubliBikeUtilityEstimator.calculateFare_CHF(PARAMETERS, rideTime_min);
	}

	@Test
	public void businessBikeIsFreeFor15MinutesThen020PerStartedMinute() {
		assertEquals(0.0, business(15.0), 1e-9);
		assertEquals(0.20, business(15.2), 1e-9);
		assertEquals(5.0, business(40.0), 1e-9);
		assertEquals(48.0, business(24 * 60.0), 1e-9);
	}

	@Test
	public void bfitCharges2Then1Then020PerStartedMinute() {
		assertEquals(2.0, bfit(1.0), 1e-9);
		assertEquals(2.0, bfit(15.0), 1e-9);
		assertEquals(3.0, bfit(15.2), 1e-9);
		assertEquals(3.0, bfit(30.0), 1e-9);
		assertEquals(3.20, bfit(30.2), 1e-9);
		assertEquals(5.0, bfit(40.0), 1e-9);
		assertEquals(48.0, bfit(24 * 60.0), 1e-9);
	}

	@Test
	public void memberFareWeightsBusinessBikeAndBFitByRideShare() {
		assertEquals(0.8306, BUSINESS, 1e-4);
		assertEquals((1 - BUSINESS) * 2.0, fare(10.0), 1e-9); // 0.34
		assertEquals(BUSINESS * 1.0 + (1 - BUSINESS) * 3.0, fare(20.0), 1e-9); // 1.34
		assertEquals(3.0, fare(30.0), 1e-9);
		assertEquals(5.0, fare(40.0), 1e-9);
		assertEquals(48.0, fare(24 * 60.0), 1e-9);
	}
}
