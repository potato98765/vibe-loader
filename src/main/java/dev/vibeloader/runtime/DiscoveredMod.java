package dev.vibeloader.runtime;

import java.nio.file.Path;

public record DiscoveredMod(Path jarPath, ModMetadata metadata) {
}

