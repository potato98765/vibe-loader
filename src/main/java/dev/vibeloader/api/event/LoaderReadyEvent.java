package dev.vibeloader.api.event;

import java.time.Instant;
import java.util.List;

public record LoaderReadyEvent(Instant readyAt, List<String> modIds) implements VibeEvent {
    public LoaderReadyEvent {
        modIds = List.copyOf(modIds);
    }
}

