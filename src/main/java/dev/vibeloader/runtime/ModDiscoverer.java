package dev.vibeloader.runtime;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public final class ModDiscoverer {
    private final ModDescriptorReader descriptorReader = new ModDescriptorReader();

    public List<DiscoveredMod> discover(Path modsDirectory, System.Logger logger) throws IOException {
        Files.createDirectories(modsDirectory);

        List<DiscoveredMod> discoveredMods = new ArrayList<>();
        try (Stream<Path> pathStream = Files.list(modsDirectory)) {
            pathStream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".jar"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .forEach(path -> readDescriptor(path, logger, discoveredMods));
        }

        logger.log(System.Logger.Level.INFO, "Found {0} mod jar(s) in {1}", discoveredMods.size(), modsDirectory);
        return List.copyOf(discoveredMods);
    }

    private void readDescriptor(Path path, System.Logger logger, List<DiscoveredMod> discoveredMods) {
        try {
            ModMetadata metadata = descriptorReader.read(path);
            discoveredMods.add(new DiscoveredMod(path, metadata));
        } catch (ModLoadException exception) {
            logger.log(System.Logger.Level.WARNING, "Skipping {0}: {1}", path.getFileName(), exception.getMessage());
        }
    }
}

