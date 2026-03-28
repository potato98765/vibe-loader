package dev.vibeloader.runtime;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;

public final class MinecraftRegistryScope implements AutoCloseable {
    private static final Field FROZEN_FIELD = findField("frozen");
    private static final Field UNREGISTERED_INTRUSIVE_HOLDERS_FIELD = findField("unregisteredIntrusiveHolders");
    private static final Field COMPONENT_LOOKUP_FIELD = findField("componentLookup");
    private static final Field ALL_TAGS_FIELD = findField("allTags");
    private static final Method UNBOUND_TAG_SET_METHOD = findUnboundTagSetMethod();

    private final List<MappedRegistry<?>> openedRegistries = new ArrayList<>();
    private boolean closed;

    private MinecraftRegistryScope() {
    }

    public static MinecraftRegistryScope open() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();

        MinecraftRegistryScope scope = new MinecraftRegistryScope();
        boolean success = false;
        try {
            scope.openRegistry(BuiltInRegistries.BLOCK);
            scope.openRegistry(BuiltInRegistries.ITEM);
            ConsoleLog.info("Opened Minecraft BLOCK and ITEM registries for mod content registration.");
            success = true;
            return scope;
        } finally {
            if (!success) {
                try {
                    scope.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }

        RuntimeException failure = null;
        for (int index = openedRegistries.size() - 1; index >= 0; index--) {
            MappedRegistry<?> registry = openedRegistries.get(index);
            try {
                registry.bindAllTagsToEmpty();
                registry.freeze();
            } catch (RuntimeException exception) {
                if (failure == null) {
                    failure = new IllegalStateException(
                            "Failed to freeze Minecraft registry " + registry.key(),
                            exception
                    );
                } else {
                    failure.addSuppressed(exception);
                }
            }
        }

        closed = true;
        ConsoleLog.info("Closed Minecraft BLOCK and ITEM registries after mod content registration.");

        if (failure != null) {
            throw failure;
        }
    }

    private void openRegistry(Registry<?> registry) {
        if (!(registry instanceof MappedRegistry<?> mappedRegistry)) {
            throw new IllegalStateException("Expected a mapped registry but got " + registry.getClass().getName());
        }

        try {
            FROZEN_FIELD.setBoolean(mappedRegistry, false);
            COMPONENT_LOOKUP_FIELD.set(mappedRegistry, null);
            ALL_TAGS_FIELD.set(mappedRegistry, UNBOUND_TAG_SET_METHOD.invoke(null));
            UNREGISTERED_INTRUSIVE_HOLDERS_FIELD.set(mappedRegistry, new IdentityHashMap<>());
            openedRegistries.add(mappedRegistry);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(
                    "Failed to open Minecraft registry " + mappedRegistry.key() + " for mod content registration.",
                    exception
            );
        }
    }

    private static Field findField(String name) {
        try {
            Field field = MappedRegistry.class.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    private static Method findUnboundTagSetMethod() {
        try {
            Class<?> tagSetClass = Class.forName("net.minecraft.core.MappedRegistry$TagSet");
            Method method = tagSetClass.getDeclaredMethod("unbound");
            method.setAccessible(true);
            return method;
        } catch (ReflectiveOperationException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }
}
