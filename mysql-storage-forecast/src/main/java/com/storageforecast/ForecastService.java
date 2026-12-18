package com.storageforecast;

import java.util.ArrayList;
import java.util.List;

public final class ForecastService {
    private ForecastService() { }

    public static List<ForecastRow> createForecast(long currentBytes, double monthlyGrowthRate) {
        if (currentBytes < 0) throw new IllegalArgumentException("Current size cannot be negative.");
        if (!Double.isFinite(monthlyGrowthRate) || monthlyGrowthRate < 0) {
            throw new IllegalArgumentException("Growth rate must be finite and non-negative.");
        }

        List<ForecastRow> forecast = new ArrayList<>(12);
        double projectedSize = currentBytes;
        for (int month = 1; month <= 12; month++) {
            projectedSize *= (1.0 + monthlyGrowthRate);
            forecast.add(new ForecastRow(month, projectedSize));
        }
        return List.copyOf(forecast);
    }
}
