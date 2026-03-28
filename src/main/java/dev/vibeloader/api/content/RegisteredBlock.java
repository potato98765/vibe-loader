package dev.vibeloader.api.content;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public record RegisteredBlock(
        Identifier id,
        Block block,
        Item item
) {
}
