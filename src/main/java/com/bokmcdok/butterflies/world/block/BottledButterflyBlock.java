package com.bokmcdok.butterflies.world.block;

import com.bokmcdok.butterflies.registries.BlockRegistry;
import com.bokmcdok.butterflies.world.entity.animal.Butterfly;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

/**
 * A Bottled Butterfly block that holds a butterfly.
 */
public class BottledButterflyBlock extends BottledEntityBlock<Butterfly> {

    private static final String NAME = "block.butterflies.bottled_butterfly";

    /**
     * Create a butterfly block
     */
    public BottledButterflyBlock(Properties properties,
                                 int butterflyIndex) {
        super(properties, butterflyIndex, Butterfly.class);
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
     * Helper method to get the entity from an item stack
     * @return The entity held in this item, if any.
     */
    @Override
    protected ResourceLocation getContainedEntityId(int butterflyIndex) {

        ButterflyData data = ButterflyRegistry.getEntry(butterflyIndex);
        if (data != null) {
            return data.getButterflyEntity();
        }

        return null;
    }

    /**
     * Spawns a Butterfly inside the bottle.
     * @param level The current level.
     * @param entity The resource location of the entity to spawn.
     * @param position The position to spawn the entity.
     */
    @Override
    protected void spawnBottledEntity(@NotNull Level level,
                                      @NotNull ResourceLocation entity,
                                      @NotNull BlockPos position) {
        Butterfly.spawnBottled(level, entity, position);
    }
}
