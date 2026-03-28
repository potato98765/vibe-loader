package dev.vibeloader.mods.testblock;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

public final class TestBlock extends Block {
    public TestBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MutableComponent getName() {
        return Component.literal("TEST BLOCK");
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(new ItemStack(this));
    }
}
