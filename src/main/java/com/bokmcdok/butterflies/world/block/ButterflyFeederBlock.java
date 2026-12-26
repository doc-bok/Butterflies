package com.bokmcdok.butterflies.world.block;

import com.bokmcdok.butterflies.ButterfliesMod;
import com.bokmcdok.butterflies.registries.BlockRegistry;
import com.bokmcdok.butterflies.world.block.entity.ButterflyFeederEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A butterfly feeder block.
 */
public class ButterflyFeederBlock extends BaseEntityBlock {

    // The ID of the block.
    public static final String ID = "butterfly_feeder";

    // The base properties of the block.
    public static final Properties PROPERTIES = BlockBehaviour.Properties.of()
            .mapColor(MapColor.SAND)
            .isRedstoneConductor(BlockRegistry::alwaysFalse)
            .isSuffocating(BlockRegistry::alwaysFalse)
            .isValidSpawn(BlockRegistry::alwaysFalse)
            .isViewBlocking(BlockRegistry::alwaysFalse)
            .noOcclusion()
            .sound(SoundType.BAMBOO)
            .strength(0.3F)
            .setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(ButterfliesMod.MOD_ID, ID)));

    // The codec for the block.
    private static final MapCodec<ButterflyFeederBlock> CODEC =
            simpleCodec((x) -> new ButterflyFeederBlock());

    //  The feeder's "model".
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(14.0,  0.0,  0.0, 16.0, 12.0,  2.0),
            Block.box(14.0,  0.0, 14.0, 16.0, 12.0, 16.0),
            Block.box( 0.0,  0.0, 14.0,  2.0, 12.0, 16.0),
            Block.box( 0.0, 12.0,  0.0, 16.0, 14.0, 16.0),
            Block.box(15.0, 14.0,  0.0, 16.0, 16.0, 16.0),
            Block.box( 0.0, 14.0,  0.0,  1.0, 16.0, 16.0),
            Block.box( 1.0, 14.0, 15.0, 15.0, 16.0, 16.0),
            Block.box( 1.0, 14.0,  0.0, 15.0, 16.0,  1.0),
            Block.box( 0.0,  0.0,  0.0,  2.0, 12.0,  2.0));

    /**
     * Construction.
     */
    public ButterflyFeederBlock() {
        super(PROPERTIES);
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
    public VoxelShape getShape(@NotNull BlockState blockState,
                               @NotNull BlockGetter blockGetter,
                               @NotNull BlockPos position,
                               @NotNull CollisionContext collisionContext) {
        return SHAPE;
    }

    /**
     * Get the codec whatever that is.
     * @return The codec.
     */
    @NotNull
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    /**
     * Get the redstone output level for the block.
     * @param state The current block state.
     * @param level The current level.
     * @param position The block's position.
     * @return The redstone level.
     */
    @Override
    @SuppressWarnings("deprecation")
    public int getAnalogOutputSignal(@NotNull BlockState state,
                                     @NotNull Level level,
                                     @NotNull BlockPos position) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(position));
    }

    /**
     * Tell this block to render as a normal block.
     * @param blockState The current block state.
     * @return Always MODEL.
     */
    @Override
    @NotNull
    public RenderShape getRenderShape(@NotNull BlockState blockState) {
        return RenderShape.MODEL;
    }

    /**
     * Tells the game that this block outputs a redstone signal.
     * @param state The current blockstate.
     * @return Always true.
     */
    @Override
    @SuppressWarnings("deprecation")
    public boolean hasAnalogOutputSignal(@NotNull BlockState state) {
        return true;
    }

    /**
     * Drop the container's items when it is destroyed.
     * @param blockState The current block state.
     * @param level The current level.
     * @param blockPos The block's position.
     * @param newBlockState The new block state.
     * @param isMoving True if the block is moving.
     */
    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(@NotNull BlockState blockState,
                         @NotNull Level level,
                         @NotNull BlockPos blockPos,
                         @NotNull BlockState newBlockState,
                         boolean isMoving) {
        if (!blockState.is(newBlockState.getBlock())) {
            BlockEntity blockEntity = level.getBlockEntity(blockPos);
            if (blockEntity instanceof Container) {
                Containers.dropContents(level, blockPos, (Container)blockEntity);
                level.updateNeighbourForOutputSignal(blockPos, this);
            }

            super.onRemove(blockState, level, blockPos, newBlockState, isMoving);
        }
    }

    /**
     * Create a block entity for this block.
     * @param blockPos The position of the block.
     * @param blockState The block's state.
     * @return A new block entity.
     */
    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos blockPos,
                                      @NotNull BlockState blockState) {
        return new ButterflyFeederEntity(blockPos, blockState);
    }

    /**
     * Open the menu when the block is interacted with.
     * @param state The block's state.
     * @param level The current level.
     * @param position The block's position.
     * @param player The player using the block.
     * @param hitResult The result of the collision detection.
     * @return The result of the interaction (usually consumed).
     */
    @NotNull
    @Override
    public InteractionResult useWithoutItem(@NotNull BlockState state,
                                            Level level,
                                            @NotNull BlockPos position,
                                            @NotNull Player player,
                                            @NotNull BlockHitResult hitResult) {

        if (!level.isClientSide) {
            BlockEntity blockEntity = level.getBlockEntity(position);
            if (blockEntity instanceof ButterflyFeederEntity feederEntity) {
                player.openMenu(feederEntity);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
