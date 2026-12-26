package com.bokmcdok.butterflies.world.block;

import com.bokmcdok.butterflies.butterfly_data.ButterflyData;
import com.bokmcdok.butterflies.butterfly_data.ButterflyRegistry;
import com.bokmcdok.butterflies.world.entity.animal.Butterfly;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/**
 * A Bottled Butterfly block that holds a butterfly.
 */
public class BottledButterflyBlock extends BottledEntityBlock<Butterfly> {

    public static final String NAME = "block.butterflies.bottled_butterfly";

    /**
     * Create a butterfly block
     */
    public BottledButterflyBlock(Properties properties,
                                 int butterflyIndex) {
        super(properties, butterflyIndex, Butterfly.class);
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
