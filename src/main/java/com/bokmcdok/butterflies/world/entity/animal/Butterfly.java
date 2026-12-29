package com.bokmcdok.butterflies.world.entity.animal;

import com.bokmcdok.butterflies.ButterfliesMod;
import com.bokmcdok.butterflies.butterfly_data.*;
import com.bokmcdok.butterflies.config.ButterfliesConfig;
import com.bokmcdok.butterflies.world.entity.DebugInfoSupplier;
import com.bokmcdok.butterflies.world.entity.EntityBehaviours;
import com.bokmcdok.butterflies.world.entity.ai.*;
import com.bokmcdok.butterflies.world.entity.ai.navigation.ButterflyFlyingPathNavigation;
import com.bokmcdok.butterflies.world.entity.monster.PeacemakerButterfly;
import java.util.Calendar;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

/**
 * The butterfly entity that flies around the world, adding some ambience and fertilizing plants.
 */
public class Butterfly extends Animal implements DebugInfoSupplier {

    // Serializers for data stored in the save data.
    protected static final EntityDataAccessor<Boolean> DATA_IS_FERTILE =
            SynchedEntityData.defineId(Butterfly.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Boolean> DATA_LANDED =
            SynchedEntityData.defineId(Butterfly.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Integer> DATA_NUM_EGGS =
            SynchedEntityData.defineId(Butterfly.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<String> DATA_GOAL_STATE =
            SynchedEntityData.defineId(Butterfly.class, EntityDataSerializers.STRING);
    protected static final EntityDataAccessor<String> DATA_MIMIC_TEXTURE =
            SynchedEntityData.defineId(Butterfly.class, EntityDataSerializers.STRING);
    protected static final EntityDataAccessor<Direction> DATA_DIRECTION =
            SynchedEntityData.defineId(Butterfly.class, EntityDataSerializers.DIRECTION);

    // Names of the attributes stored in the save data.

    // Names of the attributes stored in the save data.
    protected static final String DIRECTION = "direction";
    protected static final String IS_FERTILE = "is_fertile";
    protected static final String LANDED = "landed";
    protected static final String NUM_EGGS = "num_eggs";

    // The number of ticks per flap. Used for event emissions.
    private static final int TICKS_PER_FLAP = Mth.ceil(2.4166098f);

    // Helper constant to modify butterfly speed
    private static final double BUTTERFLY_SPEED = 1.8d;

    // The butterfly's data - created on access.
    @Nullable private ButterflyData data = null;

    // The location of the texture that the renderer should use.
    private final ResourceLocation texture;

    /**
     * Checks custom rules to determine if the entity can spawn.
     *
     * @param entityType (Unused) The type of the entity to spawn.
     * @param level The level/world to spawn the entity into.
     * @param spawnType (Unused) The type of spawn happening.
     * @param position The position to spawn the entity into.
     * @param rng (Unused) The global random number generator.
     * @return TRUE if the butterfly can spawn.
     */
    @SuppressWarnings("unused")
    public static boolean checkButterflySpawnRules(
            EntityType<? extends Butterfly> entityType,
            ServerLevelAccessor level,
            MobSpawnType spawnType,
            BlockPos position,
            RandomSource rng) {
        return true;
    }

    /**
     * Supplies attributes for the butterfly, in this case just 3 points of maximum health (1.5
     * hearts).
     *
     * @return The butterfly attribute supplier.
     */
    public static AttributeSupplier.Builder createAttributes(int butterflyIndex) {
        double maxHealth = 3.0d;
        ButterflyData data = ButterflyRegistry.getEntry(butterflyIndex);
        if (data != null && data.hasTrait(ButterflyTrait.TOUGH)) {
            maxHealth = 30.0d;
        }

        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.FLYING_SPEED, BUTTERFLY_SPEED)
                .add(Attributes.MOVEMENT_SPEED, BUTTERFLY_SPEED * 5.0d);
    }

    /**
     * Returns the ID to use in the registry.
     *
     * @param butterflyIndex The butterfly index of this species.
     * @return The Registry ID of this entity type.
     */
    public static String getRegistryId(int butterflyIndex) {
        return ButterflyInfo.getSpecies(butterflyIndex);
    }

    /**
     * Spawn a placed Butterfly (i.e. in a bottle)
     *
     * @param level The current level.
     * @param location The type of butterfly to release.
     * @param position The current position of the player.
     */
    public static void spawnBottled(Level level, ResourceLocation location, BlockPos position) {
        if (!(level instanceof ServerLevel serverLevel)) {
            playReleaseSound(level, position);
            return;
        }

        spawn(serverLevel, location, position, false);
    }

    /**
     * Spawn a released butterfly.
     *
     * @param level The current level.
     * @param location The type of butterfly to release.
     * @param position The current position of the player.
     */
    public static void spawnFree(Level level, ResourceLocation location, BlockPos position) {
        if (!(level instanceof ServerLevel serverLevel)) {
            playReleaseSound(level, position);
            return;
        }

        if (isPeacemaker(location)) {
            PeacemakerButterfly.spawn(serverLevel, position);
            return;
        }

        spawn(serverLevel, location, position, true);
    }

    /**
     * Check if the butterfly is scared of this entity.
     *
     * @param entity The entity that is too close.
     * @return TRUE if butterflies are scared of the entity.
     */
    private static boolean isScaredOfEverything(LivingEntity entity) {
        return !(entity instanceof Butterfly
                || entity instanceof Caterpillar
                || entity instanceof ButterflyEgg
                || entity instanceof Chrysalis);
    }

    /**
     * Check if the butterfly is scared of this entity. Used by foresters, so they aren't scared of
     * cats.
     *
     * @param entity The entity that is too close.
     * @return TRUE if butterflies are scared of the entity.
     */
    private static boolean isNotScaredOfCats(LivingEntity entity) {
        return !(entity instanceof Butterfly
                || entity instanceof Caterpillar
                || entity instanceof ButterflyEgg
                || entity instanceof Chrysalis
                || entity instanceof Cat);
    }

    /**
     * The default constructor.
     *
     * @param entityType The type of the entity.
     * @param level The level where the entity exists.
     */
    public Butterfly(EntityType<? extends Butterfly> entityType, Level level) {
        super(entityType, level);

        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);

        String species = ButterflyRegistry.getSpeciesString(this);

        // Support for Christmas Butterfly texture change.
        ButterflyData data = getData();
        if (data != null) {
            if (data.hasTrait(ButterflyTrait.CHRISTMASSY)) {
                Calendar calendar = Calendar.getInstance();
                if (calendar.get(Calendar.MONTH) + 1 == 12
                        && calendar.get(Calendar.DAY_OF_MONTH) >= 24
                        && calendar.get(Calendar.DAY_OF_MONTH) <= 26) {
                    species = "christmas_alt";
                }
            }

            setAge(-data.butterflyLifespan());
        }

        this.texture =
                new ResourceLocation(
                        ButterfliesMod.MOD_ID,
                        "textures/entity/butterfly/butterfly_" + species + ".png");
    }

    /**
     * Used to add extra parameters to the entity's save data.
     *
     * @param tag The tag containing the extra save data.
     */
    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(DIRECTION, this.entityData.get(DATA_DIRECTION).getName());
        tag.putBoolean(IS_FERTILE, this.entityData.get(DATA_IS_FERTILE));
        tag.putBoolean(LANDED, this.entityData.get(DATA_LANDED));
        tag.putInt(NUM_EGGS, this.entityData.get(DATA_NUM_EGGS));
    }

    /**
     * Overrides how fall damage is applied to the entity. Butterflies ignore all fall damage.
     *
     * @param fallDistance The distance fallen.
     * @param blockModifier The damage modifier for the block landed on.
     * @param damageSource The source of the damage.
     * @return Always false, as no damage is applied.
     */
    @Override
    public boolean causeFallDamage(
            float fallDistance, float blockModifier, @NotNull DamageSource damageSource) {
        return false;
    }

    /**
     * Set persistence if we are spawning from a spawn egg.
     *
     * @param levelAccessor Access to the level.
     * @param difficulty The local difficulty.
     * @param spawnType The type of spawn.
     * @param groupData The group data.
     * @param compoundTag Tag data for the entity.
     * @return The updated group data.
     */
    @NotNull
    @Override
    public SpawnGroupData finalizeSpawn(
            @NotNull ServerLevelAccessor levelAccessor,
            @NotNull DifficultyInstance difficulty,
            @NotNull MobSpawnType spawnType,
            @Nullable SpawnGroupData groupData,
            @Nullable CompoundTag compoundTag) {
        ButterflyData data = getData();

        if (data != null) {
            if (spawnType == MobSpawnType.SPAWN_EGG) {
                setPersistenceRequired();
            }

            //  Small chance the butterfly has more eggs.
            int numEggs = ButterfliesConfig.Common.eggLimit.get();
            if (this.random.nextDouble() < ButterfliesConfig.Common.doubleEggChance.get()) {
                numEggs *= 2;
            }

            switch (data.eggMultiplier()) {
                case NONE -> numEggs = 0;
                case NORMAL -> {}
                case DOUBLE -> numEggs *= 2;
            }

            setNumEggs(numEggs);
        }

        return super.finalizeSpawn(levelAccessor, difficulty, spawnType, groupData, compoundTag);
    }

    /**
     * Butterflies won't produce offspring: they lay eggs instead.
     *
     * @param level The current level
     * @param mob The parent mod
     * @return NULL as there are no offspring
     */
    @Nullable
    @Override
    public AgeableMob getBreedOffspring(@NotNull ServerLevel level, @NotNull AgeableMob mob) {
        return null;
    }

    /**
     * Get the butterfly's index.
     *
     * @return The butterfly index.
     */
    public int getButterflyIndex() {
        ButterflyData butterflyData = getData();
        return butterflyData != null ? butterflyData.butterflyIndex() : -1;
    }

    /**
     * Get the current goal state, used for debugging.
     *
     * @return The current goal state.
     */
    public String getDebugInfo() {
        return entityData.get(DATA_GOAL_STATE);
    }

    /**
     * Checks the time of day to see if the butterfly is active based on its diurnality.
     *
     * @return TRUE if the butterfly is active at this time of day.
     */
    public boolean getIsActive() {
        ButterflyData data = getData();
        if (data != null) {
            Level level = level();
            return switch (data.diurnality()) {
                case DIURNAL -> level.isDay();

                case NOCTURNAL -> level.isNight();

                case CREPUSCULAR ->
                        !level.dimensionType().hasFixedTime() && level.getSkyDarken() == 4;

                case CATHEMERAL -> true;
            };
        }

        return false;
    }

    /**
     * Check if the butterfly can lay an egg.
     *
     * @return TRUE if the butterfly is fertile.
     */
    public boolean getIsFertile() {
        return getNumEggs() > 0 && entityData.get(DATA_IS_FERTILE);
    }

    /**
     * Check if the butterfly has landed.
     *
     * @return TRUE if the butterfly has landed.
     */
    public boolean getIsLanded() {
        return entityData.get(DATA_LANDED);
    }

    /**
     * Check if this is actually a moth.
     *
     * @return TRUE if this is actually a moth.
     */
    public boolean getIsMoth() {
        ButterflyData butterflyData = getData();
        return (butterflyData != null ? butterflyData.type() : null) == ButterflyType.MOTH;
    }

    /**
     * Get the direction of the surface the butterfly has landed on.
     *
     * @return The landed direction.
     */
    public Direction getLandedDirection() {
        return entityData.get(DATA_DIRECTION);
    }

    /**
     * Get the number of eggs this butterfly can lay.
     *
     * @return The number of eggs left for this butterfly.
     */
    public int getNumEggs() {
        return entityData.get(DATA_NUM_EGGS);
    }

    /**
     * Get the scale to use for the butterfly.
     *
     * @return A scale value based on the butterfly's size.
     */
    public float getRenderScale() {
        ButterflyData butterflyData = getData();
        if (butterflyData != null) {
            return switch (butterflyData.size()) {
                case TINY -> 0.15f;
                case SMALL -> 0.25f;
                case LARGE -> 0.45f;
                case HUGE -> 0.55f;
                default -> 0.35f;
            };
        }

        return 0.35f;
    }

    /**
     * Helps to determine if a mob can spawn. Overridden so butterflies can spawn in the air.
     *
     * @param blockPos The position to check.
     * @param level The current level.
     * @return The walk target level of the position.
     */
    @Override
    public float getWalkTargetValue(@NotNull BlockPos blockPos, LevelReader level) {
        return level.getBlockState(blockPos).isAir() ? 10.0F : 0.0F;
    }

    /**
     * Butterflies can be fed to increase the number of eggs available, allowing players to breed
     * them as they can other animals.
     *
     * @param stack The item stack the player tried to feed the butterfly.
     * @return TRUE if the item is the butterfly's preferred flower.
     */
    @Override
    public boolean isFood(@NotNull ItemStack stack) {
        ButterflyData butterflyData = this.getData();
        if (butterflyData != null) {
            ResourceLocation location = butterflyData.foodItem();

            @SuppressWarnings("deprecation")
            Item item = BuiltInRegistries.ITEM.get(location);
            return stack.is(item);
        }

        return false;
    }

    /**
     * Determine if a block can be landed on.
     *
     * @param blockState The block state we want to check.
     * @return TRUE if the block can be landed on by this butterfly.
     */
    public boolean isValidLandingBlock(BlockState blockState) {
        ButterflyData butterflyData = this.getData();
        if (butterflyData != null) {
            return butterflyData.isValidLandingBlock(blockState);
        }

        return false;
    }

    /** Reduce vertical movement to minimize collision errors. */
    @Override
    public void tick() {
        super.tick();

        //  Reduce the vertical movement to keep the butterfly close to the
        //  same height.
        this.setDeltaMovement(this.getDeltaMovement().multiply(1.0d, 0.6d, 1.0d));
    }

    /**
     * Butterflies can be fed their preferred flower, allowing players to breed them manually.
     *
     * @param player The player interacting with the entity.
     * @param interactionHand The hand that is interacting with the entity.
     * @return The result of the interaction.
     */
    @Override
    public @NotNull InteractionResult mobInteract(
            @NotNull Player player, @NotNull InteractionHand interactionHand) {
        ItemStack itemstack = player.getItemInHand(interactionHand);
        ButterflyData butterflyData = getData();
        if (butterflyData != null && butterflyData.eggMultiplier() != EggMultiplier.NONE) {
            if (this.isFood(itemstack)) {

                Level level = level();
                if (!level.isClientSide && this.getNumEggs() == 0) {
                    this.usePlayerItem(player, interactionHand, itemstack);
                    setNumEggs(1);
                    return InteractionResult.SUCCESS;
                }

                if (level.isClientSide) {
                    return InteractionResult.CONSUME;
                }
            }
        }

        return InteractionResult.PASS;
    }

    /**
     * Set the texture index for mimics.
     *
     * @param i The texture index.
     */
    public void setMimicTextureIndex(int i) {

        if (i >= 0) {
            ButterflyData data = ButterflyRegistry.getEntry(i);
            if (data != null) {

                String species = data.speciesId().value();
                entityData.set(
                        DATA_MIMIC_TEXTURE,
                        "textures/entity/butterfly/butterfly_" + species + ".png");
            }
        } else {
            entityData.set(DATA_MIMIC_TEXTURE, "");
        }
    }

    /**
     * Create a flying navigator for the butterfly.
     *
     * @param level The current level.
     * @return The flying navigation.
     */
    @Override
    @NotNull
    protected PathNavigation createNavigation(@NotNull Level level) {
        FlyingPathNavigation navigation = new ButterflyFlyingPathNavigation(this, level);

        ButterflyData data = getData();
        if (data != null) {
            switch (data.speed()) {
                case SLOW -> navigation.setSpeedModifier(0.8);
                case MODERATE -> navigation.setSpeedModifier(1.0);
                case FAST -> navigation.setSpeedModifier(1.2);
            }
        }

        return navigation;
    }

    /**
     * Accessor to help get butterfly data when needed.
     *
     * @return A valid butterfly data entry.
     */
    @Nullable
    public ButterflyData getData() {
        if (this.data == null) {
            this.data = ButterflyRegistry.getButterflyDataForEntity(this);
        }

        return this.data;
    }

    /**
     * Handle an event from the server. Spawns particles when mud puddling.
     *
     * @param eventId The ID of the event.
     */
    @Override
    public void handleEntityEvent(byte eventId) {
        if (eventId == 38) {
            double d0 = this.random.nextGaussian() * 0.02;
            double d1 = this.random.nextGaussian() * 0.02;
            double d2 = this.random.nextGaussian() * 0.02;
            level().addParticle(
                            ParticleTypes.HAPPY_VILLAGER,
                            this.getRandomX(1.0),
                            this.getRandomY() + 0.5,
                            this.getRandomZ(1.0),
                            d0,
                            d1,
                            d2);
        } else {
            super.handleEntityEvent(eventId);
        }
    }

    /**
     * Controls when a flapping event should be emitted.
     *
     * @return TRUE when a flapping event should be emitted.
     */
    @Override
    protected boolean isFlapping() {
        return this.tickCount % TICKS_PER_FLAP == 0;
    }

    /**
     * Overrides how an entity handles triggers such as tripwires and pressure plates. Butterflies
     * aren't heavy enough to trigger either.
     *
     * @return Always TRUE, so butterflies ignore block triggers.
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

    /**
     * Override this to control if an entity can be pushed or not. Butterflies can't be pushed by
     * other entities.
     *
     * @return Always FALSE, so butterflies cannot be pushed.
     */
    @Override
    public boolean isPushable() {
        return false;
    }

    /**
     * Butterflies are never on a climbable block.
     *
     * @return Always false.
     */
    public boolean onClimbable() {
        return false;
    }

    /**
     * Override to read any additional save data.
     *
     * @param tag The tag containing the entity's save data.
     */
    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        // Get the landing direction
        if (tag.contains(DIRECTION)) {
            String name = tag.getString(DIRECTION);
            Direction direction = Direction.byName(name);
            if (direction != null) {
                this.entityData.set(DATA_DIRECTION, direction);
            }
        }

        // Get the fertile state.
        if (tag.contains(IS_FERTILE)) {
            this.entityData.set(DATA_IS_FERTILE, tag.getBoolean(IS_FERTILE));
        }

        // Get the landed state.
        if (tag.contains(LANDED)) {
            this.entityData.set(DATA_LANDED, tag.getBoolean(LANDED));
        }

        // Get the number of remaining eggs.
        if (tag.contains(NUM_EGGS)) {
            this.entityData.set(DATA_NUM_EGGS, tag.getInt(NUM_EGGS));
        }
    }

    /** Register the goals for the entity. */
    @Override
    protected void registerGoals() {
        super.registerGoals();

        ButterflyData butterflyData = getData();

        // Some butterflies are fearless.
        if (butterflyData != null && !butterflyData.hasTrait(ButterflyTrait.FEARLESS)) {

            // Some butterflies are not scared of cats.
            Predicate<LivingEntity> predicateOnAvoidEntity = Butterfly::isScaredOfEverything;
            if (butterflyData.hasTrait(ButterflyTrait.CATFRIEND)) {
                predicateOnAvoidEntity = Butterfly::isNotScaredOfCats;
            }

            // Some butterflies can mimic others.
            if (butterflyData.hasTrait(ButterflyTrait.MIMICRY)) {
                this.goalSelector.addGoal(
                        1,
                        new ButterflyMimicGoal(
                                this, LivingEntity.class, 10.0F, 2.2, 2.2, predicateOnAvoidEntity));
            } else {
                this.goalSelector.addGoal(
                        1,
                        new AvoidEntityGoal<>(
                                this, LivingEntity.class, 10.0F, 2.2, 2.2, predicateOnAvoidEntity));
            }
        }

        this.goalSelector.addGoal(2, new ButterflyLayEggGoal(this, 0.8, 8, 8));
        this.goalSelector.addGoal(2, new ButterflyMatingGoal(this, 1.1, 8));

        // Pollination can be configured to be off.
        if (ButterfliesConfig.Common.enablePollination.get()) {
            if (butterflyData != null) {
                switch (butterflyData.plantEffect()) {
                    case NONE:
                        break;

                    case POLLINATE:
                        this.goalSelector.addGoal(3, new ButterflyPollinateGoal(this, 0.8d, 8, 8));
                        break;

                    case CONSUME:
                        this.goalSelector.addGoal(3, new ButterflyConsumeGoal(this, 0.8d, 8, 8));
                        break;
                }
            }
        }

        if (butterflyData != null && butterflyData.eggMultiplier() != EggMultiplier.NONE) {
            this.goalSelector.addGoal(3, new ButterflyFeedGoal(this, 0.8d, 8, 8));
        }

        this.goalSelector.addGoal(4, new ButterflyMudPuddlingGoal(this, 0.8, 8, 8));
        this.goalSelector.addGoal(6, new ButterflyRestGoal(this, 0.8, 8, 8));

        // Heath butterflies and moths are drawn to light.
        if (butterflyData != null
                && (butterflyData.type() == ButterflyType.MOTH
                        || butterflyData.hasTrait(ButterflyTrait.MOTHWANDERER))) {
            this.goalSelector.addGoal(8, new MothWanderGoal(this, 1.0));
        }

        // Butterflies use targets to select mates.
        this.targetSelector.addGoal(
                0,
                new NearestAttackableTargetGoal<>(this, Butterfly.class, true, this::isValidMate));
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
     * Set whether the butterfly can lay an egg.
     *
     * @param isFertile Whether the butterfly is fertile.
     */
    public void setIsFertile(boolean isFertile) {
        entityData.set(DATA_IS_FERTILE, isFertile);
    }

    /**
     * Set a butterfly to landed.
     *
     * @param landingBlockPosition The position of the block the butterfly has landed on.
     */
    public void setLanded(BlockPos landingBlockPosition) {

        switch (this.getLandedDirection()) {
            case DOWN -> this.setPos(this.getX(), landingBlockPosition.getY() + 1.0, this.getZ());
            case UP -> this.setPos(this.getX(), landingBlockPosition.getY() - 0.01, this.getZ());
            case NORTH -> this.setPos(this.getX(), this.getY(), landingBlockPosition.getZ() + 1.0);
            case SOUTH -> this.setPos(this.getX(), this.getY(), landingBlockPosition.getZ() - 0.01);
            case WEST -> this.setPos(landingBlockPosition.getX() + 1.0, this.getY(), this.getZ());
            case EAST -> this.setPos(landingBlockPosition.getX() - 0.01, this.getY(), this.getZ());
        }

        entityData.set(DATA_LANDED, true);
    }

    /**
     * Set the direction of the surface the butterfly has landed on.
     *
     * @param direction The surface direction.
     */
    public void setLandedDirection(Direction direction) {
        this.entityData.set(DATA_DIRECTION, direction);
    }

    /**
     * Set that the butterfly is mud puddling. Sends a message to the client so an effect will be
     * rendered.
     */
    public void setMudPuddling() {
        if (this.random.nextInt(10) == 0) {
            level().broadcastEntityEvent(this, (byte) 38);
        }
    }

    /** Set a butterfly to not landed. */
    public void setNotLanded() {
        entityData.set(DATA_LANDED, false);
    }

    /**
     * Set the number of eggs this butterfly can lay.
     *
     * @param numEggs The number of eggs remaining. This will be clamped, so it can't drop below
     *     zero.
     */
    public void setNumEggs(int numEggs) {
        entityData.set(DATA_NUM_EGGS, Math.max(0, numEggs));
    }

    /**
     * Set the goal state displayed when debugging.
     *
     * @param goalState The current goal state.
     */
    public void setGoalState(String goalState) {
        entityData.set(DATA_GOAL_STATE, goalState);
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
     * Use custom travel code for flying creatures.
     *
     * @param velocity The current velocity.
     */
    @Override
    public void travel(@NotNull Vec3 velocity) {
        EntityBehaviours.travel(this, velocity, this.getBlockPosBelowThatAffectsMyMovement());
    }

    /** Reduce the number of eggs the butterfly can lay by 1. */
    public void useEgg() {
        setNumEggs(getNumEggs() - 1);
    }

    /**
     * Butterflies don't take fall damage.
     *
     * @param fallDistance The distance the entity has fallen.
     * @param onGround Whether the entity is on the ground.
     * @param blockState The current block state.
     * @param blockPos The current position.
     */
    @Override
    protected void checkFallDamage(
            double fallDistance,
            boolean onGround,
            @NotNull BlockState blockState,
            @NotNull BlockPos blockPos) {
        // No-op
    }

    /** A custom step for the AI update loop. */
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();

        // If the butterfly gets too old it will die. This won't happen if it
        // has been set to persistent (e.g. by using a name tag).
        if (ButterfliesConfig.Common.enableLifespan.get()) {
            ButterflyData butterflyData = getData();
            if (butterflyData != null
                    && butterflyData.getOverallLifeSpan() != ButterflyLifespan.IMMORTAL) {
                if (!this.isPersistenceRequired()
                        && this.getAge() >= 0
                        && this.random.nextInt(0, 15) == 0) {

                    // Check for aged variants
                    int agedIndex = butterflyData.getAgedButterflyIndex();
                    if (agedIndex != butterflyData.butterflyIndex()) {
                        ButterflyData data = ButterflyRegistry.getEntry(agedIndex);
                        if (data != null) {
                            ResourceLocation newLocation = data.getButterflyEntity();
                            Butterfly.spawnFree(this.level(), newLocation, this.blockPosition());
                            this.remove(RemovalReason.DISCARDED);
                        }
                    } else {
                        this.kill();
                    }
                }
            }
        }

        //  Don't do this unless the debug information flag is set.
        if (ButterfliesConfig.Server.debugInformation.get()) {
            StringBuilder debugOutput = new StringBuilder();
            WrappedGoal[] runningGoals = goalSelector.getRunningGoals().toArray(WrappedGoal[]::new);

            for (WrappedGoal goal : runningGoals) {
                debugOutput.append(goal.getGoal());
                debugOutput.append(" / ");
            }

            setGoalState(debugOutput.toString());
        }
    }

    /** Override to define extra data to be synced between server and client. */
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_DIRECTION, Direction.DOWN);
        this.entityData.define(DATA_IS_FERTILE, false);
        this.entityData.define(DATA_LANDED, false);
        this.entityData.define(DATA_NUM_EGGS, 1);
        this.entityData.define(DATA_GOAL_STATE, "");
        this.entityData.define(DATA_MIMIC_TEXTURE, "");
    }

    /**
     * Override to change how pushing other entities affects them. Butterflies don't push other
     * entities.
     *
     * @param otherEntity The other entity pushing/being pushed.
     */
    @Override
    protected void doPush(@NotNull Entity otherEntity) {
        // No-op
    }

    /**
     * Override to control what kind of movement events the entity will emit. Butterflies will not
     * emit sounds.
     *
     * @return Movement events only.
     */
    @NotNull
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.EVENTS;
    }

    /**
     * Get the texture to use for rendering.
     *
     * @return The resource location of the texture.
     */
    public ResourceLocation getTexture() {
        String mimicTexture = entityData.get(DATA_MIMIC_TEXTURE);
        if (!mimicTexture.isEmpty()) {
            return new ResourceLocation(ButterfliesMod.MOD_ID, mimicTexture);
        }

        return this.texture;
    }

    /**
     * Return an ambient sound for the caterpillar. If the sound doesn't exist it just won't play.
     *
     * @return A reference to the ambient sound.
     */
    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        if (getIsActive()) {
            ButterflyData butterflyData = getData();
            if (butterflyData != null && butterflyData.butterflySounds()) {
                return SoundEvent.createVariableRangeEvent(
                        new ResourceLocation(
                                ButterfliesMod.MOD_ID, ButterflyRegistry.getSpeciesString(this)));
            }
        }

        return super.getAmbientSound();
    }

    /**
     * Override to control an entity's relative volume. Butterflies are almost silent.
     *
     * @return A low volume.
     */
    @Override
    protected float getSoundVolume() {
        return 0.2f;
    }

    /**
     * Create a bounding box that respects landing direction.
     *
     * @return The butterfly's bounding box.
     */
    @NotNull
    @Override
    protected AABB makeBoundingBox() {
        Vec3 pos = this.position();
        double halfWidth = getBbWidth() * 0.5;
        double height = getBbHeight();

        if (!getIsLanded()) {
            return standingBox(pos.x, pos.y, pos.z, halfWidth, height);
        }

        return switch (getLandedDirection()) {
            case NORTH ->
                    new AABB(
                            pos.x - halfWidth,
                            pos.y - halfWidth,
                            pos.z,
                            pos.x + halfWidth,
                            pos.y + halfWidth,
                            pos.z + height);

            case SOUTH ->
                    new AABB(
                            pos.x - halfWidth,
                            pos.y - halfWidth,
                            pos.z,
                            pos.x + halfWidth,
                            pos.y + halfWidth,
                            pos.z - height);

            case EAST ->
                    new AABB(
                            pos.x,
                            pos.y - halfWidth,
                            pos.z - halfWidth,
                            pos.x - height,
                            pos.y + halfWidth,
                            pos.z + halfWidth);

            case WEST ->
                    new AABB(
                            pos.x,
                            pos.y - halfWidth,
                            pos.z - halfWidth,
                            pos.x + height,
                            pos.y + halfWidth,
                            pos.z + halfWidth);

            case UP ->
                    new AABB(
                            pos.x - halfWidth,
                            pos.y,
                            pos.z - halfWidth,
                            pos.x + halfWidth,
                            pos.y - height,
                            pos.z + halfWidth);

            case DOWN -> standingBox(pos.x, pos.y, pos.z, halfWidth, height);
        };
    }

    /**
     * Override to change how pushing other entities affects them. Butterflies don't push other
     * entities.
     */
    @Override
    protected void pushEntities() {
        // No-op
    }

    /**
     * Check if this is a Peacemaker Butterfly.
     *
     * @param location The resource location of the Butterfly entity.
     * @return True if this is a peacemaker butterfly.
     */
    private static boolean isPeacemaker(ResourceLocation location) {
        ButterflyData data = ButterflyRegistry.getEntry(location);
        if (data != null) {
            return data.hasTrait(ButterflyTrait.PEACEMAKER);
        }

        return false;
    }

    /**
     * Play the sound for releasing a butterfly.
     *
     * @param level The current level.
     * @param position The position to release the entity to.
     */
    private static void playReleaseSound(Level level, BlockPos position) {
        level.playSound(
                null,
                position.getX(),
                position.getY(),
                position.getZ(),
                SoundEvents.PLAYER_ATTACK_WEAK,
                SoundSource.NEUTRAL,
                1.0f,
                1.0f);
    }

    /**
     * Used to spawn a butterfly into the world.
     *
     * @param level The current level.
     * @param location The type of butterfly to release.
     * @param position The current position of the player.
     * @param persistent True if the butterfly is persistent/immortal.
     */
    private static void spawn(
            Level level, ResourceLocation location, BlockPos position, boolean persistent) {

        EntityType<?> entityType = ForgeRegistries.ENTITY_TYPES.getValue(location);
        if (entityType == null) {
            return;
        }

        Entity entity = entityType.create(level);
        if (!(entity instanceof Butterfly butterfly)) {
            return;
        }

        butterfly.moveTo(
                position.getX() + 0.45D,
                position.getY() + 0.2D,
                position.getZ() + 0.5D,
                0.0F,
                0.0F);

        butterfly.setYBodyRot(level.random.nextFloat());

        butterfly.finalizeSpawn(
                (ServerLevel) level,
                level.getCurrentDifficultyAt(position),
                MobSpawnType.NATURAL,
                null,
                null);

        ButterflyData data = butterfly.getData();
        if (persistent
                || (data != null && data.getOverallLifeSpan() == ButterflyLifespan.IMMORTAL)) {
            butterfly.setInvulnerable(true);
            butterfly.setPersistenceRequired();
        }

        level.addFreshEntity(butterfly);
    }

    /**
     * Check if the target entity is a valid mate.
     *
     * @param other The other entity to check.
     * @return TRUE if the target entity can mate with the butterfly.
     */
    private boolean isValidMate(LivingEntity other) {
        if (other instanceof Butterfly butterfly) {

            if (butterfly.getNumEggs() > 0 && !butterfly.getIsFertile()) {
                int butterflyIndex = butterfly.getButterflyIndex();

                // Warm and cold variants can mate with each other.
                ButterflyData butterflyData = this.getData();
                if (butterflyData != null) {
                    return butterflyIndex == butterflyData.getMateButterflyIndex()
                            || butterflyIndex == butterflyData.getWarmButterflyIndex()
                            || butterflyIndex == butterflyData.getColdButterflyIndex();
                }
            }
        }

        return false;
    }

    /**
     * Helper method to create a default bounding box.
     *
     * @param x The x-position.
     * @param y The y-position.
     * @param z The z-position.
     * @param halfWidth Half the width of the entity.
     * @param height The height of the entity.
     * @return The new bounding box.
     */
    private static AABB standingBox(double x, double y, double z, double halfWidth, double height) {
        return new AABB(x - halfWidth, y, z - halfWidth, x + halfWidth, y + height, z + halfWidth);
    }
}
