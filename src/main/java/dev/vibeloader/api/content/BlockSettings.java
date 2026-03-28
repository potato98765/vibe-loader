package dev.vibeloader.api.content;

public final class BlockSettings {
    private float destroyTime = 1.5F;
    private float explosionResistance = 6.0F;
    private boolean requiresCorrectToolForDrops;
    private boolean noCollision;
    private boolean noOcclusion;

    private BlockSettings() {
    }

    public static BlockSettings create() {
        return new BlockSettings();
    }

    public BlockSettings strength(float value) {
        return strength(value, value);
    }

    public BlockSettings strength(float destroyTime, float explosionResistance) {
        this.destroyTime = destroyTime;
        this.explosionResistance = explosionResistance;
        return this;
    }

    public BlockSettings requiresCorrectToolForDrops() {
        this.requiresCorrectToolForDrops = true;
        return this;
    }

    public BlockSettings noCollision() {
        this.noCollision = true;
        return this;
    }

    public BlockSettings noOcclusion() {
        this.noOcclusion = true;
        return this;
    }

    public float destroyTime() {
        return destroyTime;
    }

    public float explosionResistance() {
        return explosionResistance;
    }

    public boolean requiresCorrectToolForDropsEnabled() {
        return requiresCorrectToolForDrops;
    }

    public boolean hasNoCollision() {
        return noCollision;
    }

    public boolean hasNoOcclusion() {
        return noOcclusion;
    }
}
