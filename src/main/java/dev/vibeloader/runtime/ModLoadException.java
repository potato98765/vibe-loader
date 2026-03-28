package dev.vibeloader.runtime;

public final class ModLoadException extends Exception {
    public ModLoadException(String message) {
        super(message);
    }

    public ModLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}

