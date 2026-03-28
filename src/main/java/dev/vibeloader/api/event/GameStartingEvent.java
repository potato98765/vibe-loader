package dev.vibeloader.api.event;

import java.time.Instant;

public record GameStartingEvent(Instant startedAt) implements VibeEvent {
}

