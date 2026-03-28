package dev.vibeloader.api.content;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public record BlockRegistrationContext(
        String modId,
        Identifier id,
        ResourceKey<Block> blockKey,
        ResourceKey<Item> itemKey
) {
}
