package dev.vibeloader.mods.testblock;

import dev.vibeloader.api.VibeContext;
import dev.vibeloader.api.VibeMod;
import dev.vibeloader.api.content.BlockSettings;

public final class TestBlockMod implements VibeMod {
    @Override
    public void onRegisterContent(VibeContext context) {
        context.logger().log(System.Logger.Level.INFO, "Registering TEST BLOCK for mod {0}", context.modId());

        context.content().registerSimpleBlock(
                "test_block",
                "TEST BLOCK",
                BlockSettings.create()
                        .strength(1.5F, 6.0F)
                        .requiresCorrectToolForDrops()
        );
    }

    @Override
    public void onLoad(VibeContext context) {
        context.hooks().onGameStarted(event ->
                context.logger().log(System.Logger.Level.INFO, "TEST BLOCK mod attached to the client."));
    }
}
