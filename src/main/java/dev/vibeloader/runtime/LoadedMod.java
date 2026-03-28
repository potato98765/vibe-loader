package dev.vibeloader.runtime;

import dev.vibeloader.api.VibeMod;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.net.URLClassLoader;

public final class LoadedMod implements AutoCloseable {
    private final DiscoveredMod discoveredMod;
    private final URLClassLoader classLoader;
    private final VibeMod instance;

    private LoadedMod(DiscoveredMod discoveredMod, URLClassLoader classLoader, VibeMod instance) {
        this.discoveredMod = discoveredMod;
        this.classLoader = classLoader;
        this.instance = instance;
    }

    public static LoadedMod load(DiscoveredMod discoveredMod, ClassLoader parentClassLoader) throws ModLoadException {
        URLClassLoader classLoader = new URLClassLoader(
                new URL[] {toUrl(discoveredMod)},
                parentClassLoader
        );

        try {
            Class<?> entrypointClass = Class.forName(discoveredMod.metadata().entrypoint(), true, classLoader);
            if (!VibeMod.class.isAssignableFrom(entrypointClass)) {
                throw new ModLoadException(
                        "Entrypoint " + discoveredMod.metadata().entrypoint() + " does not implement VibeMod."
                );
            }

            VibeMod instance = entrypointClass
                    .asSubclass(VibeMod.class)
                    .getDeclaredConstructor()
                    .newInstance();

            return new LoadedMod(discoveredMod, classLoader, instance);
        } catch (ClassNotFoundException | NoSuchMethodException | InstantiationException
                | IllegalAccessException | InvocationTargetException exception) {
            try {
                classLoader.close();
            } catch (Exception closeException) {
                exception.addSuppressed(closeException);
            }

            throw new ModLoadException(
                    "Failed to load mod " + discoveredMod.metadata().id() + " from " + discoveredMod.jarPath(),
                    exception
            );
        }
    }

    public ModMetadata metadata() {
        return discoveredMod.metadata();
    }

    public VibeMod instance() {
        return instance;
    }

    @Override
    public void close() throws Exception {
        classLoader.close();
    }

    private static URL toUrl(DiscoveredMod discoveredMod) throws ModLoadException {
        try {
            return discoveredMod.jarPath().toUri().toURL();
        } catch (Exception exception) {
            throw new ModLoadException("Invalid mod path " + discoveredMod.jarPath(), exception);
        }
    }
}

