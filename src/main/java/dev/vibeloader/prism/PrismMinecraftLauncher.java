package dev.vibeloader.prism;

import dev.vibeloader.VibeLoader;
import dev.vibeloader.runtime.ConsoleLog;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class PrismMinecraftLauncher {
    private static final String DEFAULT_INSTANCE = "26.1";

    private PrismMinecraftLauncher() {
    }

    public static void main(String[] args) {
        try {
            LaunchRequest launchRequest = resolveLaunchRequest(args);
            ConsoleLog.info("Launching Minecraft " + launchRequest.versionName() + " through Vibe Loader.");

            try (VibeLoader vibeLoader = new VibeLoader(launchRequest.gameDirectory())) {
                vibeLoader.initialize();
                vibeLoader.attachMinecraftMonitor();
                invokeMinecraftMain(launchRequest.minecraftArguments());
            }
        } catch (Exception exception) {
            ConsoleLog.error("Vibe Loader launch failed.", exception);
            System.exit(1);
        }
    }

    private static LaunchRequest resolveLaunchRequest(String[] args) throws Exception {
        String gameDirectory = findOptionValue(args, "--gameDir");
        if (gameDirectory != null) {
            Path resolvedGameDirectory = Path.of(gameDirectory).toAbsolutePath().normalize();
            String versionName = findOptionValue(args, "--version");
            if (versionName == null || versionName.isBlank()) {
                versionName = DEFAULT_INSTANCE;
            }

            ConsoleLog.info("Using launcher-supplied game directory " + resolvedGameDirectory);
            return new LaunchRequest(resolvedGameDirectory, versionName, args.clone());
        }

        Path workspaceRoot = Path.of(System.getProperty("vibeloader.workspaceRoot", System.getProperty("user.dir")));
        String instanceName = System.getProperty("vibeloader.instance", DEFAULT_INSTANCE);

        PrismInstallation prism = PrismInstallation.locate(workspaceRoot, instanceName);
        PrismAccount account = new PrismAccountReader().readActiveAccount(prism.accountsFile());

        ConsoleLog.info("Prism instance located at " + prism.instanceDirectory());
        ConsoleLog.info("Using Prism account " + account.playerName());

        return new LaunchRequest(
                prism.gameDirectory(),
                instanceName,
                buildMinecraftArguments(instanceName, prism, account)
        );
    }

    private static void invokeMinecraftMain(String[] arguments) throws Exception {
        Class<?> mainClass = Class.forName("net.minecraft.client.main.Main");
        Method mainMethod = mainClass.getMethod("main", String[].class);
        mainMethod.invoke(null, (Object) arguments);
    }

    private static String[] buildMinecraftArguments(
            String instanceName,
            PrismInstallation prism,
            PrismAccount account
    ) {
        List<String> arguments = new ArrayList<>();
        add(arguments, "--username", account.playerName());
        add(arguments, "--version", instanceName);
        add(arguments, "--gameDir", prism.gameDirectory().toString());
        add(arguments, "--assetsDir", prism.assetsDirectory().toString());
        add(arguments, "--assetIndex", "30");
        add(arguments, "--uuid", account.profileId());
        add(arguments, "--accessToken", account.accessToken());
        add(arguments, "--versionType", "vibe-loader");
        add(arguments, "--offlineDeveloperMode");
        add(arguments, "--width", "1280");
        add(arguments, "--height", "720");
        return arguments.toArray(String[]::new);
    }

    private static String findOptionValue(String[] args, String key) {
        for (int index = 0; index < args.length - 1; index++) {
            if (key.equals(args[index])) {
                return args[index + 1];
            }
        }

        return null;
    }

    private static void add(List<String> arguments, String key, String value) {
        arguments.add(key);
        arguments.add(value);
    }

    private static void add(List<String> arguments, String key) {
        arguments.add(key);
    }

    private record LaunchRequest(
            Path gameDirectory,
            String versionName,
            String[] minecraftArguments
    ) {
    }
}
