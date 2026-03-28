package dev.vibeloader.api.content;

import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public interface ContentRegistry {
    RegisteredBlock registerSimpleBlock(String path, String displayName, BlockSettings settings);

    RegisteredBlock registerBlockWithItem(
            String path,
            Function<BlockRegistrationContext, ? extends Block> blockFactory,
            BiFunction<BlockRegistrationContext, Block, ? extends Item> itemFactory
    );
}
