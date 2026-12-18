package com.storageforecast;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ForecastServiceTest {
    @Test
    void generatesTwelveMonthlyRows() {
        List<ForecastRow> rows = ForecastService.createForecast(1_000, 0.05);
        assertEquals(12, rows.size());
        assertEquals(1_050.0, rows.get(0).sizeBytes(), 0.001);
        assertEquals(12, rows.get(11).month());
    }

    @Test
    void zeroGrowthKeepsSizeConstant() {
        List<ForecastRow> rows = ForecastService.createForecast(2_000, 0.0);
        assertEquals(2_000.0, rows.get(11).sizeBytes(), 0.001);
    }

    @Test
    void rejectsNegativeGrowth() {
        assertThrows(IllegalArgumentException.class,
                () -> ForecastService.createForecast(1_000, -0.01));
    }
}
