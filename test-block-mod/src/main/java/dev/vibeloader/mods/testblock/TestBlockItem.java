package dev.vibeloader.mods.testblock;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class TestBlockItem extends BlockItem {
    public TestBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack itemStack) {
        return Component.literal("TEST BLOCK");
    }
}
