package com.acel.webdev2;

import org.springframework.test.context.DynamicPropertyRegistry;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Week16MySqlTestSupport {

    private static final Pattern TEST_DATABASE_URL =
            Pattern.compile("^jdbc:mysql://[^/]+/([^?;]+)(?:[?;].*)?$");
    private static final String READER_TEST_PASSWORD = "Reader-test-" + UUID.randomUUID();
    private static final String MANAGER_TEST_PASSWORD = "Manager-test-" + UUID.randomUUID();

    private Week16MySqlTestSupport() {
    }

    public static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", Week16MySqlTestSupport::requiredTestDatabaseUrl);
        registry.add("spring.datasource.username", () -> required("WEEK16_TEST_DB_USERNAME"));
        registry.add("spring.datasource.password", () -> required("WEEK16_TEST_DB_PASSWORD"));
        registry.add("app.security.reader.username", () -> "week16-reader-test");
        registry.add("app.security.reader.password", () -> READER_TEST_PASSWORD);
        registry.add("app.security.manager.username", () -> "week16-manager-test");
        registry.add("app.security.manager.password", () -> MANAGER_TEST_PASSWORD);
    }

    static String requiredTestDatabaseUrl() {
        String url = required("WEEK16_TEST_DB_URL");
        Matcher matcher = TEST_DATABASE_URL.matcher(url);
        if (!matcher.matches() || !"toolshare_week16_test".equals(matcher.group(1))) {
            throw new IllegalStateException(
                    "WEEK16_TEST_DB_URL must target the dedicated toolshare_week16_test database.");
        }
        return url;
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(name + " must be configured to run MySQL integration tests.");
        }
        return value;
    }
}
