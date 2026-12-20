package university.management.system.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Loads application database configuration from config/db.properties with environment overrides.
 */
public final class AppConfig {
    private static final Properties PROPS = new Properties();
    private static final Path CONFIG_PATH = Paths.get("config", "db.properties");

    static {
        if (Files.exists(CONFIG_PATH)) {
            try (InputStream in = Files.newInputStream(CONFIG_PATH)) {
                PROPS.load(in);
            } catch (IOException ignored) {
                // Fall back to safe defaults
            }
        }
    }

    private AppConfig() {
    }

    public static String getMode() {
        return get("UMS_DB_MODE", "db.mode", "local").trim().toLowerCase();
    }

    public static boolean isMySqlMode() {
        return "mysql".equals(getMode());
    }

    public static String getDataDir() {
        return get("UMS_DATA_DIR", "local.data.dir", "data").trim();
    }

    public static String getJdbcUrl() {
        return get("UMS_DB_URL", "mysql.url", "jdbc:mysql://localhost:3306/universitymanagement?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    }

    public static String getDbUser() {
        return get("UMS_DB_USER", "mysql.username", "root");
    }

    public static String getDbPassword() {
        return get("UMS_DB_PASSWORD", "mysql.password", "");
    }

    private static String get(String envKey, String propKey, String defaultValue) {
        String env = System.getenv(envKey);
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        String sys = System.getProperty(propKey);
        if (sys != null && !sys.trim().isEmpty()) {
            return sys.trim();
        }
        String val = PROPS.getProperty(propKey);
        if (val != null && !val.trim().isEmpty()) {
            return val.trim();
        }
        return defaultValue;
    }
}
