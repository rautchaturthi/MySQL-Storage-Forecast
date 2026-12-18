package com.storageforecast;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Locale;

public final class ForecastFormatter {
    private ForecastFormatter() { }

    public static String format(String database, long currentBytes, double growthPercent,
                                List<ForecastRow> rows) {
        DecimalFormat number = new DecimalFormat("#,##0.00");
        StringBuilder out = new StringBuilder();
        out.append("MYSQL STORAGE FORECAST\n")
           .append("Database       : ").append(database).append('\n')
           .append("Current size   : ").append(number.format(currentBytes / 1048576.0)).append(" MB\n")
           .append("Monthly growth : ").append(String.format(Locale.ROOT, "%.2f%%", growthPercent))
           .append("\n\n");
        out.append(String.format("%-10s | %-18s | %-18s%n", "Month", "Size (MB)", "Size (GB)"));
        out.append("-----------+--------------------+--------------------\n");
        for (ForecastRow row : rows) {
            double mb = row.sizeBytes() / 1048576.0;
            double gb = row.sizeBytes() / 1073741824.0;
            out.append(String.format(Locale.ROOT, "%-10d | %-18s | %-18s%n",
                    row.month(), number.format(mb), number.format(gb)));
        }
        return out.toString();
    }
}
