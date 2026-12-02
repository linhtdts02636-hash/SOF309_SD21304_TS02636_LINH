package support;

import java.io.InputStream;
import java.util.Properties;

/**
 * Central configuration for the UI tests. No test logic lives here so that
 * URLs, timeouts and credentials can be changed in one place.
 */
public final class TestConfig {

    private static final String DEFAULT_FE = "http://localhost:5500";
    private static final String DEFAULT_BE = "http://localhost:8080/devclimb-backend/api/v1";
    private static final String CREDENTIALS_FILE = "/ui-test-credentials.properties";

    private TestConfig() {
    }

    /** Frontend base URL; override with -Dfe.baseUrl or FE_BASE_URL. */
    public static String feBaseUrl() {
        String value = System.getProperty("fe.baseUrl");
        if (isBlank(value)) {
            value = System.getenv("FE_BASE_URL");
        }
        return isBlank(value) ? DEFAULT_FE : stripTrailingSlash(value);
    }

    /** Backend base URL; override with -Dbe.baseUrl or BE_BASE_URL. */
    public static String beBaseUrl() {
        String value = System.getProperty("be.baseUrl");
        if (isBlank(value)) {
            value = System.getenv("BE_BASE_URL");
        }
        return isBlank(value) ? DEFAULT_BE : stripTrailingSlash(value);
    }

    /** Explicit wait used by all page objects. */
    public static long waitTimeout() {
        return 15;
    }

    /** Directory for failure screenshots; override with -Dscreenshot.dir. */
    public static String screenshotDir() {
        String value = System.getProperty("screenshot.dir");
        return isBlank(value) ? "screenshots" : value;
    }

    /** UI tests run headless only in CI so local debugging keeps a visible browser. */
    public static boolean isCi() {
        String ci = System.getenv("CI");
        return ci != null && !ci.isEmpty() && !"false".equalsIgnoreCase(ci);
    }

    /**
     * Admin credentials follow the order: system property, environment variable,
     * then the local gitignored properties file.
     */
    public static String adminEmail() {
        return adminValue("admin.email", "UI_ADMIN_EMAIL", "admin.email");
    }

    public static String adminPassword() {
        return adminValue("admin.password", "UI_ADMIN_PASSWORD", "admin.password");
    }

    private static String adminValue(String sysProp, String envName, String fileKey) {
        String value = System.getProperty(sysProp);
        if (isBlank(value)) {
            value = System.getenv(envName);
        }
        if (!isBlank(value)) {
            return value;
        }

        Properties properties = new Properties();
        try (InputStream in = TestConfig.class.getResourceAsStream(CREDENTIALS_FILE)) {
            if (in == null) {
                throw new IllegalStateException(
                        "Missing " + CREDENTIALS_FILE + " and no " + sysProp + "/" + envName + " provided.");
            }
            properties.load(in);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot read " + CREDENTIALS_FILE, e);
        }

        String fromFile = properties.getProperty(fileKey);
        if (isBlank(fromFile)) {
            throw new IllegalStateException("Credential " + fileKey + " is empty.");
        }
        return fromFile.trim();
    }

    private static String stripTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
