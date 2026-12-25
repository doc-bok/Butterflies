package com.bokmcdok.butterflies.world.block;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public abstract class BottledEntityBlock<T extends Entity> extends Block {

    //  The bottle's "model".
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(5.0, 0.0, 5.0, 10.0, 1.0, 10.0),
            Block.box(4.0, 1.0, 4.0, 11.0, 2.0, 11.0),
            Block.box(3.0, 2.0, 3.0, 12.0, 6.0, 12.0),
            Block.box(4.0, 6.0, 4.0, 11.0, 7.0, 11.0),
            Block.box(5.0, 7.0, 5.0, 10.0, 8.0, 10.0),
            Block.box(6.0, 8.0, 6.0, 9.0, 10.0, 9.0),
            Block.box(5.0, 10.0, 5.0, 10.0, 12.0, 10.0),
            Block.box(6.0, 12.0, 6.0, 9.0, 13.0, 9.0));

    //  The index of the butterfly species.
    private final int butterflyIndex;

    // The entity's class
    private final Class<T> entityClass;

    /**
     * Create a butterfly block
     */
    public BottledEntityBlock(Properties properties,
                              int butterflyIndex,
                              Class<T> entityClass) {
        super(properties);

        this.butterflyIndex = butterflyIndex;
        this.entityClass = entityClass;
    }

    /**
     * Get the shape of the block.
     * @param blockState The current block state.
     * @param blockGetter Access to the block.
     * @param position The block's position.
     * @param collisionContext The collision context we are fetching for.
     * @return The block's bounding box.
     */
    @NotNull
    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(@NotNull BlockState blockState,
                               @NotNull BlockGetter blockGetter,
                               @NotNull BlockPos position,
                               @NotNull CollisionContext collisionContext) {
        return SHAPE;
    }

    /**
     * Called when the block is replaced with another block
     * @param newState The new block state.
     * @param level The current level.
     * @param position The block's position.
     * @param oldState The original block state.
     * @param isMoving True if the block is moving.
     */
    @SuppressWarnings("deprecation")
    @Override
    public void onPlace(@NotNull BlockState newState,
                        @NotNull Level level,
                        @NotNull BlockPos position,
                        @NotNull BlockState oldState,
                        boolean isMoving) {

        super.onPlace(newState, level, position, oldState, isMoving);

        if (level.isClientSide || oldState.is(newState.getBlock())) {
            return;
        }

        ResourceLocation entity = getContainedEntityId(this.butterflyIndex);
        if (entity != null) {
            spawnBottledEntity(level, entity, position);
        }
    }

    /**
     * Called when the block is replaced with another block
     * @param oldState The original block state.
     * @param level The current level.
     * @param position The block's position.
     * @param newState The new block state.
     * @param isMoving True if the block is moving.
     */
    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(@NotNull BlockState oldState,
                         @NotNull Level level,
                         @NotNull BlockPos position,
                         @NotNull BlockState newState,
                         boolean isMoving) {

        if (!level.isClientSide && !oldState.is(newState.getBlock())) {
            removeEntity(level, position);
        }

        super.onRemove(oldState, level, position, newState,isMoving);
    }

    /**
     * Helper method to get the entity from an item stack
     * @return The entity held in this item, if any.
     */
    protected abstract ResourceLocation getContainedEntityId(int butterflyIndex);

    /**
     * Spawn a bottled entity.
     * @param level The current level.
     * @param entity The resource location of the entity to spawn.
     * @param position The position to spawn the entity.
     */
    protected abstract void spawnBottledEntity(@NotNull Level level,
                                               @NotNull ResourceLocation entity,
                                               @NotNull BlockPos position);

    /**
     * Removes a butterfly for the specified reason.
     * @param level The current level.
     * @param position The block's position.
     */
    private void removeEntity(LevelAccessor level, BlockPos position) {
        AABB aabb = new AABB(position);
        List<T> butterflies = level.getEntitiesOfClass(entityClass, aabb);
        for(T i : butterflies) {
            i.remove(Entity.RemovalReason.DISCARDED);
        }
    }
}
