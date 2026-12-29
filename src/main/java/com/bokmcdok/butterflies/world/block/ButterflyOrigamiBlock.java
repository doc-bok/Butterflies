package com.bokmcdok.butterflies.world.block;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** A class to represent a placed butterfly origami block. */
public class ButterflyOrigamiBlock extends Block {

    // The block's orientation property.
    public static final EnumProperty<FrontAndTop> ORIENTATION = BlockStateProperties.ORIENTATION;

    // The various shapes.
    private static final Map<Direction, VoxelShape> SHAPES =
            Collections.unmodifiableMap(
                    Util.make(
                            new EnumMap<>(Direction.class),
                            map -> {
                                map.put(Direction.UP, Block.box(1.0, 0.0, 1.0, 15.0, 4.0, 15.0));
                                map.put(
                                        Direction.DOWN,
                                        Block.box(1.0, 12.0, 1.0, 15.0, 16.0, 15.0));
                                map.put(
                                        Direction.NORTH,
                                        Block.box(1.0, 1.0, 12.0, 15.0, 15.0, 16.0));
                                map.put(Direction.SOUTH, Block.box(1.0, 1.0, 0.0, 15.0, 15.0, 4.0));
                                map.put(Direction.EAST, Block.box(0.0, 1.0, 1.0, 4.0, 15.0, 15.0));
                                map.put(
                                        Direction.WEST,
                                        Block.box(12.0, 1.0, 1.0, 16.0, 15.0, 15.0));
                            }));

    /** Construction */
    public ButterflyOrigamiBlock() {
        super(
                Properties.of()
                        .ignitedByLava()
                        .noCollission()
                        .pushReaction(PushReaction.DESTROY)
                        .strength(0.5F, 2.5F)
                        .sound(SoundType.PINK_PETALS));

        this.registerDefaultState(
                this.defaultBlockState().setValue(ORIENTATION, FrontAndTop.NORTH_UP));
    }

    /**
     * Determines whether the block can stay placed.
     *
     * @param blockState The current block state.
     * @param levelReader Access to the level.
     * @param pos The block's position.
     * @return TRUE if the block can survive, FALSE otherwise.
     */
    @Override
    @SuppressWarnings("deprecation")
    public boolean canSurvive(
            @NotNull BlockState blockState,
            @NotNull LevelReader levelReader,
            @NotNull BlockPos pos) {
        Direction direction = blockState.getValue(ORIENTATION).front();
        BlockPos blockPos = pos.relative(direction.getOpposite());
        return levelReader.getBlockState(blockPos).isFaceSturdy(levelReader, blockPos, direction);
    }

    /**
     * Get the shape of an origami block for collision detection.
     *
     * @param blockState The block state.
     * @param blockGetter Accessor to world blocks.
     * @param pos The position of the block.
     * @param collisionContext The context for this collision.
     * @return The shape of the block.
     */
    @NotNull
    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(
            @NotNull BlockState blockState,
            @NotNull BlockGetter blockGetter,
            @NotNull BlockPos pos,
            @NotNull CollisionContext collisionContext) {
        Direction direction = blockState.getValue(ORIENTATION).front();
        VoxelShape shape = SHAPES.get(direction);
        return shape == null ? Block.box(1.0, 0.0, 1.0, 15.0, 4.0, 15.0) : shape;
    }

    /**
     * Get the default direction depending on where the player placed the origami.
     *
     * @param context The context for the block place action.
     * @return The new block state.
     */
    @Nullable
    @Override
    public BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        Direction top =
                face.getAxis() == Direction.Axis.Y
                        ? context.getHorizontalDirection()
                        : Direction.UP;
        return defaultBlockState().setValue(ORIENTATION, FrontAndTop.fromFrontAndTop(face, top));
    }

    /**
     * Mirrors the block. Used by /clone.
     *
     * @param state The current block state.
     * @param mirror The direction to mirror.
     * @return An updated block state.
     */
    @NotNull
    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(@NotNull BlockState state, @NotNull Mirror mirror) {
        return state.setValue(ORIENTATION, mirror.rotation().rotate(state.getValue(ORIENTATION)));
    }

    /**
     * Rotates the block. Used by /clone.
     *
     * @param state The current block state.
     * @param rotation The rotation to apply.
     * @return The updated block state.
     */
    @NotNull
    @Override
    @SuppressWarnings("deprecation")
    public BlockState rotate(@NotNull BlockState state, @NotNull Rotation rotation) {
        return state.setValue(ORIENTATION, rotation.rotation().rotate(state.getValue(ORIENTATION)));
    }

    /**
     * Called on a block update.
     *
     * @param state The current block state.
     * @param direction The direction of the block update.
     * @param otherBlockState The state of the block that caused the update.
     * @param level The current level.
     * @param thisPosition The current block position.
     * @param otherPosition The position of the block that caused the update.
     * @return The updated block state.
     */
    @NotNull
    @Override
    @SuppressWarnings("deprecation")
    public BlockState updateShape(
            @NotNull BlockState state,
            @NotNull Direction direction,
            @NotNull BlockState otherBlockState,
            @NotNull LevelAccessor level,
            @NotNull BlockPos thisPosition,
            @NotNull BlockPos otherPosition) {
        if (direction.getOpposite() == state.getValue(ORIENTATION).front()
                && !state.canSurvive(level, thisPosition)) {
            return Blocks.AIR.defaultBlockState();
        }

        return super.updateShape(
                state, direction, otherBlockState, level, thisPosition, otherPosition);
    }

    /**
     * Create the basic definition for the block state.
     *
     * @param blockStateBuilder The builder being used to create the block state.
     */
    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> blockStateBuilder) {
        blockStateBuilder.add(ORIENTATION);
    }
}
