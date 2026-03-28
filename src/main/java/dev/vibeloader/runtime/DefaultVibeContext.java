package dev.vibeloader.runtime;

import dev.vibeloader.api.VibeContext;
import dev.vibeloader.api.content.ContentRegistry;
import dev.vibeloader.api.hook.LoaderHooks;
import java.nio.file.Path;

public record DefaultVibeContext(
        String modId,
        Path gameDirectory,
        Path modsDirectory,
        System.Logger logger,
        LoaderHooks hooks,
        ContentRegistry content
) implements VibeContext {
}
