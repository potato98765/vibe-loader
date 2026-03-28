package dev.vibeloader.api;

public interface VibeMod {
    default void onRegisterContent(VibeContext context) throws Exception {
    }

    default void onLoad(VibeContext context) throws Exception {
    }
}
