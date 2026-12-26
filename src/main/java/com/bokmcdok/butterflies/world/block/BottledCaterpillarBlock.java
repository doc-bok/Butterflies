package com.bokmcdok.butterflies.world.block;

import com.bokmcdok.butterflies.butterfly_data.ButterflyData;
import com.bokmcdok.butterflies.butterfly_data.ButterflyRegistry;
import com.bokmcdok.butterflies.world.entity.animal.Caterpillar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;


public class BottledCaterpillarBlock extends BottledEntityBlock<Caterpillar> {

    private static final String NAME = "block.butterflies.bottled_caterpillar";

    /**
     * Create a butterfly block
     */
    public BottledCaterpillarBlock(Properties properties,
                                   int butterflyIndex) {
        super(properties, butterflyIndex, Caterpillar.class);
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
            return data.getCaterpillarEntity();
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
        Caterpillar.spawn((ServerLevel)level, entity, position, Direction.DOWN, true);
    }
}
