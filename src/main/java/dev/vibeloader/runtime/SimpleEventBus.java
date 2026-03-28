package dev.vibeloader.runtime;

import dev.vibeloader.api.event.EventListener;
import dev.vibeloader.api.event.VibeEvent;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class SimpleEventBus {
    private final Map<Class<? extends VibeEvent>, CopyOnWriteArrayList<EventListener<? extends VibeEvent>>> listeners =
            new ConcurrentHashMap<>();

    public <T extends VibeEvent> void subscribe(Class<T> eventType, EventListener<T> listener) {
        listeners.computeIfAbsent(eventType, ignored -> new CopyOnWriteArrayList<>()).add(listener);
    }

    public <T extends VibeEvent> void publish(T event) {
        List<EventListener<? extends VibeEvent>> eventListeners = listeners.getOrDefault(event.getClass(), new CopyOnWriteArrayList<>());
        for (EventListener<? extends VibeEvent> rawListener : eventListeners) {
            @SuppressWarnings("unchecked")
            EventListener<T> listener = (EventListener<T>) rawListener;
            listener.onEvent(event);
        }
    }
}

