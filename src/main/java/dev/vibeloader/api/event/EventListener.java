package dev.vibeloader.api.event;

@FunctionalInterface
public interface EventListener<T extends VibeEvent> {
    void onEvent(T event);
}

