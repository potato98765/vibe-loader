package dev.vibeloader.api.event;

import java.time.Instant;

public record GameTickEvent(long tick, Instant happenedAt) implements VibeEvent {
}

