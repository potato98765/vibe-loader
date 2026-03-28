package dev.vibeloader.runtime;

import dev.vibeloader.api.event.EventListener;
import dev.vibeloader.api.event.GameStartingEvent;
import dev.vibeloader.api.event.GameStartedEvent;
import dev.vibeloader.api.event.GameStoppingEvent;
import dev.vibeloader.api.event.GameTickEvent;
import dev.vibeloader.api.event.LoaderReadyEvent;
import dev.vibeloader.api.event.VibeEvent;
import dev.vibeloader.api.hook.LoaderHooks;

public final class DefaultLoaderHooks implements LoaderHooks {
    private final SimpleEventBus eventBus = new SimpleEventBus();

    @Override
    public void onLoaderReady(EventListener<LoaderReadyEvent> listener) {
        eventBus.subscribe(LoaderReadyEvent.class, listener);
    }

    @Override
    public void onGameStarting(EventListener<GameStartingEvent> listener) {
        eventBus.subscribe(GameStartingEvent.class, listener);
    }

    @Override
    public void onGameStarted(EventListener<GameStartedEvent> listener) {
        eventBus.subscribe(GameStartedEvent.class, listener);
    }

    @Override
    public void onGameTick(EventListener<GameTickEvent> listener) {
        eventBus.subscribe(GameTickEvent.class, listener);
    }

    @Override
    public void onGameStopping(EventListener<GameStoppingEvent> listener) {
        eventBus.subscribe(GameStoppingEvent.class, listener);
    }

    public void fire(VibeEvent event) {
        eventBus.publish(event);
    }
}