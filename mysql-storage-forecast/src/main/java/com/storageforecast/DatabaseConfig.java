package com.storageforecast;

public record DatabaseConfig(String host, String port, String database, String user, String password) {
    public static DatabaseConfig fromEnvironment() {
        return new DatabaseConfig(
                env("MYSQL_HOST", "localhost"),
                env("MYSQL_PORT", "3306"),
                required("MYSQL_DATABASE"),
                required("MYSQL_USER"),
                System.getenv().getOrDefault("MYSQL_PASSWORD", ""));
    }

    private static String required(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(key + " environment variable is required.");
        }
        return value;
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }

    public String jdbcUrl() {
        return "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }
}
