package dev.vibeloader.prism;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PrismAccountReader {
    private static final Pattern PLAYER_NAME_PATTERN = Pattern.compile(
            "\\\"profile\\\"\\s*:\\s*\\{.*?\\\"name\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"",
            Pattern.DOTALL
    );
    private static final Pattern PROFILE_ID_PATTERN = Pattern.compile(
            "\\\"profile\\\"\\s*:\\s*\\{.*?\\\"id\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"",
            Pattern.DOTALL
    );
    private static final Pattern ACCESS_TOKEN_PATTERN = Pattern.compile(
            "\\\"ygg\\\"\\s*:\\s*\\{.*?\\\"token\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"",
            Pattern.DOTALL
    );

    public PrismAccount readActiveAccount(Path accountsPath) throws IOException {
        String content = Files.readString(accountsPath);
        if (!content.contains("\"active\": true")) {
            throw new IOException("No active Prism account was found in " + accountsPath);
        }

        return new PrismAccount(
                extract(content, PLAYER_NAME_PATTERN, "player name"),
                extract(content, PROFILE_ID_PATTERN, "profile id"),
                extract(content, ACCESS_TOKEN_PATTERN, "access token")
        );
    }

    private static String extract(String content, Pattern pattern, String label) throws IOException {
        Matcher matcher = pattern.matcher(content);
        if (!matcher.find()) {
            throw new IOException("Failed to read Prism " + label + " from accounts.json");
        }
        return matcher.group(1);
    }
}
