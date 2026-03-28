package dev.vibeloader.runtime;

import dev.vibeloader.api.event.GameStartingEvent;
import dev.vibeloader.api.event.GameStartedEvent;
import dev.vibeloader.api.event.GameStoppingEvent;
import dev.vibeloader.api.event.GameTickEvent;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Instant;

public final class MinecraftMonitor implements AutoCloseable {
    private final DefaultLoaderHooks hooks;
    private final System.Logger logger;
    private volatile boolean running = true;
    private Thread thread;

    public MinecraftMonitor(DefaultLoaderHooks hooks, System.Logger logger) {
        this.hooks = hooks;
        this.logger = logger;
    }

    public void start() {
        if (thread != null) {
            return;
        }

        thread = Thread.ofPlatform()
                .daemon()
                .name("VibeLoader-MinecraftMonitor")
                .start(this::run);
    }

    private void run() {
        boolean instanceDetected = false;
        boolean gameStarted = false;
        boolean gameStopped = false;
        boolean hasSeenRunningTrue = false;
        long lastTick = 0L;

        try {
            Class<?> minecraftClass = Class.forName("net.minecraft.client.Minecraft");
            Method getInstanceMethod = minecraftClass.getMethod("getInstance");
            Method isGameLoadFinishedMethod = minecraftClass.getMethod("isGameLoadFinished");
            Method isRunningMethod = minecraftClass.getMethod("isRunning");
            Field clientTickCountField = minecraftClass.getDeclaredField("clientTickCount");
            clientTickCountField.setAccessible(true);

            while (running) {
                Object minecraft = getInstanceMethod.invoke(null);
                if (minecraft != null) {
                    if (!instanceDetected) {
                        hooks.fire(new GameStartingEvent(Instant.now()));
                        instanceDetected = true;
                    }

                    boolean minecraftRunning = (boolean) isRunningMethod.invoke(minecraft);
                    if (minecraftRunning) {
                        hasSeenRunningTrue = true;
                    }

                    if ((boolean) isGameLoadFinishedMethod.invoke(minecraft) && !gameStarted) {
                        hooks.fire(new GameStartedEvent(Instant.now()));
                        gameStarted = true;
                    }

                    long currentTick = clientTickCountField.getLong(minecraft);
                    while (currentTick > lastTick) {
                        lastTick++;
                        hooks.fire(new GameTickEvent(lastTick, Instant.now()));
                    }

                    if (!minecraftRunning && hasSeenRunningTrue && !gameStopped) {
                        hooks.fire(new GameStoppingEvent(Instant.now()));
                        gameStopped = true;
                        break;
                    }
                }

                Thread.sleep(50L);
            }
        } catch (ClassNotFoundException exception) {
            logger.log(System.Logger.Level.ERROR, "Minecraft classes were not present on the runtime classpath.", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (Exception exception) {
            logger.log(System.Logger.Level.ERROR, "Minecraft monitor failed.", exception);
        }
    }

    @Override
    public void close() {
        running = false;
        if (thread != null) {
            thread.interrupt();
        }
    }
}
