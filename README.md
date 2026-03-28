# vibe-loader

`vibe-loader` is the first bootstrap for a Minecraft mod loader aimed at Minecraft `26.1`, with Java `25` as the baseline runtime.

The reason for targeting `26.1` is simple: the game is unobfuscated there, which makes the first loader iteration much easier to build and debug. The project now has two boot paths:

- standalone loader bootstrap for quick local testing
- Prism-backed Minecraft launch against the local `26.1` instance in this repo

## Current shape

When launched through Prism, the loader initializes before Minecraft main, scans the instance `mods` folder, loads entrypoints that implement `VibeMod`, then fires hooks from the real client state:

- `LoaderReadyEvent`
- `GameStartingEvent`
- `GameStartedEvent`
- `GameTickEvent`
- `GameStoppingEvent`

The loader also prints explicit `[VibeLoader]` lines into the game console so you can see whether the hook bridge attached successfully.

## Build and run

```powershell
.\gradlew.bat run
```

That standalone mode still uses:

```text
run/mods
```

To launch the local Prism `26.1` instance through the loader:

```powershell
.\gradlew.bat runPrism26_1
```

That launch path uses:

```text
PrismLauncher-Windows-MinGW-w64-Portable-10.0.5/instances/26.1/minecraft
```

So mods belong in:

```text
PrismLauncher-Windows-MinGW-w64-Portable-10.0.5/instances/26.1/minecraft/mods
```

## Mod descriptor

Each mod JAR needs a `META-INF/vibe.mod.properties` file:

```properties
id=example-mod
name=Example Mod
version=0.1.0
entrypoint=example.mod.ExampleMod
description=Example Vibe Loader mod
```

## Mod entrypoint

Mods implement `dev.vibeloader.api.VibeMod` and register hooks in `onLoad`:

```java
package example.mod;

import dev.vibeloader.api.VibeContext;
import dev.vibeloader.api.VibeMod;

public final class ExampleMod implements VibeMod {
    @Override
    public void onLoad(VibeContext context) {
        context.hooks().onLoaderReady(event ->
                context.logger().log(System.Logger.Level.INFO, "Loaded mods: {0}", event.modIds()));

        context.hooks().onGameStarted(event ->
                context.logger().log(System.Logger.Level.INFO, "Minecraft finished loading"));

        context.hooks().onGameTick(event ->
                context.logger().log(System.Logger.Level.INFO, "Tick {0}", event.tick()));
    }
}
```

## Next step

The next useful milestone is replacing the polling bridge with targeted injection into exact `26.1` client methods, so hooks run on explicit Minecraft call sites instead of reflective monitoring.
