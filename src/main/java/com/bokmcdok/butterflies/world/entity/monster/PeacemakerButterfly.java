package com.bokmcdok.butterflies.world.entity.monster;

import com.bokmcdok.butterflies.ButterfliesMod;
import com.bokmcdok.butterflies.event.entity.living.MobSpawnEventListener;
import com.bokmcdok.butterflies.registries.ItemRegistry;
import com.bokmcdok.butterflies.config.ButterfliesConfig;
import com.bokmcdok.butterflies.world.entity.DebugInfoSupplier;
import com.bokmcdok.butterflies.world.entity.EntityBehaviours;
import com.bokmcdok.butterflies.world.entity.PeacemakerEntity;
import com.bokmcdok.butterflies.world.entity.ai.navigation.ButterflyFlyingPathNavigation;
import net.minecraft.core.BlockPos;
import com.bokmcdok.butterflies.world.entity.npc.PeacemakerWanderingTrader;
import com.bokmcdok.butterflies.world.entity.npc.PeacemakerVillager;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

public class PeacemakerButterfly
        extends Monster
        implements DebugInfoSupplier, PeacemakerEntity {

    // Data accessors
    protected static final EntityDataAccessor<String> DATA_DEBUG_INFO =
            SynchedEntityData.defineId(PeacemakerButterfly.class, EntityDataSerializers.STRING);
    protected static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_FRIEND;


    // Constants for Peacemaker Butterfly attributes.
    private static final double PEACEMAKER_BUTTERFLY_ATTACK_DAMAGE = 3.0d;
    private static final double PEACEMAKER_BUTTERFLY_HEALTH = 6.0d;
    private static final double PEACEMAKER_BUTTERFLY_SPEED = 0.9d;
    private static final double PEACEMAKER_TEMPT_RANGE = 10.0d;

    /**
     * Generates attributes for the Peacemaker Butterfly.
     * @return A builder containing the mob's attributes.
     */
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.ATTACK_DAMAGE, PEACEMAKER_BUTTERFLY_ATTACK_DAMAGE)
                .add(Attributes.MAX_HEALTH, PEACEMAKER_BUTTERFLY_HEALTH)
                .add(Attributes.FLYING_SPEED, PEACEMAKER_BUTTERFLY_SPEED)
                .add(Attributes.MOVEMENT_SPEED, PEACEMAKER_BUTTERFLY_SPEED * 5d)
                .add(Attributes.TEMPT_RANGE, PEACEMAKER_TEMPT_RANGE);
    }

    /**
     * Respawns a peacemaker butterfly after its host has died
     * @param entity The host entity
     */
    public static void spawn(LivingEntity entity) {
        Level level = entity.level();
        if (!level.isClientSide()) {
            spawn((ServerLevel) level, entity.blockPosition());
        }
    }

    /**
     * Try to possess a specific entity.
     * @param level The current level accessor (WorldGen, ServerLevel, etc.)
     * @param entity The entity to try and possess.
     * @param spawnType The type of spawn that we are trying to possess.
     * @return TRUE if the entity is successfully possessed.
     */
    public static boolean tryPossess(ServerLevelAccessor level,
                                     LivingEntity entity,
                                     EntitySpawnReason spawnType) {

        // Peacemaker butterflies can be disabled via a config.
        if (!ButterfliesConfig.Common.enableHostileButterflies.get()) {
            return false;
        }

        // Entities can't be born with butterflies.
        if (spawnType == EntitySpawnReason.BREEDING) {
            return false;
        }

        // Don't infest entities if they are already infested.
        if (entity instanceof PeacemakerEntity) {
            return false;
        }

        // Only villagers, wandering traders, and pillagers can be infested.
        if (entity instanceof Villager villager) {
            if (villager.getRandom().nextInt(1000) < ButterfliesConfig.Common.villagerPossessionChance.get()) {
                return possess(level, villager);
            }
        } else if (entity instanceof WanderingTrader wanderingTrader) {
            if (wanderingTrader.getRandom().nextInt(1000) < ButterfliesConfig.Common.wanderingTraderPossessionChance.get()) {
                return possess(level, wanderingTrader);
            }
        } else if (entity instanceof Raider raider) {
            if (raider.getRandom().nextInt(1000) < ButterfliesConfig.Common.illagerPossessionChance.get()) {
                return possess(level, raider);
            }
        }

        return false;
    }

    /**
     * Spawns a peacemaker butterfly at the specified position.
     * @param level The current level.
     * @param position The position to spawn the butterfly.
     */
    @SuppressWarnings("unchecked")
    public static void spawn(ServerLevel level,
                             BlockPos position) {

        final ResourceLocation PEACEMAKER_BUTTERFLY =
                ResourceLocation.fromNamespaceAndPath(ButterfliesMod.MOD_ID, "peacemaker_butterfly");

        Optional<Holder.Reference<EntityType<?>>> entityType =
                BuiltInRegistries.ENTITY_TYPE.get(PEACEMAKER_BUTTERFLY);

        if (entityType.isPresent()) {
            EntityType<PeacemakerButterfly> entityTypeValue =
                    (EntityType<PeacemakerButterfly>) entityType.get().value();

            Entity newEntity = entityTypeValue.create(level, EntitySpawnReason.NATURAL);

            if (newEntity instanceof PeacemakerButterfly butterfly) {
                butterfly.setPos(position.getCenter());


                butterfly.finalizeSpawn(level,
                        level.getCurrentDifficultyAt(butterfly.getOnPos()),
                        EntitySpawnReason.CONVERSION,
                        null);

                level.addFreshEntity(butterfly);
            }
        }
    }

    /**
     * Construction
     * @param entityType The type of this entity.
     * @param level The currently loaded level.
     */
    public PeacemakerButterfly(EntityType<? extends Monster> entityType,
                               Level level) {
        super(entityType, level);

        // Setup for a flying mob.
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
    }

    /**
     * Overrides how fall damage is applied to the entity. Butterflies ignore
     * all fall damage.
     * @param fallDistance The distance fallen.
     * @param blockModifier The damage modifier for the block landed on.
     * @param damageSource The source of the damage.
     * @return Always false, as no damage is applied.
     */
    @Override
    public boolean causeFallDamage(double fallDistance,
                                   float blockModifier,
                                   @NotNull DamageSource damageSource) {
        return false;
    }

    /**
     * Set persistence if we are spawning from a spawn egg.
     * @param levelAccessor Access to the level.
     * @param difficulty The local difficulty.
     * @param spawnType The type of spawn.
     * @param groupData The group data.
     * @return The updated group data.
     */
    @SuppressWarnings("deprecation")
    @Override
    public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor levelAccessor,
                                        @NotNull DifficultyInstance difficulty,
                                        @NotNull EntitySpawnReason spawnType,
                                        @Nullable SpawnGroupData groupData) {
        if (spawnType == EntitySpawnReason.SPAWN_ITEM_USE) {
            setPersistenceRequired();
        }

        return super.finalizeSpawn(levelAccessor, difficulty, spawnType, groupData);
    }

    /**
     * Get debug info for the Peacemaker Butterfly.
     * @return Any info that needs rendering.
     */
    @Override
    public String getDebugInfo() {
        return entityData.get(DATA_DEBUG_INFO);
    }

    /**
     * Handles events sent from the server.
     * @param eventId The ID of the event.
     */
    @Override
    public void handleEntityEvent(byte eventId) {
        if (eventId == 7) {
            this.spawnFriendParticles(true);
        } else if (eventId == 6) {
            this.spawnFriendParticles(false);
        } else {
            super.handleEntityEvent(eventId);
        }
    }

    /**
     * Convert villagers and pillagers to Peacemaker mobs
     * @param level The current level
     * @param victim The entity just "killed"
     */
    @Override
    public boolean killedEntity(@NotNull ServerLevel level,
                                @NotNull LivingEntity victim) {

        // Skip all of this if the entity was already possessed.
        if (!(victim instanceof PeacemakerEntity)) {
            if (victim instanceof Raider raider) {
                possess(level, raider);
                this.remove(RemovalReason.DISCARDED);
            }

            if (victim instanceof Villager villager) {
                possess(level, villager);
                if (!this.isSilent()) {
                    level.levelEvent(null, 1027, this.blockPosition(), 0);
                }

                this.remove(RemovalReason.DISCARDED);
            }

            if (victim instanceof WanderingTrader wanderingTrader) {
                possess(level, wanderingTrader);
                if (!this.isSilent()) {
                    level.levelEvent(null, 1027, this.blockPosition(), 0);
                }

                this.remove(RemovalReason.DISCARDED);
            }
        }

        return super.killedEntity(level, victim);
    }

    /**
     * Handles a player attempting to feed a Peacemaker Butterfly.
     * @param player The player interacting with the entity.
     * @param hand The hand they are using.
     * @return The result of the interaction.
     */
    @NotNull
    @Override
    public InteractionResult mobInteract(@NotNull Player player,
                                         @NotNull InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        Level level = level();
        if (level.isClientSide()) {
            boolean shouldConsume =
                    this.getFriendUUID() != player.getUUID() &&
                    itemStack.is(ItemRegistry.PEACEMAKER_HONEY_BOTTLE.get());
            return shouldConsume ? InteractionResult.CONSUME : InteractionResult.PASS;
        }

        if (itemStack.is(ItemRegistry.PEACEMAKER_HONEY_BOTTLE.get())) {
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
            }

            if (this.random.nextInt(3) == 0) {
                this.setFriendUUID(player.getUUID());
                this.navigation.stop();
                this.setTarget(null);
                level.broadcastEntityEvent(this, (byte) 7);
            } else {
                level.broadcastEntityEvent(this, (byte) 6);
            }

            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    /**
     * Peacemaker Butterflies are never on a climbable block.
     * @return Always false.
     */
    public boolean onClimbable() {
        return false;
    }

    /**
     * Use custom travel code for flying creatures.
     * @param velocity The current velocity.
     */
    @Override
    public void travel(@NotNull Vec3 velocity) {
        EntityBehaviours.travel(this, velocity, this.getBlockPosBelowThatAffectsMyMovement());
    }

    /**
     * Peacemaker Butterflies don't take fall damage.
     * @param fallDistance The distance the entity has fallen.
     * @param onGround Whether the entity is on the ground.
     * @param blockState The current block state.
     * @param blockPos The current position.
     */
    @Override
    protected void checkFallDamage(double fallDistance,
                                   boolean onGround,
                                   @NotNull BlockState blockState,
                                   @NotNull BlockPos blockPos) {
        // No-op
    }

    /**
     * Create a flying navigator for the Peacemaker Butterfly. Uses the
     * butterfly navigation class.
     * @param level The current level.
     * @return The flying navigation.
     */
    @Override
    @NotNull
    protected PathNavigation createNavigation(@NotNull Level level) {
        return new ButterflyFlyingPathNavigation(this, level);
    }

    /**
     * A custom step for the AI update loop.
     */
    @Override
    protected void customServerAiStep(@NotNull ServerLevel level) {
        super.customServerAiStep(level);

        //  Don't do this unless the debug information flag is set.
        if (ButterfliesConfig.Server.debugInformation.get()) {
            StringBuilder debugOutput = new StringBuilder();
            WrappedGoal[] runningGoals = goalSelector.getAvailableGoals().toArray(WrappedGoal[]::new);

            for (WrappedGoal goal : runningGoals) {
                debugOutput.append(goal.getGoal());
                debugOutput.append(" / ");
            }

            setDebugInfo(debugOutput.toString());
        }
    }

    /**
     * Override to define extra data to be synced between server and client.
     */
    @Override
    protected void defineSynchedData(@NotNull SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DEBUG_INFO, "");
        builder.define(DATA_FRIEND, Optional.empty());
    }

    /**
     * Get the current friend UUID (if any)
     * @return The UUID of the friend.
     */
    @Nullable
    public UUID getFriendUUID() {
        return this.entityData.get(DATA_FRIEND)
                .map(EntityReference::getUUID)
                .orElse(null);
    }

    /**
     * Set the eye height of the Peacemaker Butterfly. Ensures the bounding box
     * is correct.
     * @return The height of the entity's eyes.
     */
    @Override
    public double getEyeY() {
        return this.position().y + 0.4;
    }

    /**
     * Register the goals for the Peacemaker Butterfly AI.
     */
    @Override
    protected void registerGoals() {

        //  Movement goals
        this.goalSelector.addGoal(0, new FloatGoal(this));
        //this.goalSelector.addGoal(6, new MoveThroughVillageGoal(this, 1.0D, false, 4, () -> false));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomFlyingGoal(this, 1.0D));

        //  Look at goals
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        //  Attack goals
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));

        //  Targets
        this.targetSelector.addGoal(1, (new HurtByTargetGoal(this))
                .setAlertOthers(PeacemakerEntity.class));

        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true,
                (entity, level) -> entity.getUUID() != this.getFriendUUID()));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Raider.class, false,
                PeacemakerEntity::isNotPeacemaker));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false,
                PeacemakerEntity::isNotPeacemaker));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));

        //  Tempt goals
        this.goalSelector.addGoal(1,
                new TemptGoal(
                        this,
                        1.25D,
                        Ingredient.of(ItemRegistry.PEACEMAKER_HONEY_BOTTLE.get()),
                        false));
    }

    /**
     * Finalizes the possession for villager-based entities.
     * @param level The current level.
     * @param unpossessed The unpossessed version of the entity to be removed.
     * @param possessed The possessed version of the entity to replace it with.
     */
    private static boolean finalizePossess(ServerLevelAccessor level,
                                           AbstractVillager unpossessed,
                                           AbstractVillager possessed) {
        possessed.finalizeSpawn(level,
                level.getCurrentDifficultyAt(possessed.blockPosition()),
                EntitySpawnReason.CONVERSION,
                null);

        possessed.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200, 0));

        EventHooks.onLivingConvert(unpossessed, possessed);

        if (!possessed.isSilent()) {
            level.levelEvent(null, 1026, possessed.blockPosition(), 0);
        }

        if (level.addFreshEntity(possessed)) {
            return true;
        }

        // Possession failed. Revert riding changes, if any.
        if (possessed.isPassenger()) {
            Entity entity = possessed.getVehicle();
            possessed.stopRiding();
            if (entity != null) {
                unpossessed.startRiding(entity, true);
            }
        }

        return false;
    }

    /**
     * Convert a raider to one with a butterfly host
     * @param level   The current level
     * @param raider The raider to convert
     */
    private static boolean possess(ServerLevelAccessor level,
                                   Raider raider) {

        // Don't do any of this if the entity is already possessed.
        if (raider instanceof PeacemakerEntity) {
            return false;
        }

        // Don't spawn in PEACEFUL difficulty, and reduce chances of spawn in
        // NORMAL difficulty.
        Difficulty difficulty = level.getDifficulty();
        if (difficulty == Difficulty.NORMAL || difficulty == Difficulty.HARD) {
            if (difficulty != Difficulty.HARD && raider.getRandom().nextBoolean()) {
                return false;
            }

            if (raider instanceof Evoker) {
                return possess(level, raider, "peacemaker_evoker");
            } else if (raider instanceof Illusioner) {
                return possess(level, raider, "peacemaker_illusioner");
            } else if (raider instanceof Pillager) {
                return possess(level, raider, "peacemaker_pillager");
            } else if (raider instanceof Vindicator) {
                return possess(level, raider, "peacemaker_vindicator");
            } else if (raider instanceof Witch) {
                return possess(level, raider, "peacemaker_witch");
            }
        }

        return false;
    }

    /**
     * Convert a Villager to one with a Butterfly host
     * @param level The current level
     * @param villager The villager to convert
     * @return TRUE if the possession succeeds.
     */
    @SuppressWarnings({"unchecked"})
    private static boolean possess(ServerLevelAccessor level,
                                   Villager villager) {

        // Don't do any of this if the villager is already possessed.
        if (villager instanceof PeacemakerEntity) {
            return false;
        }

        Difficulty difficulty = level.getDifficulty();
        if (difficulty == Difficulty.NORMAL || difficulty == Difficulty.HARD) {
            if (difficulty != Difficulty.HARD && villager.getRandom().nextBoolean()) {
                return false;
            }

            ResourceLocation location = ResourceLocation.fromNamespaceAndPath(ButterfliesMod.MOD_ID, "peacemaker_villager");
            Optional<Holder.Reference<EntityType<?>>> entityTypeHolder = BuiltInRegistries.ENTITY_TYPE.get(location);
            if (entityTypeHolder.isPresent()) {
                EntityType<PeacemakerVillager> entityType = (EntityType<PeacemakerVillager>) entityTypeHolder.get().value();

                if (EventHooks.canLivingConvert(villager, entityType, (x) -> {
                })) {
                    PeacemakerVillager peacemakerVillager = MobSpawnEventListener.tryConvertMob(level, villager, entityType, true);
                    if (peacemakerVillager != null) {
                        peacemakerVillager.setVillagerData(villager.getVillagerData());
                        peacemakerVillager.setGossips(villager.getGossips());
                        peacemakerVillager.setOffers(villager.getOffers());
                        peacemakerVillager.setVillagerXp(villager.getVillagerXp());

                        return finalizePossess(level, villager, peacemakerVillager);
                    }
                }
            }
        }

        return false;
    }

    /**
     * Convert a Wandering Trader to one with a Butterfly host
     * @param level The current level
     * @param wanderingTrader The wanderingTrader to convert
     */
    @SuppressWarnings({"unchecked"})
    private static boolean possess(ServerLevelAccessor level,
                                   WanderingTrader wanderingTrader) {

        // Don't do any of this if the trader is already possessed.
        if (wanderingTrader instanceof PeacemakerEntity) {
            return false;
        }

        Difficulty difficulty = level.getDifficulty();
        if (difficulty == Difficulty.NORMAL || difficulty == Difficulty.HARD) {
            if (difficulty != Difficulty.HARD && wanderingTrader.getRandom().nextBoolean()) {
                return false;
            }

            ResourceLocation location = ResourceLocation.fromNamespaceAndPath(ButterfliesMod.MOD_ID, "peacemaker_wandering_trader");
            Optional<Holder.Reference<EntityType<?>>> entityTypeHolder = BuiltInRegistries.ENTITY_TYPE.get(location);
            if (entityTypeHolder.isPresent()) {
                EntityType<PeacemakerWanderingTrader> entityType = (EntityType<PeacemakerWanderingTrader>) entityTypeHolder.get().value();
                if (EventHooks.canLivingConvert(wanderingTrader, entityType, (x) -> {
                })) {
                    PeacemakerWanderingTrader peacemakerWanderingTrader = MobSpawnEventListener.tryConvertMob(level, wanderingTrader, entityType, true);
                    if (peacemakerWanderingTrader != null) {

                        return finalizePossess(level, wanderingTrader, peacemakerWanderingTrader);
                    }
                }
            }
        }

        return false;
    }

    /**
     * Convert a raider to one with a butterfly host
     * @param level    The current level
     * @param raider  The raider to convert
     * @param entityId The ID of the entity
     * @param <T>      The entity class
     */
    @SuppressWarnings({"deprecation", "OverrideOnly", "unchecked"})
    private static <T extends Mob> boolean possess(ServerLevelAccessor level,
                                                   Raider raider,
                                                   String entityId) {

        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(ButterfliesMod.MOD_ID, entityId);
        Optional<Holder.Reference<EntityType<?>>> entityTypeHolder = BuiltInRegistries.ENTITY_TYPE.get(location);
        if (entityTypeHolder.isPresent()) {
            EntityType<T> entityType = (EntityType<T>) entityTypeHolder.get().value();
            if (EventHooks.canLivingConvert(raider, entityType, (x) -> {
            })) {
                T newMob = MobSpawnEventListener.tryConvertMob(level, raider, entityType, true);
                if (newMob != null) {
                    newMob.finalizeSpawn(level,
                            level.getCurrentDifficultyAt(newMob.blockPosition()),
                            EntitySpawnReason.CONVERSION,
                            null);

                    EventHooks.onLivingConvert(raider, newMob);

                    if (!newMob.isSilent()) {
                        level.levelEvent(null, 1026, newMob.blockPosition(), 0);
                    }

                    return level.addFreshEntity(newMob);
                }
            }
        }

        return false;
    }
    
    /**
     * Set the debug info so it can be synchronized with the client for display.
     * @param debugInfo The debug info to set.
     */
    private void setDebugInfo(String debugInfo) {
        entityData.set(DATA_DEBUG_INFO, debugInfo);
    }

    /**
     * Set the friend's UUID.
     * @param uuid The UUID of the friend.
     */
    private void setFriendUUID(@Nullable UUID uuid) {
        this.entityData.set(DATA_FRIEND,
                Optional.ofNullable(uuid).map(EntityReference<LivingEntity>::new));
    }

    /**
     * Spawns particles based on whether the player successfully befriends the
     * Peacemaker Butterfly.
     * @param success True if the befriending attempt succeeds.
     */
    private void spawnFriendParticles(boolean success) {
        ParticleOptions particleType = ParticleTypes.HEART;
        if (!success) {
            particleType = ParticleTypes.SMOKE;
        }

        for(int i = 0; i < 7; ++i) {
            double d0 = this.random.nextGaussian() * 0.02;
            double d1 = this.random.nextGaussian() * 0.02;
            double d2 = this.random.nextGaussian() * 0.02;
            level().addParticle(
                    particleType,
                    this.getRandomX(1.0F),
                    this.getRandomY() + (double)0.5F,
                    this.getRandomZ(1.0F),
                    d0,
                    d1,
                    d2);
        }

    }

    /*
      Static initialisation.
     */
    static {
        DATA_FRIEND = SynchedEntityData.defineId(PeacemakerButterfly.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    }
}
