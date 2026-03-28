package dev.vibeloader;

import java.nio.file.Path;

public final class VibeLoaderLauncher {
    private VibeLoaderLauncher() {
    }

    public static void main(String[] args) {
        try {
            Path gameDirectory = Path.of(System.getProperty("user.dir"));
            new VibeLoader(gameDirectory).boot();
        } catch (Exception exception) {
            System.getLogger(VibeLoaderLauncher.class.getName())
                    .log(System.Logger.Level.ERROR, "Vibe Loader failed to start.", exception);
            System.exit(1);
        }
    }
}

