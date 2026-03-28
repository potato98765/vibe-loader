package dev.vibeloader.api.event;

import java.time.Instant;

public record GameStoppingEvent(Instant stoppedAt) implements VibeEvent {
}

