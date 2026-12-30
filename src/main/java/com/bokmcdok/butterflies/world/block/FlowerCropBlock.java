package com.bokmcdok.butterflies.world.block;

import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

/** Represents a crop that grows into a flower. */
public class FlowerCropBlock extends CropBlock {

    // The shape of the flower.
    // private static final VoxelShape[] SHAPE_BY_AGE;
    private static final VoxelShape[] SHAPE_BY_AGE =
            IntStream.rangeClosed(0, MAX_AGE)
                    .mapToObj(
                            age ->
                                    Block.box(
                                            5.0,
                                            0.0,
                                            5.0,
                                            11.0,
                                            Math.min(2.0 + age * 2.0, 10.0),
                                            11.0))
                    .toArray(VoxelShape[]::new);

    // The flower block the crop will grow into.
    private final Block flowerBlock;

    /**
     * Construction - copy the properties from the flower it will grow into.
     *
     * @param block The flower block.
     */
    public FlowerCropBlock(Block block) {
        super(BlockBehaviour.Properties.copy(block));
        this.flowerBlock = block;
    }

    /**
     * Allow access to the age property for data generation.
     *
     * @return The current age property.
     */
    @Override
    @NotNull
    public IntegerProperty getAgeProperty() {
        return AGE;
    }

    /**
     * Flower crops cannot be cloned or placed, even in creative mode.
     *
     * @param blockGetter The block getter.
     * @param blockPos The block position.
     * @param blockState The block state.
     * @return An empty item stack.
     */
    @NotNull
    @Override
    public ItemStack getCloneItemStack(
            @NotNull BlockGetter blockGetter,
            @NotNull BlockPos blockPos,
            @NotNull BlockState blockState) {
        return ItemStack.EMPTY;
    }

    /**
     * Get the shape of the flower crop.
     *
     * @param blockState The block state.
     * @param blockGetter The block getter.
     * @param blockPos The block position.
     * @param collisionContext The collision context.
     * @return The shape of the crop based on its age.
     */
    @NotNull
    @Override
    public VoxelShape getShape(
            @NotNull BlockState blockState,
            @NotNull BlockGetter blockGetter,
            @NotNull BlockPos blockPos,
            @NotNull CollisionContext collisionContext) {
        Vec3 offset = blockState.getOffset(blockGetter, blockPos);
        return SHAPE_BY_AGE[this.getAge(blockState)].move(offset.x, offset.y, offset.z);
    }

    /**
     * Gets the block state based on the age of the crop. Will convert to a flower when it is fully
     * grown.
     *
     * @param age The age of the crop.
     * @return The updated block state.
     */
    @NotNull
    @Override
    public BlockState getStateForAge(int age) {
        return age == getMaxAge()
                ? this.flowerBlock.defaultBlockState()
                : super.getStateForAge(age);
    }

    /**
     * Flower buds can be placed on any dirt block (grass, dirt, podzol, etc.).
     *
     * @param blockState The block state.
     * @param blockGetter The block getter.
     * @param blockPos The block position.
     * @return TRUE if the crop is on a grass block.
     */
    @Override
    protected boolean mayPlaceOn(
            BlockState blockState, @NotNull BlockGetter blockGetter, @NotNull BlockPos blockPos) {
        return blockState.is(BlockTags.DIRT);
    }
}
