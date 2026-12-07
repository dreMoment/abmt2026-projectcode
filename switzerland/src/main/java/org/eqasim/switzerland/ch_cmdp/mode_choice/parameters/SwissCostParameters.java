package org.eqasim.switzerland.ch_cmdp.mode_choice.parameters;

import org.eqasim.core.simulation.mode_choice.ParameterDefinition;

public class SwissCostParameters implements ParameterDefinition {
	public double carCost_CHF_km = 0.0;

	public double urbancoreParkingCost_CHF_h = 0.0;
	public double urbanParkingCost_CHF_h = 0.0;
	public double suburbanParkingCost_CHF_h = 0.0;
	public double parkingPriceReductionForWork = 1.0;

	public double ptCost_CHF_km = 0.0;
	public double ptCost_CHF_km2 = 0.0;
	public double ptMinimumCost_CHF = 0.0;

	public double ptRegionalRadius_km = 0.0;

	// PubliBike member fare per ride: a weighted mix of the BusinessBike and B-Fit e-bike tariffs
	public double publibikeBusinessBikeShare = 0.0;
	public double publibikeBusinessBikeFreeMinutes = 0.0;
	public double publibikeBFitFirst15min_CHF = 0.0;
	public double publibikeBFitSecond15min_CHF = 0.0;
	public double publibikeExtraMinute_CHF = 0.0;
	public double publibikeMaximum_CHF = 0.0;

	public static SwissCostParameters buildDefault() {
		SwissCostParameters parameters = new SwissCostParameters();
		// car
		parameters.carCost_CHF_km = 0.26;
		parameters.urbancoreParkingCost_CHF_h = 1.5;
		parameters.urbanParkingCost_CHF_h = 1.0;
		parameters.suburbanParkingCost_CHF_h = 0.5;
		parameters.parkingPriceReductionForWork = 1.0;
		// pt
		parameters.ptCost_CHF_km = 0.21 * 2;
		parameters.ptCost_CHF_km2 = -0.00015 * 2;
		parameters.ptMinimumCost_CHF = 2.8;

		parameters.ptRegionalRadius_km = 10.0;

		// PubliBike members (2026 e-bike tariffs, annual fees not counted). Each ride pays the
		// BusinessBike or the B-Fit Local Zurich tariff, weighted by their share of Zurich rides in
		// Schütze (2023, ETH master thesis, Table 1): BusinessBike 76%, B-Fit 15.5%, so
		// 76 / (76 + 15.5) = 83.1% BusinessBike once pay-per-ride (B-Quick) rides are left out.
		// BusinessBike: first 15 min free, then CHF 0.20 per started minute (assumed, not published).
		// B-Fit: CHF 2 for the first 15 min, CHF 1 for the next 15 min, then CHF 0.20 per minute.
		// Both are capped at CHF 48 per 24 h.
		parameters.publibikeBusinessBikeShare = 76.0 / (76.0 + 15.5);
		parameters.publibikeBusinessBikeFreeMinutes = 15.0;
		parameters.publibikeBFitFirst15min_CHF = 2.0;
		parameters.publibikeBFitSecond15min_CHF = 1.0;
		parameters.publibikeExtraMinute_CHF = 0.20;
		parameters.publibikeMaximum_CHF = 48.0;

		return parameters;
	}
}
