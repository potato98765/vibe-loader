package dev.vibeloader.runtime;

public record ModMetadata(
        String id,
        String name,
        String version,
        String entrypoint,
        String description
) {
}

