package dev.vibeloader.prism;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public record PrismInstallation(
        Path rootDirectory,
        Path instanceDirectory,
        Path gameDirectory,
        Path assetsDirectory,
        Path accountsFile
) {
    public static PrismInstallation locate(Path searchRoot, String instanceName) throws IOException {
        try (Stream<Path> stream = Files.list(searchRoot)) {
            Path prismRoot = stream
                    .filter(Files::isDirectory)
                    .filter(path -> Files.exists(path.resolve("prismlauncher.exe")))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .findFirst()
                    .orElseThrow(() -> new IOException("No PrismLauncher installation found under " + searchRoot));

            Path instanceDirectory = prismRoot.resolve("instances").resolve(instanceName);
            Path gameDirectory = instanceDirectory.resolve("minecraft");
            Path assetsDirectory = prismRoot.resolve("assets");
            Path accountsFile = prismRoot.resolve("accounts.json");

            List<Path> requiredPaths = List.of(instanceDirectory, assetsDirectory, accountsFile);
            for (Path path : requiredPaths) {
                if (!Files.exists(path)) {
                    throw new IOException("Required Prism path is missing: " + path);
                }
            }

            Files.createDirectories(gameDirectory);
            return new PrismInstallation(prismRoot, instanceDirectory, gameDirectory, assetsDirectory, accountsFile);
        }
    }
}
