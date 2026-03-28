# vibe-loader

`vibe-loader` is an early Minecraft mod loader targeting Minecraft `26.1` on Java `25`.

The choice of `26.1` is deliberate: the client is unobfuscated there, which makes loader development much easier while the bootstrap and content APIs are still taking shape.

## Current shape

`vibe-loader` now has a real Prism install path instead of only a Gradle-driven launch path.

Primary path:

- build the loader
- install it as a local Prism component
- launch the `26.1` instance normally from Prism

Dev fallback path:

- run the loader directly from Gradle for fast iteration

When the loader starts, it scans the instance `mods` folder, loads `VibeMod` entrypoints, runs content registration, then fires runtime hooks from the real client state:

- `LoaderReadyEvent`
- `GameStartingEvent`
- `GameStartedEvent`
- `GameTickEvent`
- `GameStoppingEvent`

The loader also prints explicit `[VibeLoader]` lines into the game console so you can see whether bootstrap, content registration, and the client hook bridge all attached correctly.

## Install Into Prism

Build and install the loader into the bundled Prism setup:

```powershell
gradle installPrismVibeLoader26_1
```

That task does three things:

- copies the loader jar into Prism's local `libraries` tree
- writes a local Prism package at `meta/dev.vibeloader.vibe-loader`
- patches the `26.1` instance `mmc-pack.json` to include `vibe-loader`

After that, restart Prism if it was already open, then launch the `26.1` instance normally from Prism. No Gradle launch task is required for regular use anymore.

The game directory for that instance is:

```text
PrismLauncher-Windows-MinGW-w64-Portable-10.0.5/instances/26.1/minecraft
```

So mods belong in:

```text
PrismLauncher-Windows-MinGW-w64-Portable-10.0.5/instances/26.1/minecraft/mods
```

## Dev Run

For local iteration, the old direct launch path is still available:

```powershell
gradle runPrism26_1
```

There is also a standalone local bootstrap for non-Minecraft smoke testing:

```powershell
gradle run
```

That standalone mode still uses:

```text
run/mods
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

Mods implement `dev.vibeloader.api.VibeMod`.

Use `onRegisterContent(...)` for blocks and other built-in registry content.
Use `onLoad(...)` for hooks and runtime behavior after content registration is sealed.

```java
package example.mod;

import dev.vibeloader.api.VibeContext;
import dev.vibeloader.api.VibeMod;
import dev.vibeloader.api.content.BlockSettings;

public final class ExampleMod implements VibeMod {
    @Override
    public void onRegisterContent(VibeContext context) {
        context.content().registerSimpleBlock(
                "example_block",
                "EXAMPLE BLOCK",
                BlockSettings.create().strength(1.5F, 6.0F)
        );
    }

    @Override
    public void onLoad(VibeContext context) {
        context.hooks().onGameStarted(event ->
                context.logger().log(System.Logger.Level.INFO, "Minecraft finished loading"));
    }
}
```

## Current gap

The loader can now register and use a real custom block through Prism, but block assets are still manual. If a mod does not provide models or textures yet, Minecraft will log missing-model warnings.
