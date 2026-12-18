package com.storageforecast;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MySqlStorageRepository {
    private static final String SIZE_QUERY =
            "SELECT COALESCE(SUM(data_length + index_length), 0) AS total_bytes "
          + "FROM information_schema.tables WHERE table_schema = ?";

    private final DatabaseConfig config;

    public MySqlStorageRepository(DatabaseConfig config) {
        this.config = config;
    }

    public long getTotalSizeBytes() throws SQLException {
        try (Connection connection = DriverManager.getConnection(
                    config.jdbcUrl(), config.user(), config.password());
             PreparedStatement statement = connection.prepareStatement(SIZE_QUERY)) {
            statement.setString(1, config.database());
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getLong("total_bytes") : 0L;
            }
        }
    }
}
