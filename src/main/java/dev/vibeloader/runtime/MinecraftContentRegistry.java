package dev.vibeloader.runtime;

import dev.vibeloader.api.content.BlockRegistrationContext;
import dev.vibeloader.api.content.BlockSettings;
import dev.vibeloader.api.content.ContentRegistry;
import dev.vibeloader.api.content.RegisteredBlock;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

public final class MinecraftContentRegistry implements ContentRegistry {
    private final String modId;
    private final Set<Identifier> registeredIds = new HashSet<>();
    private boolean registrationOpen = true;

    public MinecraftContentRegistry(String modId) {
        this.modId = modId;
    }

    @Override
    public RegisteredBlock registerSimpleBlock(String path, String displayName, BlockSettings settings) {
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(settings, "settings");

        return registerBlockWithItem(
                path,
                registration -> new LiteralNameBlock(displayName, createProperties(registration, settings)),
                (registration, block) -> new LiteralNameBlockItem(
                        displayName,
                        block,
                        new Item.Properties().setId(registration.itemKey())
                )
        );
    }

    @Override
    public RegisteredBlock registerBlockWithItem(
            String path,
            Function<BlockRegistrationContext, ? extends Block> blockFactory,
            BiFunction<BlockRegistrationContext, Block, ? extends Item> itemFactory
    ) {
        ensureRegistrationOpen();

        if (!Identifier.isValidPath(path)) {
            throw new IllegalArgumentException("Invalid content path '" + path + "' for mod '" + modId + "'.");
        }

        Identifier id = Identifier.fromNamespaceAndPath(modId, path);
        if (!registeredIds.add(id)) {
            throw new IllegalStateException("Content id '" + id + "' was already registered by mod '" + modId + "'.");
        }

        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        BlockRegistrationContext context = new BlockRegistrationContext(modId, id, blockKey, itemKey);

        Block block = blockFactory.apply(context);
        Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
        registerBlockStates(block);

        Item item = itemFactory.apply(context, block);
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        if (item instanceof BlockItem blockItem) {
            blockItem.registerBlocks(Item.BY_BLOCK, item);
        }

        ConsoleLog.info("Registered block content " + id);
        return new RegisteredBlock(id, block, item);
    }

    public void seal() {
        registrationOpen = false;
    }

    private void ensureRegistrationOpen() {
        if (!registrationOpen) {
            throw new IllegalStateException(
                    "Content registration for mod '" + modId + "' is closed. Register blocks in onRegisterContent()."
            );
        }
    }

    private static BlockBehaviour.Properties createProperties(
            BlockRegistrationContext registration,
            BlockSettings settings
    ) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                .strength(settings.destroyTime(), settings.explosionResistance())
                .setId(registration.blockKey());

        if (settings.requiresCorrectToolForDropsEnabled()) {
            properties = properties.requiresCorrectToolForDrops();
        }

        if (settings.hasNoCollision()) {
            properties = properties.noCollision();
        }

        if (settings.hasNoOcclusion()) {
            properties = properties.noOcclusion();
        }

        return properties;
    }

    private static void registerBlockStates(Block block) {
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            Block.BLOCK_STATE_REGISTRY.add(state);
            state.initCache();
        }
    }

    private static final class LiteralNameBlock extends Block {
        private final String displayName;

        private LiteralNameBlock(String displayName, BlockBehaviour.Properties properties) {
            super(properties);
            this.displayName = displayName;
        }

        @Override
        public MutableComponent getName() {
            return Component.literal(displayName);
        }

        @Override
        protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
            return List.of(new ItemStack(this));
        }
    }

    private static final class LiteralNameBlockItem extends BlockItem {
        private final String displayName;

        private LiteralNameBlockItem(String displayName, Block block, Item.Properties properties) {
            super(block, properties);
            this.displayName = displayName;
        }

        @Override
        public Component getName(ItemStack itemStack) {
            return Component.literal(displayName);
        }
    }
}
