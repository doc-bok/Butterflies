package com.bokmcdok.butterflies.world.block;

import com.bokmcdok.butterflies.butterfly_data.ButterflyData;
import com.bokmcdok.butterflies.butterfly_data.ButterflyRegistry;
import net.minecraft.resources.ResourceLocation;

/**
 * Interface for a block that contains a butterfly entity.
 */
public interface ButterflyContainer {

    /**
     * Get the index for the species of butterfly related to this item.
     * @return The butterfly index.
     */
    int getButterflyIndex();

    /**
     * Helper method to get the entity from an item stack
     * @return The entity held in this item, if any.
     */
    default ResourceLocation getContainedButterflyEntityId() {

        ButterflyData data = ButterflyRegistry.getEntry(getButterflyIndex());
        if (data != null) {
            return data.getButterflyEntity();
        }

        return null;
    }
}
