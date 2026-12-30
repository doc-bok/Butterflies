package com.bokmcdok.butterflies.world.entity.animal;

import com.bokmcdok.butterflies.butterfly_data.ButterflyData;
import com.bokmcdok.butterflies.butterfly_data.ButterflyInfo;
import com.bokmcdok.butterflies.butterfly_data.ButterflyRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

public class ButterflyEgg extends DirectionalCreature {

    //  The name this block is registered under.
    public static String getRegistryId(int butterflyIndex) {
        return ButterflyInfo.getSpecies(butterflyIndex) + "_egg";
    }

    /**
     * Spawns a butterfly egg into the world.
     *
     * @param level The level to spawn the entity.
     * @param location The resource location of the entity to spawn.
     * @param spawnBlock The block to spawn the entity on.
     * @param surfaceDirection The direction the entity is facing.
     */
    public static void spawn(
            ServerLevel level,
            ResourceLocation location,
            BlockPos spawnBlock,
            Direction surfaceDirection) {
        EntityType<?> entityType = ForgeRegistries.ENTITY_TYPES.getValue(location);
        if (entityType != null) {
            Entity entity = entityType.create(level);
            if (entity instanceof ButterflyEgg egg) {

                double x = spawnBlock.getX() + level.random.nextDouble();
                double y = spawnBlock.getY() + level.random.nextDouble();
                double z = spawnBlock.getZ() + level.random.nextDouble();

                switch (surfaceDirection) {
                    case WEST -> x = spawnBlock.getX();
                    case EAST -> x = spawnBlock.getX() + 1.0d;
                    case DOWN -> y = spawnBlock.getY();
                    case UP -> y = spawnBlock.getY() + 1.0d;
                    case NORTH -> z = spawnBlock.getZ();
                    case SOUTH -> z = spawnBlock.getZ() + 1.0d;
                }

                egg.moveTo(x, y, z, 0.0F, 0.0F);
                egg.setSurfaceDirection(surfaceDirection);

                egg.finalizeSpawn(
                        level,
                        level.getCurrentDifficultyAt(spawnBlock),
                        MobSpawnType.NATURAL,
                        null,
                        null);

                level.addFreshEntity(egg);
            }
        }
    }

    /**
     * Reduce the size of the butterfly egg - they are small!
     *
     * @return The new size of the caterpillar.
     */
    public float getRenderScale() {
        ButterflyData data = getData();
        if (data != null) {
            return 0.05f * data.getSizeMultiplier();
        }

        return 1.0f;
    }

    /**
     * If a player hits a butterfly egg it will be converted to an item in their inventory.
     *
     * @param damageSource The source of the damage.
     * @param damage The amount of damage.
     * @return The result from hurting the caterpillar.
     */
    @Override
    public boolean hurt(@NotNull DamageSource damageSource, float damage) {
        if (damageSource.getEntity() instanceof Player player) {
            if (level().isClientSide) {
                player.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1F, 1F);
            } else {
                this.remove(RemovalReason.DISCARDED);

                ButterflyData data = this.getData();
                Item itemToAdd = null;
                if (data != null) {
                    itemToAdd = ForgeRegistries.ITEMS.getValue(data.getButterflyEggItem());
                }

                if (itemToAdd != null) {
                    ItemStack itemStack = new ItemStack(itemToAdd);
                    player.addItem(itemStack);
                }
            }

            return true;
        }

        return super.hurt(damageSource, damage);
    }

    /**
     * Eggs can't be fed by players.
     *
     * @param stack The item stack the player tried to feed the butterfly egg.
     * @return FALSE, indicating it isn't food.
     */
    @Override
    public boolean isFood(@NotNull ItemStack stack) {
        return false;
    }

    /**
     * Overrides how an entity handles triggers such as tripwires and pressure plates. Butterfly
     * eggs aren't heavy enough to trigger either.
     *
     * @return Always TRUE, so butterfly eggs ignore block triggers.
     */
    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    /**
     * Ignore wall collisions entirely.
     *
     * @return Always returns false.
     */
    @Override
    public boolean isInWall() {
        return false;
    }

    /** Butterfly eggs ignore gravity. */
    @Override
    public boolean isNoGravity() {
        return true;
    }

    /**
     * Override this to control if an entity can be pushed or not. Butterfly eggs can't be pushed by
     * other entities.
     *
     * @return Always FALSE.
     */
    @Override
    public boolean isPushable() {
        return false;
    }

    /**
     * Override so that the bounding box isn't recalculated for "babies".
     *
     * @param age The age of the entity.
     */
    @Override
    public void setAge(int age) {
        this.age = age;
    }

    /**
     * Overridden so that butterfly entities will render at a decent distance.
     *
     * @param distance The distance to check.
     * @return TRUE if we should render the entity.
     */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double d0 = this.getBoundingBox().getSize() * 10.0D;
        if (Double.isNaN(d0)) {
            d0 = 1.0D;
        }

        d0 *= 64.0D * getViewScale();
        return distance < d0 * d0;
    }

    /**
     * Construction
     *
     * @param entityType The type of the entity.
     * @param level The current level.
     */
    public ButterflyEgg(EntityType<? extends ButterflyEgg> entityType, Level level) {
        super(entityType, level);

        String species = ButterflyRegistry.getSpeciesString(this);
        setTexture("textures/item/butterfly_egg/" + species + "_egg.png");
        ButterflyData data = getData();
        if (data != null) {
            setAge(-data.eggLifespan());
        }
    }

    /** A custom step for the AI update loop. */
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();

        // If the surface block is destroyed then the butterfly egg dies.
        Level level = level();
        if (level.isEmptyBlock(getSurfaceBlockPos())) {
            kill();
        }

        // Spawn Butterfly.
        if (this.getAge() >= 0 && this.random.nextInt(0, 15) == 0) {
            ButterflyData data = this.getData();
            ResourceLocation newLocation = null;
            if (data != null) {
                newLocation = data.getCaterpillarEntity();

                Caterpillar.spawn(
                        (ServerLevel) level,
                        newLocation,
                        this.blockPosition(),
                        this.getDirection(),
                        false);
            }

            this.remove(RemovalReason.DISCARDED);
        }
    }

    /**
     * Override to change how pushing other entities affects them. Butterfly eggs don't push other
     * entities.
     *
     * @param otherEntity The other entity pushing/being pushed.
     */
    @Override
    protected void doPush(@NotNull Entity otherEntity) {
        // No-op
    }

    /**
     * Override to control what kind of movement events the entity will emit. Butterfly eggs will
     * not emit sounds.
     *
     * @return Movement events only.
     */
    @NotNull
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    /**
     * Override to control an entity's relative volume. Butterfly eggs are silent.
     *
     * @return Always zero, so caterpillars are silent.
     */
    @Override
    protected float getSoundVolume() {
        return 0.0f;
    }

    /**
     * Override to change how pushing other entities affects them. Butterfly eggs don't push other
     * entities.
     */
    @Override
    protected void pushEntities() {
        // No-op
    }
}
