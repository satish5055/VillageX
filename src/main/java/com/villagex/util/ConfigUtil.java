package com.villagex.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Resolves runtime configuration from JVM system properties, environment variables,
 * and optional local .env files without hardcoding secrets in source code.
 */
public final class ConfigUtil {

    private static volatile Map<String, String> dotenvCache;
    private static volatile Path extraEnvPath;

    private ConfigUtil() {
    }

    public static synchronized void registerExtraEnvPath(Path path) {
        extraEnvPath = path;
        dotenvCache = null;
    }

    public static String get(String key) {
        return get(key, null);
    }

    public static String get(String key, String defaultValue) {
        if (key == null || key.isBlank()) {
            return defaultValue;
        }
        String sys = System.getProperty(key);
        if (sys != null && !sys.isBlank()) {
            return sys.trim();
        }
        String env = System.getenv(key);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        String fileVal = getDotenvValues().get(key);
        if (fileVal != null && !fileVal.isBlank()) {
            return fileVal.trim();
        }
        return defaultValue;
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String val = get(key);
        if (val == null) {
            return defaultValue;
        }
        return "true".equalsIgnoreCase(val) || "1".equals(val) || "yes".equalsIgnoreCase(val);
    }

    public static int getInt(String key, int defaultValue) {
        String val = get(key);
        if (val == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    static synchronized void clearCache() {
        dotenvCache = null;
    }

    private static Map<String, String> getDotenvValues() {
        Map<String, String> cached = dotenvCache;
        if (cached != null) {
            return cached;
        }
        synchronized (ConfigUtil.class) {
            if (dotenvCache != null) {
                return dotenvCache;
            }
            Map<String, String> loaded = new HashMap<>();
            java.util.ArrayList<Path> candidates = new java.util.ArrayList<>(List.of(
                    Paths.get(System.getProperty("user.home", ""), ".villagex", ".env"),
                    Paths.get(System.getProperty("catalina.base", ""), "conf", "villagex.env"),
                    Paths.get(".env")
            ));
            if (extraEnvPath != null) {
                candidates.add(extraEnvPath);
            }
            for (Path candidate : candidates) {
                if (candidate != null && Files.isRegularFile(candidate)) {
                    loadEnvFile(candidate, loaded);
                }
            }
            dotenvCache = Collections.unmodifiableMap(loaded);
            return dotenvCache;
        }
    }

    private static void loadEnvFile(Path path, Map<String, String> target) {
        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eq = line.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String k = line.substring(0, eq).trim();
                String v = line.substring(eq + 1).trim();
                if ((v.startsWith("\"") && v.endsWith("\"") && v.length() >= 2)
                        || (v.startsWith("'") && v.endsWith("'") && v.length() >= 2)) {
                    v = v.substring(1, v.length() - 1);
                }
                if (!k.isEmpty()) {
                    target.put(k, v);
                }
            }
        } catch (IOException ignored) {
            // Best-effort read of optional local .env file
        }
    }
}
