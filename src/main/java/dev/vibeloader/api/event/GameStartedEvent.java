package dev.vibeloader.api.event;

import java.time.Instant;

public record GameStartedEvent(Instant startedAt) implements VibeEvent {
}