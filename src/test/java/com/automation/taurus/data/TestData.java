package com.automation.taurus.data;

import com.automation.core.config.ConfigData;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Typed access to {@code JSON_DATA_FILE_PATH} (default {@code test_data/data.json}).
 * <p>
 * Tests and flows ask for business data ({@link #validUser()}, {@link #searchTableName()}…)
 * instead of hard-coding literals.
 * </p>
 */
public final class TestData {

    private static final JsonNode ROOT = load();

    private TestData() {
        // Utility class — prevent instantiation
    }

    public static UserCredentials validUser() {
        return user("valid");
    }

    public static UserCredentials invalidUser() {
        return user("invalid");
    }

    public static int serverDataSet() {
        return required("serverDataSet").asInt();
    }

    public static String searchTableName() {
        return required("search", "tableName").asText();
    }

    public static int searchMinimumResults() {
        return required("search", "minimumResults").asInt();
    }

    // ═══════════════════════ INTERNAL ═══════════════════════

    private static UserCredentials user(String key) {
        return new UserCredentials(
                required("users", key, "username").asText(),
                required("users", key, "password").asText());
    }

    private static JsonNode required(String... path) {
        JsonNode node = ROOT;
        for (String key : path) {
            node = node.path(key);
        }
        if (node.isMissingNode() || node.isNull()) {
            throw new IllegalStateException("Missing test data '" + String.join(".", path)
                    + "' in " + ConfigData.JSON_DATA_FILE_PATH);
        }
        return node;
    }

    private static JsonNode load() {
        try {
            return new ObjectMapper().readTree(new File(ConfigData.JSON_DATA_FILE_PATH));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read test data file " + ConfigData.JSON_DATA_FILE_PATH, e);
        }
    }
}
