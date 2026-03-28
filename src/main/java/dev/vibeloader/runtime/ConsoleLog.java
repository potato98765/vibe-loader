package dev.vibeloader.runtime;

public final class ConsoleLog {
    private static final String PREFIX = "[VibeLoader] ";

    private ConsoleLog() {
    }

    public static void info(String message) {
        System.out.println(PREFIX + message);
    }

    public static void error(String message, Throwable throwable) {
        System.err.println(PREFIX + message);
        throwable.printStackTrace(System.err);
    }
}