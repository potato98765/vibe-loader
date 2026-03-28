package dev.vibeloader.api;

import dev.vibeloader.api.content.ContentRegistry;
import dev.vibeloader.api.hook.LoaderHooks;
import java.nio.file.Path;

public interface VibeContext {
    String modId();

    Path gameDirectory();

    Path modsDirectory();

    System.Logger logger();

    LoaderHooks hooks();

    ContentRegistry content();
}
