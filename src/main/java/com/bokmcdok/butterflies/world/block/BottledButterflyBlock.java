package com.bokmcdok.butterflies.world.block;

import com.bokmcdok.butterflies.world.entity.animal.Butterfly;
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

/**
 * A Bottled Butterfly block that holds a butterfly.
 */
public class BottledButterflyBlock extends Block implements ButterflyContainer {

    private static final String NAME = "block.butterflies.bottled_butterfly";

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

    /**
     * Create a butterfly block
     */
    public BottledButterflyBlock(Properties properties,
                                 int butterflyIndex) {
        super(properties);

        this.butterflyIndex = butterflyIndex;
    }

    @Override
    public int getButterflyIndex() {
        return butterflyIndex;
    }

    /**
     * Overridden so we can use a single localization string for all instances.
     * @return The description ID, which is a reference to the localization
     *         string.
     */
    @NotNull
    @Override
    public String getDescriptionId() {
        return NAME;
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

        ResourceLocation entity = getContainedButterflyEntityId();
        if (entity != null) {
            Butterfly.spawnBottled(level, entity, position);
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
            removeButterfly(level, position);
        }

        super.onRemove(oldState, level, position, newState,isMoving);
    }

    /**
     * Removes a butterfly for the specified reason.
     * @param level The current level.
     * @param position The block's position.
     */
    private void removeButterfly(LevelAccessor level, BlockPos position) {
        AABB aabb = new AABB(position);
        List<Butterfly> butterflies = level.getEntitiesOfClass(Butterfly.class, aabb);
        for(Butterfly i : butterflies) {
            i.remove(Entity.RemovalReason.DISCARDED);
        }
    }
}
