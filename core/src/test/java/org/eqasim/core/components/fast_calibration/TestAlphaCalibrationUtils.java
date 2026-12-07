package org.eqasim.core.components.fast_calibration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Map;

import org.eqasim.core.components.fast_calibration.AlphaCalibrationUtils.LegFilterResult;
import org.junit.Test;
import org.matsim.api.core.v01.population.Leg;
import org.matsim.api.core.v01.population.PlanElement;
import org.matsim.core.population.PopulationUtils;
import org.matsim.core.config.Config;
import org.matsim.core.config.ConfigUtils;

public class TestAlphaCalibrationUtils {
    @Test
    public void testParseTripsPerDayKeepsColonsInModeNames() {
        Map<String, Double> trips = AlphaCalibrationUtils.parseTripsPerDay(" sharing_publibike : 5629 , mode:with:colons:10.5");
        assertEquals(2, trips.size());
        assertEquals(5629.0, trips.get("sharing_publibike"), 1e-9);
        assertEquals(10.5, trips.get("mode:with:colons"), 1e-9);
    }

    @Test
    public void testParseTripsPerDayEmpty() {
        assertTrue(AlphaCalibrationUtils.parseTripsPerDay("").isEmpty());
        assertTrue(AlphaCalibrationUtils.parseTripsPerDay(null).isEmpty());
    }

    @Test
    public void testParseTripsPerDayRejectsMalformedValues() {
        assertThrows(IllegalArgumentException.class, () -> AlphaCalibrationUtils.parseTripsPerDay("sharing_publibike"));
        assertThrows(IllegalArgumentException.class, () -> AlphaCalibrationUtils.parseTripsPerDay(":5"));
        assertThrows(IllegalArgumentException.class, () -> AlphaCalibrationUtils.parseTripsPerDay("bike:0"));
    }

    @Test
    public void testTargetShareFromTripsScalesToTheSample() {
        // 5629 rides per day in the full population are 562.9 rides in a 10% sample
        assertEquals(562.9 / 500_000.0, AlphaCalibrationUtils.targetShareFromTrips(5629.0, 0.1, 500_000), 1e-12);
        assertThrows(IllegalStateException.class, () -> AlphaCalibrationUtils.targetShareFromTrips(5629.0, 0.1, 0));
    }

    @Test
    public void testConfigReadsTripsPerDay() {
        Config config = ConfigUtils.createConfig();
        AlphaCalibratorConfig calibration = AlphaCalibratorConfig.getOrCreate(config);
        calibration.setTripsPerDay("sharing_publibike:5629");
        assertEquals(Map.of("sharing_publibike", 5629.0), calibration.getTripsPerDayMap());
        assertThrows(IllegalArgumentException.class, () -> calibration.setTripsPerDay("sharing_publibike"));
    }

    private static Leg leg(String mode, Double departure, Double travelTime) {
        Leg leg = PopulationUtils.createLeg(mode);
        if (departure != null) {
            leg.setDepartureTime(departure);
        }
        if (travelTime != null) {
            leg.setTravelTime(travelTime);
        }
        return leg;
    }

    private static LegFilterResult filter(List<PlanElement> elements) {
        // the dataset_v1 definition: departure 06:00-22:00, at most 30 minutes
        return AlphaCalibrationUtils.filterLeg(elements, "publibike", 6 * 3600.0, 22 * 3600.0, 1800.0);
    }

    @Test
    public void testFilterLegUsesTheLegOfTheGivenMode() {
        // the walk to the station departs before 06:00, the bike leg after
        Leg access = leg("walk", 6 * 3600.0 - 120.0, 300.0);
        assertEquals(LegFilterResult.KEPT, filter(List.of(access, leg("publibike", 6 * 3600.0 + 180.0, 600.0))));
    }

    @Test
    public void testFilterLegDepartureWindow() {
        assertEquals(LegFilterResult.KEPT, filter(List.of(leg("publibike", 6 * 3600.0, 600.0))));
        assertEquals(LegFilterResult.DROPPED, filter(List.of(leg("publibike", 6 * 3600.0 - 1.0, 600.0))));
        assertEquals(LegFilterResult.DROPPED, filter(List.of(leg("publibike", 22 * 3600.0, 600.0))));
        assertEquals(LegFilterResult.KEPT, filter(List.of(leg("publibike", 22 * 3600.0 - 1.0, 600.0))));
    }

    @Test
    public void testFilterLegTravelTime() {
        assertEquals(LegFilterResult.KEPT, filter(List.of(leg("publibike", 8 * 3600.0, 1800.0))));
        assertEquals(LegFilterResult.DROPPED, filter(List.of(leg("publibike", 8 * 3600.0, 1801.0))));
        assertEquals(LegFilterResult.DROPPED, filter(List.of(leg("publibike", 8 * 3600.0, 0.0))));
    }

    @Test
    public void testFilterLegWithoutTiming() {
        assertEquals(LegFilterResult.NO_TIMING, filter(List.of(leg("publibike", null, 600.0))));
        assertEquals(LegFilterResult.NO_TIMING, filter(List.of(leg("publibike", 8 * 3600.0, null))));
        assertEquals(LegFilterResult.NO_TIMING, filter(List.of(leg("walk", 8 * 3600.0, 600.0))));
    }

    @Test
    public void testConfigReadsTheCountFilter() {
        Config config = ConfigUtils.createConfig();
        AlphaCalibratorConfig calibration = AlphaCalibratorConfig.getOrCreate(config);
        assertEquals("", calibration.getTripsPerDayLegMode());
        assertEquals(Double.POSITIVE_INFINITY, calibration.getTripsPerDayMaxLegTravelTime(), 0.0);
        calibration.setTripsPerDayLegMode(" publibike ");
        calibration.setTripsPerDayLatestDeparture(79200.0);
        assertEquals("publibike", calibration.getTripsPerDayLegMode());
        assertEquals(79200.0, calibration.getTripsPerDayLatestDeparture(), 0.0);
    }
}
