package com.storageforecast;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1 || args.length > 2) {
            usage();
            System.exit(1);
        }

        final double growthPercent;
        try {
            growthPercent = Double.parseDouble(args[0]);
            if (!Double.isFinite(growthPercent) || growthPercent < 0) {
                throw new NumberFormatException("Growth percentage must be non-negative.");
            }
        } catch (NumberFormatException ex) {
            System.err.println("Invalid growth percentage: " + ex.getMessage());
            usage();
            System.exit(1);
            return;
        }

        boolean save = args.length == 2 && "--output".equals(args[1]);
        if (args.length == 2 && !save) {
            usage();
            System.exit(1);
        }

        try {
            DatabaseConfig config = DatabaseConfig.fromEnvironment();
            long currentBytes = new MySqlStorageRepository(config).getTotalSizeBytes();
            List<ForecastRow> rows = ForecastService.createForecast(currentBytes, growthPercent / 100.0);
            String report = ForecastFormatter.format(config.database(), currentBytes, growthPercent, rows);
            System.out.print(report);
            if (save) {
                Files.writeString(Path.of("forecast.txt"), report);
                System.out.println("\nForecast saved to forecast.txt");
            }
        } catch (IllegalArgumentException ex) {
            System.err.println("Configuration error: " + ex.getMessage());
            System.exit(1);
        } catch (SQLException ex) {
            System.err.println("Database error: " + ex.getMessage());
            System.err.println("Check MySQL is running and the configured user has metadata access.");
            System.exit(2);
        } catch (IOException ex) {
            System.err.println("Could not write forecast.txt: " + ex.getMessage());
            System.exit(3);
        }
    }

    private static void usage() {
        System.err.println("Usage: java -jar mysql-storage-forecast-1.0.0.jar <growth-percent> [--output]");
        System.err.println("Set MYSQL_HOST, MYSQL_PORT, MYSQL_DATABASE, MYSQL_USER and MYSQL_PASSWORD.");
    }
}
