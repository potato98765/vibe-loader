package dev.vibeloader;

import dev.vibeloader.api.VibeContext;
import dev.vibeloader.api.event.GameStartingEvent;
import dev.vibeloader.api.event.GameStartedEvent;
import dev.vibeloader.api.event.GameStoppingEvent;
import dev.vibeloader.api.event.GameTickEvent;
import dev.vibeloader.api.event.LoaderReadyEvent;
import dev.vibeloader.runtime.ConsoleLog;
import dev.vibeloader.runtime.DefaultLoaderHooks;
import dev.vibeloader.runtime.DefaultVibeContext;
import dev.vibeloader.runtime.DiscoveredMod;
import dev.vibeloader.runtime.LoadedMod;
import dev.vibeloader.runtime.MinecraftContentRegistry;
import dev.vibeloader.runtime.MinecraftMonitor;
import dev.vibeloader.runtime.MinecraftRegistryScope;
import dev.vibeloader.runtime.ModDiscoverer;
import dev.vibeloader.runtime.ModLoadException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class VibeLoader implements AutoCloseable {
    private final Path gameDirectory;
    private final Path modsDirectory;
    private final System.Logger logger = System.getLogger(VibeLoader.class.getName());
    private final ModDiscoverer modDiscoverer = new ModDiscoverer();
    private final DefaultLoaderHooks hooks = new DefaultLoaderHooks();
    private final List<LoadedModEntry> loadedMods = new ArrayList<>();
    private MinecraftMonitor monitor;
    private boolean initialized;

    public VibeLoader(Path gameDirectory) {
        this.gameDirectory = gameDirectory;
        this.modsDirectory = gameDirectory.resolve("mods");
    }

    public void initialize() throws Exception {
        if (initialized) {
            return;
        }

        ConsoleLog.info("Starting Vibe Loader in " + gameDirectory.toAbsolutePath());
        List<DiscoveredMod> discoveredMods = modDiscoverer.discover(modsDirectory, logger);
        Set<String> seenIds = new HashSet<>();

        registerInternalDebugHooks();

        try {
            for (DiscoveredMod discoveredMod : discoveredMods) {
                String modId = discoveredMod.metadata().id();
                if (!seenIds.add(modId)) {
                    throw new ModLoadException("Duplicate mod id '" + modId + "' found in " + discoveredMod.jarPath());
                }

                LoadedMod loadedMod = LoadedMod.load(discoveredMod, VibeLoader.class.getClassLoader());
                MinecraftContentRegistry contentRegistry = new MinecraftContentRegistry(modId);
                VibeContext context = new DefaultVibeContext(
                        modId,
                        gameDirectory,
                        modsDirectory,
                        logger,
                        hooks,
                        contentRegistry
                );

                loadedMods.add(new LoadedModEntry(loadedMod, context, contentRegistry));
                ConsoleLog.info("Discovered mod " + modId + " (" + discoveredMod.metadata().version() + ")");
            }

            try (MinecraftRegistryScope registryScope = MinecraftRegistryScope.open()) {
                for (LoadedModEntry loadedMod : loadedMods) {
                    ConsoleLog.info("Registering content for mod " + loadedMod.loadedMod().metadata().id());
                    loadedMod.loadedMod().instance().onRegisterContent(loadedMod.context());
                }
            } finally {
                for (LoadedModEntry loadedMod : loadedMods) {
                    loadedMod.contentRegistry().seal();
                }
            }

            for (LoadedModEntry loadedMod : loadedMods) {
                ConsoleLog.info("Initializing mod " + loadedMod.loadedMod().metadata().id());
                loadedMod.loadedMod().instance().onLoad(loadedMod.context());
            }

            List<String> modIds = loadedMods.stream()
                    .map(loadedMod -> loadedMod.loadedMod().metadata().id())
                    .toList();

            hooks.fire(new LoaderReadyEvent(Instant.now(), modIds));
            initialized = true;
        } catch (Exception exception) {
            closeMods();
            throw exception;
        }
    }

    public void attachMinecraftMonitor() {
        if (!initialized) {
            throw new IllegalStateException("Vibe Loader must be initialized before attaching to Minecraft.");
        }

        if (monitor != null) {
            return;
        }

        monitor = new MinecraftMonitor(hooks, logger);
        monitor.start();
    }

    public void boot() throws Exception {
        initialize();
        simulateGameLifecycle();
    }

    private void simulateGameLifecycle() {
        hooks.fire(new GameStartingEvent(Instant.now()));
        hooks.fire(new GameStartedEvent(Instant.now()));

        for (long tick = 1; tick <= 3; tick++) {
            hooks.fire(new GameTickEvent(tick, Instant.now()));
        }

        hooks.fire(new GameStoppingEvent(Instant.now()));
        closeMods();
    }

    private void registerInternalDebugHooks() {
        hooks.onLoaderReady(event -> ConsoleLog.info("Loader ready. Loaded mods: " + event.modIds()));
        hooks.onGameStarting(event -> ConsoleLog.info("Minecraft instance detected. Hook bridge attached."));
        hooks.onGameStarted(event -> ConsoleLog.info("Minecraft reported game load complete."));
        hooks.onGameTick(event -> {
            long tick = event.tick();
            if (tick <= 5 || tick % 100 == 0) {
                ConsoleLog.info("Observed client tick " + tick);
            }
        });
        hooks.onGameStopping(event -> ConsoleLog.info("Minecraft shutdown detected."));
    }

    @Override
    public void close() {
        if (monitor != null) {
            monitor.close();
            monitor = null;
        }

        closeMods();
    }

    private void closeMods() {
        for (int index = loadedMods.size() - 1; index >= 0; index--) {
            try {
                loadedMods.get(index).loadedMod().close();
            } catch (Exception exception) {
                logger.log(System.Logger.Level.WARNING, "Failed to close mod classloader cleanly.", exception);
            }
        }
        loadedMods.clear();
    }

    private record LoadedModEntry(
            LoadedMod loadedMod,
            VibeContext context,
            MinecraftContentRegistry contentRegistry
    ) {
    }
}
