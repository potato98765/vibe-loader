package dev.vibeloader.api.hook;

import dev.vibeloader.api.event.EventListener;
import dev.vibeloader.api.event.GameStartingEvent;
import dev.vibeloader.api.event.GameStartedEvent;
import dev.vibeloader.api.event.GameStoppingEvent;
import dev.vibeloader.api.event.GameTickEvent;
import dev.vibeloader.api.event.LoaderReadyEvent;

public interface LoaderHooks {
    void onLoaderReady(EventListener<LoaderReadyEvent> listener);

    void onGameStarting(EventListener<GameStartingEvent> listener);

    void onGameStarted(EventListener<GameStartedEvent> listener);

    void onGameTick(EventListener<GameTickEvent> listener);

    void onGameStopping(EventListener<GameStoppingEvent> listener);
}