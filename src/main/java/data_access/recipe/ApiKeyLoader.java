package data_access.recipe;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Reads the Spoonacular key from a local .env file.
public final class ApiKeyLoader {

    private static final String ENV_FILE = ".env";
    private static final String KEY_NAME = "SPOONACULAR_API_KEY";

    private ApiKeyLoader() {
    }

    public static String spoonacularKey() {
        final String fromFile = readFromEnvFile();
        if (fromFile != null && !fromFile.isBlank()) {
            return fromFile;
        }

        final String fromEnvironment = System.getenv(KEY_NAME);
        if (fromEnvironment != null && !fromEnvironment.isBlank()) {
            return fromEnvironment;
        }

        // Returning blank rather than throwing keeps the app launchable without a
        // key. The recipe data access reports the missing key through the use
        // case instead, so only the recipe feature is affected.
        return "";
    }

    private static String readFromEnvFile() {
        final Path path = Path.of(ENV_FILE);
        if (!Files.exists(path)) {
            return null;
        }

        try {
            final List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                final String trimmed = line.trim();
                if (trimmed.startsWith(KEY_NAME + "=")) {
                    return trimmed.substring(KEY_NAME.length() + 1).trim();
                }
            }
        }
        catch (IOException exception) {
            return null;
        }
        return null;
    }
}